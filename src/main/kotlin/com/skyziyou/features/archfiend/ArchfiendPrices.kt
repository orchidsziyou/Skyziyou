package com.skyziyou.features.archfiend

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.skyziyou.SkyziyouConfig
import net.fabricmc.loader.api.FabricLoader
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.Duration
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToLong

/**
 * Resolves names of tracked drops to SkyBlock item tags and fetches their current
 * median prices from the free SkyCofl API, caching both on disk.
 *
 * Both the name -> tag table and the per-tag prices expire after
 * [SkyziyouConfig.archfiendPriceCacheDays] days; [refresh] drops the whole cache and
 * fetches again immediately. All network work runs on one background thread, with a
 * 400 ms gap between requests, staying under the public limit (30 / 10 s, 100 / min).
 * Rendering only reads the volatile state: while loading (or offline) prices are
 * simply absent and the statistics keep working.
 */
object ArchfiendPrices {

    private const val ITEMS_URL = "https://sky.coflnet.com/api/items"
    private const val PRICE_URL = "https://sky.coflnet.com/api/item/price/"
    private const val REQUEST_SPACING_MS = 400L
    private const val DAY_MS = 24L * 60 * 60 * 1000
    private const val RETRY_COOLDOWN_MS = 30_000L

    private val http: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build()

    private val file: Path
        get() = FabricLoader.getInstance().configDir.resolve("skyziyou").resolve("archfiend_prices.json")

    private val running = AtomicBoolean(false)
    private var loadedFromDisk = false

    /** Guards [generation] together with every cache commit/clear below. */
    private val lock = Any()

    /** Names to fetch again once a worker aborted by [refresh] has finished. */
    private var restartNames: List<String>? = null

    /** Bumped by [refresh]; a worker with an older generation stops without writing. */
    @Volatile
    private var generation = 0

    /** Normalised item name (lowercase, no § codes) -> SkyBlock item tag. */
    @Volatile
    private var tags: Map<String, String> = emptyMap()
    @Volatile
    private var itemsFetchedAt: Long = 0L

    @Volatile
    private var priceEntries: Map<String, PriceEntry> = emptyMap()
    @Volatile
    private var failedTags: Set<String> = emptySet()
    @Volatile
    private var lastFailureAt: Long = 0L

    /** True while a background fetch is in progress (shown as a loading line in the UI). */
    @Volatile
    var loading: Boolean = false
        private set

    /** Last fetch failure message, cleared on the next successful refresh. */
    @Volatile
    var lastError: String? = null
        private set

    private data class PriceEntry(val price: Long, val fetchedAt: Long)

    private fun ttlMs(): Long =
        SkyziyouConfig.archfiendPriceCacheDays.coerceIn(1, 30) * DAY_MS

    private val COLOR_CODES = Regex("§.")

    private fun normalize(name: String): String =
        name.replace(COLOR_CODES, "").trim().lowercase()

    /** Tag for a display name, or null when the item table has no match. */
    private fun resolveTag(name: String): String? {
        val key = normalize(name)
        tags[key]?.let { return it }
        // "Enchanted Book (Strong Vitality V)" -> cofl lists "strong vitality 5 enchant"
        if (key.startsWith("enchanted book (") && key.endsWith(")")) {
            val inner = key.removePrefix("enchanted book (").removeSuffix(")").trim()
            val parts = inner.split(" ")
            if (parts.size >= 2) {
                val level = romanToInt(parts.last())
                if (level != null) {
                    val enchant = parts.dropLast(1).joinToString(" ")
                    tags["$enchant $level enchant"]?.let { return it }
                }
            }
        }
        return null
    }

    private val ROMAN_VALUES = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100)

    private fun romanToInt(text: String): Int? {
        if (text.isEmpty()) return null
        var total = 0
        var previous = 0
        for (ch in text.uppercase().reversed()) {
            val value = ROMAN_VALUES[ch] ?: return null
            if (value < previous) total -= value else {
                total += value
                previous = value
            }
        }
        return total.takeIf { it > 0 }
    }

    /** Cached median price for [name], or null when unknown/expired/not fetched yet. */
    fun priceOf(name: String): Long? {
        val tag = resolveTag(name) ?: return null
        val entry = priceEntries[tag] ?: return null
        if (System.currentTimeMillis() - entry.fetchedAt > ttlMs()) return null
        return entry.price
    }

    /**
     * Ensures the cached item table and the prices for [names] are fresh; when anything
     * is missing or expired, starts a background fetch (no-op while one is running, and
     * no automatic retry for a short cooldown after a failure).
     *
     * @return true when a fetch is running or was just started (the caller may wait
     * for [loading] to become false), false when there is nothing to fetch or a
     * failure cooldown blocks it.
     */
    fun requestPrices(names: Collection<String>): Boolean {
        ensureDiskLoaded()
        if (names.isEmpty()) return false
        val snapshot = names.toList()
        val gen: Int
        synchronized(lock) {
            val now = System.currentTimeMillis()
            val ttl = ttlMs()
            val needItems = tags.isEmpty() || now - itemsFetchedAt > ttl
            val neededTags = snapshot.mapNotNull { resolveTag(it) }.distinct()
            val needPrices = neededTags.any { tag ->
                if (tag in failedTags) return@any false
                val entry = priceEntries[tag] ?: return@any true
                now - entry.fetchedAt > ttl
            }
            if (!needItems && !needPrices) return false
            if (lastError != null && now - lastFailureAt < RETRY_COOLDOWN_MS) return false
            if (!running.compareAndSet(false, true)) return true
            gen = generation
            loading = true
            lastError = null
        }
        Thread({ worker(gen, snapshot) }, "skyziyou-archfiend-prices").apply {
            isDaemon = true
            start()
        }
        return true
    }

    /** Drops the whole cache (memory + disk) and starts fetching again right away. */
    fun refresh(names: Collection<String>) {
        ensureDiskLoaded()
        val wasRunning: Boolean
        synchronized(lock) {
            generation++
            tags = emptyMap()
            itemsFetchedAt = 0L
            priceEntries = emptyMap()
            failedTags = emptySet()
            lastError = null
            lastFailureAt = 0L
            runCatching { Files.deleteIfExists(file) }
            wasRunning = running.get()
            if (wasRunning) restartNames = names.toList()
        }
        if (!wasRunning) requestPrices(names)
    }

    private fun worker(gen: Int, names: List<String>) {
        try {
            val needItems = synchronized(lock) {
                tags.isEmpty() || System.currentTimeMillis() - itemsFetchedAt > ttlMs()
            }
            if (needItems) {
                val fetched = fetchItems()
                synchronized(lock) {
                    if (gen != generation) return
                    tags = fetched
                    itemsFetchedAt = System.currentTimeMillis()
                    saveCache()
                }
            }

            val candidates = synchronized(lock) { names.mapNotNull { resolveTag(it) }.distinct() }
            for (tag in candidates) {
                val skip = synchronized(lock) {
                    if (gen != generation) return
                    val current = priceEntries[tag]
                    (current != null && System.currentTimeMillis() - current.fetchedAt <= ttlMs()) ||
                        tag in failedTags
                }
                if (skip) continue
                Thread.sleep(REQUEST_SPACING_MS)
                val price = fetchPrice(tag)
                synchronized(lock) {
                    if (gen != generation) return
                    if (price != null) {
                        priceEntries = priceEntries + (tag to PriceEntry(price, System.currentTimeMillis()))
                        saveCache()
                    } else {
                        failedTags = failedTags + tag
                    }
                }
            }
        } catch (e: Exception) {
            synchronized(lock) {
                if (gen == generation) {
                    lastError = e.message ?: e.javaClass.simpleName
                    lastFailureAt = System.currentTimeMillis()
                }
            }
        } finally {
            loading = false
            running.set(false)
            val pending = synchronized(lock) {
                val names = restartNames
                restartNames = null
                names
            }
            if (pending != null) requestPrices(pending)
        }
    }

    private fun fetchItems(): Map<String, String> {
        val request = HttpRequest.newBuilder(URI.create(ITEMS_URL))
            .timeout(Duration.ofSeconds(20))
            .GET()
            .build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) throw IllegalStateException("items HTTP ${response.statusCode()}")
        val array = JsonParser.parseString(response.body()).asJsonArray
        val result = HashMap<String, String>(array.size() * 2)
        for (element in array) {
            val obj = element.takeIf { it.isJsonObject }?.asJsonObject ?: continue
            val rawName = obj.get("name")?.takeIf { it.isJsonPrimitive }?.asString ?: continue
            val tag = obj.get("tag")?.takeIf { it.isJsonPrimitive }?.asString ?: continue
            val name = normalize(rawName)
            if (name.isBlank() || name == "null" || tag.isBlank()) continue
            result.putIfAbsent(name, tag)
        }
        return result
    }

    private fun fetchPrice(tag: String): Long? {
        val request = HttpRequest.newBuilder(URI.create(PRICE_URL + tag))
            .timeout(Duration.ofSeconds(15))
            .GET()
            .build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) return null
        val obj = runCatching { JsonParser.parseString(response.body()).asJsonObject }.getOrNull() ?: return null
        val median = obj.get("median")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asDouble
            ?: return null
        if (median <= 0.0) return null
        return median.roundToLong()
    }

    private fun ensureDiskLoaded() {
        if (loadedFromDisk) return
        loadedFromDisk = true
        runCatching {
            if (!Files.exists(file)) return
            val obj = JsonParser.parseString(Files.readString(file)).asJsonObject
            val itemsAt = obj.get("itemsFetchedAt")?.takeIf { it.isJsonPrimitive }?.asLong ?: 0L
            val loadedTags = HashMap<String, String>()
            obj.getAsJsonObject("items")?.entrySet()?.forEach { (key, value) ->
                if (value.isJsonPrimitive) loadedTags[key] = value.asString
            }
            val loadedPrices = HashMap<String, PriceEntry>()
            obj.getAsJsonObject("prices")?.entrySet()?.forEach { (tag, element) ->
                val entry = element.takeIf { it.isJsonObject }?.asJsonObject ?: return@forEach
                val price = entry.get("price")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asLong
                    ?: return@forEach
                val at = entry.get("fetchedAt")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asLong
                    ?: return@forEach
                loadedPrices[tag] = PriceEntry(price, at)
            }
            if (loadedTags.isNotEmpty()) {
                tags = loadedTags
                itemsFetchedAt = itemsAt
            }
            priceEntries = loadedPrices
        }
    }

    private fun saveCache() {
        runCatching {
            val obj = JsonObject()
            obj.addProperty("itemsFetchedAt", itemsFetchedAt)
            val itemsObj = JsonObject()
            tags.forEach { (key, tag) -> itemsObj.addProperty(key, tag) }
            obj.add("items", itemsObj)
            val pricesObj = JsonObject()
            priceEntries.forEach { (tag, entry) ->
                val entryObj = JsonObject()
                entryObj.addProperty("price", entry.price)
                entryObj.addProperty("fetchedAt", entry.fetchedAt)
                pricesObj.add(tag, entryObj)
            }
            obj.add("prices", pricesObj)
            Files.createDirectories(file.parent)
            val tmp = file.resolveSibling("archfiend_prices.json.tmp")
            Files.writeString(tmp, obj.toString())
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
