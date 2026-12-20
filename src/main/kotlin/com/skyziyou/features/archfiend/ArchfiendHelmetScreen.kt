package com.skyziyou.features.archfiend

import com.skyziyou.BaseConfigScreen
import com.skyziyou.I18n
import com.skyziyou.SkyButton
import com.skyziyou.SkySlider
import com.skyziyou.SkyTheme
import com.skyziyou.SkyziyouConfig
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Statistics page for [ArchfiendHelmetTracker]: two side-by-side tables listing, per
 * item, the total quantity deleted and the total quantity doubled (pre-double amount
 * from the chat line) while wearing the High Class Archfiend Helmet. Both the total
 * quantity and the number of times are recorded; the mode button switches every table
 * between showing quantities and showing times. The Analyze button switches to a
 * comparison view that puts both outcomes of the same item next to each other with
 * their net difference and, once prices are fetched, the estimated profit in coins
 * (always computed from the quantity totals).
 */
class ArchfiendHelmetScreen : BaseConfigScreen("cat.archfiend") {

    private var scroll = 0

    /** False = two per-outcome tables; true = one side-by-side comparison table. */
    private var analysis = false

    /** False = show total quantities; true = show number of times each outcome happened. */
    private var showTimes = false

    /** False = all-time totals; true = the current game session's stats only. */
    private var showSession = true

    /**
     * True = profit counts doubled drops at their doubled amount (2 * doubled - deleted);
     * false = profit counts only the gain over the baseline (doubled - deleted).
     */
    private var profitCountsDoubled = true

    /** Analyze table ordering: default activity, highest profit first, or biggest loss first. */
    private enum class SortMode { ACTIVITY, PROFIT, LOSS }
    private var sortMode = SortMode.ACTIVITY

    /** Wall-clock time of the first Reset click (0 = not armed); the second click resets. */
    private var resetArmedAt = 0L

    private val rowH = 12
    private val startY = 124
    private val bottomReserve = 84
    private val resetConfirmMs = 3_000L

    override fun buildPage() {
        resetArmedAt = 0L
        val topLeft = centerX(450)

        addRenderableWidget(
            toggleButton(
                I18n.t("archfiend.enabled"),
                SkyziyouConfig.archfiendTrackerEnabled,
                topLeft, 26, 112,
            ) { SkyziyouConfig.archfiendTrackerEnabled = it },
        )
        addRenderableWidget(
            toggleButton(
                I18n.t("archfiend.alert_enabled"),
                SkyziyouConfig.archfiendAlertsEnabled,
                topLeft + 116, 26, 112,
            ) { SkyziyouConfig.archfiendAlertsEnabled = it },
        )
        addRenderableWidget(
            SkyButton(topLeft + 232, 26, 90, 20, Component.literal(modeLabel())) {
                showTimes = !showTimes
                scroll = 0
                it.message = Component.literal(modeLabel())
            },
        )
        addRenderableWidget(
            SkyButton(
                topLeft + 326, 26, 56, 20,
                Component.literal(I18n.t(if (analysis) "common.back" else "archfiend.analyze")),
            ) {
                analysis = !analysis
                scroll = 0
                rebuildWidgets()
            },
        )
        addRenderableWidget(
            SkyButton(
                topLeft + 386, 26, 64, 20,
                Component.literal(I18n.t("archfiend.reset")),
                style = SkyButton.Style.DANGER,
            ) {
                val now = System.currentTimeMillis()
                if (resetArmedAt == 0L || now - resetArmedAt > resetConfirmMs) {
                    resetArmedAt = now
                    it.message = Component.literal(I18n.t("archfiend.reset_confirm"))
                } else {
                    resetArmedAt = 0L
                    SkyziyouConfig.archfiendDeleted.clear()
                    SkyziyouConfig.archfiendDoubled.clear()
                    SkyziyouConfig.archfiendDeletedTimes.clear()
                    SkyziyouConfig.archfiendDoubledTimes.clear()
                    SkyziyouConfig.archfiendSessionDeleted.clear()
                    SkyziyouConfig.archfiendSessionDoubled.clear()
                    SkyziyouConfig.archfiendSessionDeletedTimes.clear()
                    SkyziyouConfig.archfiendSessionDoubledTimes.clear()
                    SkyziyouConfig.save()
                    scroll = 0
                    rebuildWidgets()
                }
            },
        )

        // second row: scope toggle (total / session), profit algorithm (analyze only),
        // cache lifetime slider, refresh prices (always available)
        val scopeW = 96
        val profitW = 112
        val refreshW = 95
        val sliderW = if (analysis) 140 else 240
        val rowW = scopeW + 4 + (if (analysis) profitW + 4 else 0) + sliderW + 4 + refreshW
        val rowLeft = centerX(rowW)
        addRenderableWidget(
            SkyButton(rowLeft, 52, scopeW, 20, Component.literal(scopeLabel())) {
                showSession = !showSession
                scroll = 0
                it.message = Component.literal(scopeLabel())
            },
        )

        var cursorX = rowLeft + scopeW + 4
        if (analysis) {
            addRenderableWidget(
                SkyButton(cursorX, 52, profitW, 20, Component.literal(profitModeLabel())) {
                    profitCountsDoubled = !profitCountsDoubled
                    it.message = Component.literal(profitModeLabel())
                },
            )
            cursorX += profitW + 4
        }

        val sliderX = cursorX
        val days = SkyziyouConfig.archfiendPriceCacheDays.coerceIn(1, 30)
        addRenderableWidget(
            SkySlider(
                sliderX, 52, sliderW,
                { I18n.t("archfiend.cache_days", SkyziyouConfig.archfiendPriceCacheDays) },
                (days - 1).toFloat() / 29f,
            ) {
                SkyziyouConfig.archfiendPriceCacheDays = 1 + (it * 29).roundToInt().coerceIn(0, 29)
            },
        )

        addRenderableWidget(
            SkyButton(sliderX + sliderW + 4, 52, refreshW, 20, Component.literal(I18n.t("archfiend.refresh"))) {
                ArchfiendPrices.refresh(allTrackedNames())
            },
        )

        // third row: sort toggle (analyze only) + on-screen alert value threshold
        val sortW = 112
        val thresholdW = if (analysis) 196 else 240
        val thirdRowW = thresholdW + if (analysis) 4 + sortW else 0
        val thirdRowLeft = centerX(thirdRowW)
        if (analysis) {
            addRenderableWidget(
                SkyButton(thirdRowLeft, 78, sortW, 20, Component.literal(sortLabel())) {
                    sortMode = SortMode.entries[(sortMode.ordinal + 1) % SortMode.entries.size]
                    scroll = 0
                    it.message = Component.literal(sortLabel())
                },
            )
        }
        val thresholdX = thirdRowLeft + if (analysis) sortW + 4 else 0
        val thresholdSteps =
            (ArchfiendAlerts.MAX_THRESHOLD - ArchfiendAlerts.MIN_THRESHOLD) / ArchfiendAlerts.THRESHOLD_STEP
        val threshold = SkyziyouConfig.archfiendAlertThreshold
            .coerceIn(ArchfiendAlerts.MIN_THRESHOLD, ArchfiendAlerts.MAX_THRESHOLD)
        val thresholdStepIndex =
            ((threshold - ArchfiendAlerts.MIN_THRESHOLD) / ArchfiendAlerts.THRESHOLD_STEP).coerceIn(0, thresholdSteps)
        addRenderableWidget(
            SkySlider(
                thresholdX, 78, thresholdW,
                {
                    I18n.t(
                        "archfiend.alert_threshold",
                        formatCoins(SkyziyouConfig.archfiendAlertThreshold.toLong()),
                    )
                },
                thresholdStepIndex.toFloat() / thresholdSteps,
            ) { fraction ->
                val steps = (fraction * thresholdSteps).roundToInt().coerceIn(0, thresholdSteps)
                SkyziyouConfig.archfiendAlertThreshold =
                    ArchfiendAlerts.MIN_THRESHOLD + steps * ArchfiendAlerts.THRESHOLD_STEP
            },
        )

        scroll = scroll.coerceIn(0, maxScroll())
    }

    /** Every item name kept in the lifetime and session maps, for a full price refresh. */
    private fun allTrackedNames(): List<String> =
        (SkyziyouConfig.archfiendDeleted.keys + SkyziyouConfig.archfiendDoubled.keys +
            SkyziyouConfig.archfiendSessionDeleted.keys + SkyziyouConfig.archfiendSessionDoubled.keys
            ).distinct()

    private fun modeLabel(): String =
        I18n.t(if (showTimes) "archfiend.mode_times" else "archfiend.mode_total")

    private fun scopeLabel(): String =
        I18n.t(if (showSession) "archfiend.scope_session" else "archfiend.scope_total")

    private fun profitModeLabel(): String =
        I18n.t(if (profitCountsDoubled) "archfiend.profit_mode_actual" else "archfiend.profit_mode_avg")

    private fun sortLabel(): String = I18n.t(
        when (sortMode) {
            SortMode.ACTIVITY -> "archfiend.sort_active"
            SortMode.PROFIT -> "archfiend.sort_profit"
            SortMode.LOSS -> "archfiend.sort_loss"
        },
    )

    private fun deletedMap(): Map<String, Int> = when {
        showSession && showTimes -> SkyziyouConfig.archfiendSessionDeletedTimes
        showSession -> SkyziyouConfig.archfiendSessionDeleted
        showTimes -> SkyziyouConfig.archfiendDeletedTimes
        else -> SkyziyouConfig.archfiendDeleted
    }

    private fun doubledMap(): Map<String, Int> = when {
        showSession && showTimes -> SkyziyouConfig.archfiendSessionDoubledTimes
        showSession -> SkyziyouConfig.archfiendSessionDoubled
        showTimes -> SkyziyouConfig.archfiendDoubledTimes
        else -> SkyziyouConfig.archfiendDoubled
    }

    /** Lifetime / session quantity maps used for the estimated profit (independent of the times toggle). */
    private fun deletedQtyMap(): Map<String, Int> =
        if (showSession) SkyziyouConfig.archfiendSessionDeleted else SkyziyouConfig.archfiendDeleted

    private fun doubledQtyMap(): Map<String, Int> =
        if (showSession) SkyziyouConfig.archfiendSessionDoubled else SkyziyouConfig.archfiendDoubled

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

        if (analysis) drawAnalysis(graphics) else drawTables(graphics)

        var y = height - 44
        for (key in listOf("archfiend.hint1", "archfiend.hint2")) {
            val line = I18n.t(key)
            graphics.text(font, line, pageCX - font.width(line) / 2, y, SkyTheme.TEXT_DIM, false)
            y += 12
        }
    }

    /** Normal view: the deleted and doubled totals in two separate tables. */
    private fun drawTables(graphics: GuiGraphicsExtractor) {
        val gap = 12
        val colW = (pageW - 24 - gap) / 2
        val leftX = pageX + 12
        val rightX = leftX + colW + gap

        drawTable(
            graphics, I18n.t("archfiend.deleted"),
            sorted(deletedMap()), leftX, colW, 0xFFFF6B6B.toInt(),
        )
        drawTable(
            graphics, I18n.t("archfiend.doubled"),
            sorted(doubledMap()), rightX, colW, 0xFF6BD67B.toInt(),
        )
    }

    /** Analyze view: per item, doubled/deleted side by side, net difference and estimated profit. */
    private fun drawAnalysis(graphics: GuiGraphicsExtractor) {
        val leftX = pageX + 12
        val w = pageW - 24
        val rows = analysisRows()
        ArchfiendPrices.requestPrices(rows.map { it.first })

        val profitRight = leftX + w - 6
        val netRight = profitRight - 82
        val delRight = netRight - 58
        val dblRight = delRight - 58
        val nameMax = (dblRight - 54 - (leftX + 6)).coerceAtLeast(10)

        graphics.fill(leftX, startY - 18, leftX + w, startY - 4, 0xFF23232C.toInt())
        graphics.text(font, I18n.t("archfiend.col_item"), leftX + 6, startY - 15, SkyTheme.TEXT, false)
        rightText(graphics, I18n.t("archfiend.col_doubled"), dblRight, startY - 15, 0xFF6BD67B.toInt())
        rightText(graphics, I18n.t("archfiend.col_deleted"), delRight, startY - 15, 0xFFFF6B6B.toInt())
        rightText(graphics, I18n.t("archfiend.col_net"), netRight, startY - 15, SkyTheme.TEXT)
        rightText(graphics, I18n.t("archfiend.col_profit"), profitRight, startY - 15, SkyTheme.TEXT)

        var totalProfit = 0L
        var hasPriced = false
        var hasUnpriced = false
        // profit always derives from the quantity totals of the chosen scope,
        // independent of the times toggle; totals cover every row, not just the visible page
        val analyzed = rows.map { (name, doubled, deleted) ->
            val qtyDoubled = doubledQtyMap()[name] ?: 0
            val qtyDeleted = deletedQtyMap()[name] ?: 0
            val profitQty = if (profitCountsDoubled) qtyDoubled * 2 - qtyDeleted else qtyDoubled - qtyDeleted
            val price = ArchfiendPrices.priceOf(name)
            val profit = price?.let { profitQty.toLong() * it }
            if (profit != null) {
                totalProfit += profit
                hasPriced = true
            } else if (profitQty != 0) {
                hasUnpriced = true
            }
            AnalysisRow(name, doubled, deleted, profit)
        }

        if (analyzed.isEmpty()) {
            graphics.text(font, I18n.t("archfiend.empty"), leftX + 6, startY, SkyTheme.TEXT_DIM, false)
        } else {
            val displayRows = when (sortMode) {
                SortMode.ACTIVITY -> analyzed
                SortMode.PROFIT -> analyzed.sortedWith(
                    compareByDescending<AnalysisRow> { it.profit != null }
                        .thenByDescending { it.profit ?: 0L }
                        .thenByDescending { it.doubled + it.deleted },
                )
                SortMode.LOSS -> analyzed.sortedWith(
                    compareByDescending<AnalysisRow> { it.profit != null }
                        .thenBy { it.profit ?: 0L }
                        .thenByDescending { it.doubled + it.deleted },
                )
            }
            val visible = visibleRows()
            for (row in 0 until visible) {
                val index = scroll + row
                if (index >= displayRows.size) break
                val entry = displayRows[index]
                val y = startY + row * rowH
                val net = entry.doubled - entry.deleted
                graphics.text(font, font.plainSubstrByWidth(entry.name, nameMax), leftX + 6, y, SkyTheme.TEXT, false)
                rightText(graphics, "+${entry.doubled}", dblRight, y, 0xFF6BD67B.toInt())
                rightText(graphics, "-${entry.deleted}", delRight, y, 0xFFFF6B6B.toInt())
                rightText(
                    graphics, signed(net), netRight, y,
                    if (net > 0) 0xFF6BD67B.toInt() else if (net < 0) 0xFFFF6B6B.toInt() else SkyTheme.TEXT_DIM,
                )
                val profitText = entry.profit?.let { signedCoins(it) } ?: "—"
                val profitColor = when {
                    entry.profit == null -> SkyTheme.TEXT_DIM
                    entry.profit > 0 -> 0xFF6BD67B.toInt()
                    entry.profit < 0 -> 0xFFFF6B6B.toInt()
                    else -> SkyTheme.TEXT_DIM
                }
                rightText(graphics, profitText, profitRight, y, profitColor)
            }
        }

        val totalDoubled = rows.sumOf { it.second }
        val totalDeleted = rows.sumOf { it.third }
        val summary = I18n.t("archfiend.summary", totalDoubled, totalDeleted, signed(totalDoubled - totalDeleted))
        graphics.text(font, summary, pageCX - font.width(summary) / 2, height - 70, SkyTheme.TEXT, false)

        drawPriceLine(graphics, rows.isNotEmpty(), hasPriced, hasUnpriced, totalProfit)
    }

    /** Loading / error / estimated profit line under the summary. */
    private fun drawPriceLine(
        graphics: GuiGraphicsExtractor,
        hasRows: Boolean,
        hasPriced: Boolean,
        hasUnpriced: Boolean,
        totalProfit: Long,
    ) {
        val text: String
        val color: Int
        when {
            ArchfiendPrices.loading -> {
                text = I18n.t("archfiend.price_loading")
                color = SkyTheme.TEXT_DIM
            }
            ArchfiendPrices.lastError != null -> {
                text = I18n.t("archfiend.price_error")
                color = 0xFFFF6B6B.toInt()
            }
            hasPriced && hasUnpriced -> {
                text = I18n.t("archfiend.profit_partial", signedCoins(totalProfit))
                color = profitColor(totalProfit)
            }
            hasPriced -> {
                text = I18n.t("archfiend.profit", signedCoins(totalProfit))
                color = profitColor(totalProfit)
            }
            hasRows -> {
                text = I18n.t("archfiend.price_none")
                color = SkyTheme.TEXT_DIM
            }
            else -> return
        }
        graphics.text(font, text, pageCX - font.width(text) / 2, height - 58, color, false)
    }

    private fun profitColor(value: Long): Int = when {
        value > 0 -> 0xFF6BD67B.toInt()
        value < 0 -> 0xFFFF6B6B.toInt()
        else -> SkyTheme.TEXT_DIM
    }

    private data class AnalysisRow(val name: String, val doubled: Int, val deleted: Int, val profit: Long?)

    /** Union of both maps: (item, doubled value, deleted value), most active items first. */
    private fun analysisRows(): List<Triple<String, Int, Int>> {
        val deleted = deletedMap()
        val doubled = doubledMap()
        return (deleted.keys + doubled.keys).map { name ->
            Triple(name, doubled[name] ?: 0, deleted[name] ?: 0)
        }.sortedByDescending { it.second + it.third }
    }

    /** One scrollable table: header with total, then item name on the left and the value on the right. */
    private fun drawTable(
        graphics: GuiGraphicsExtractor,
        title: String,
        entries: List<Pair<String, Int>>,
        x: Int,
        w: Int,
        titleColor: Int,
    ) {
        graphics.fill(x, startY - 18, x + w, startY - 4, 0xFF23232C.toInt())
        graphics.text(font, title, x + 6, startY - 15, titleColor, false)
        val totalText = if (showTimes) {
            I18n.t("archfiend.total_times", entries.sumOf { it.second })
        } else {
            I18n.t("archfiend.total", entries.sumOf { it.second })
        }
        graphics.text(font, totalText, x + w - 6 - font.width(totalText), startY - 15, SkyTheme.TEXT_DIM, false)

        if (entries.isEmpty()) {
            graphics.text(font, I18n.t("archfiend.empty"), x + 6, startY, SkyTheme.TEXT_DIM, false)
            return
        }

        val visible = visibleRows()
        for (row in 0 until visible) {
            val index = scroll + row
            if (index >= entries.size) break
            val (name, amount) = entries[index]
            val y = startY + row * rowH
            val amountText = if (showTimes) I18n.t("archfiend.value_times", amount) else "x$amount"
            val amountW = font.width(amountText)
            val nameText = font.plainSubstrByWidth(name, (w - 12 - amountW - 6).coerceAtLeast(10))
            graphics.text(font, nameText, x + 6, y, SkyTheme.TEXT, false)
            graphics.text(font, amountText, x + w - 6 - amountW, y, SkyTheme.TEXT, false)
        }
    }

    private fun rightText(graphics: GuiGraphicsExtractor, text: String, right: Int, y: Int, color: Int) {
        graphics.text(font, text, right - font.width(text), y, color, false)
    }

    private fun signed(value: Int): String = if (value > 0) "+$value" else value.toString()

    private fun signedCoins(value: Long): String = if (value > 0) "+${formatCoins(value)}" else formatCoins(value)

    private fun formatCoins(value: Long): String {
        val magnitude = abs(value)
        return when {
            magnitude >= 1_000_000_000L -> String.format("%.2fB", value / 1_000_000_000.0)
            magnitude >= 1_000_000L -> String.format("%.2fM", value / 1_000_000.0)
            magnitude >= 1_000L -> String.format("%.1fk", value / 1_000.0)
            else -> value.toString()
        }
    }

    private fun sorted(totals: Map<String, Int>): List<Pair<String, Int>> =
        totals.entries.sortedByDescending { it.value }.map { it.key to it.value }

    override fun mouseScrolled(
        mouseX: Double,
        mouseY: Double,
        horizontalAmount: Double,
        verticalAmount: Double,
    ): Boolean {
        val newScroll = (scroll - verticalAmount.toInt()).coerceIn(0, maxScroll())
        if (newScroll != scroll) {
            scroll = newScroll
            rebuildWidgets()
        }
        return true
    }

    private fun visibleRows(): Int = ((height - startY - bottomReserve) / rowH).coerceAtLeast(1)

    private fun maxScroll(): Int {
        val count = if (analysis) {
            (deletedMap().keys + doubledMap().keys).size
        } else {
            maxOf(deletedMap().size, doubledMap().size)
        }
        return (count - visibleRows()).coerceAtLeast(0)
    }
}
