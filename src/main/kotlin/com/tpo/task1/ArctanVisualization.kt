package com.tpo.task1

import org.jetbrains.letsPlot.coord.coordCartesian
import org.jetbrains.letsPlot.export.ggsave
import org.jetbrains.letsPlot.geom.geomLine
import org.jetbrains.letsPlot.geom.geomPoint
import org.jetbrains.letsPlot.geom.geomRect
import org.jetbrains.letsPlot.ggplot
import org.jetbrains.letsPlot.ggsize
import org.jetbrains.letsPlot.label.ggtitle
import org.jetbrains.letsPlot.label.labs
import org.jetbrains.letsPlot.scale.scaleFillManual
import org.jetbrains.letsPlot.themes.themeGrey
import kotlin.math.PI
import kotlin.math.atan

fun main() {
    val outputDir = "build/reports"
    val outputFile = "arctan-visualization.html"
    java.io.File(outputDir).mkdirs()

    val yMin = -1.0
    val yMax = 1.0

    data class Zone(
        val xMin: Double,
        val xMax: Double,
        val label: String,
    )

    val allX = (-150..150).map { it / 100.0 }
    val validX = allX.filter { kotlin.math.abs(it) <= 1.0 }

    val taylorData = mapOf(
        "x" to validX,
        "y" to validX.map { arctanByTaylorSeries(it) },
    )
    val refData = mapOf(
        "x" to allX,
        "y" to allX.map { atan(it) },
    )
    val zones = listOf(
        Zone(-1.5, -1.0, "Обработка ошибок"),
        Zone(-1.0, -0.98, "Граничные тесты"),
        Zone(-0.98, -0.01, "Сравнительные тесты"),
        Zone(-0.01, 0.01, "Малые значения"),
        Zone(0.01, 0.98, "Сравнительные тесты"),
        Zone(0.98, 1.0, "Граничные тесты"),
        Zone(1.0, 1.5, "Обработка ошибок"),
    )
    val zoneData = mapOf(
        "xmin" to zones.map { it.xMin },
        "xmax" to zones.map { it.xMax },
        "ymin" to zones.map { yMin },
        "ymax" to zones.map { yMax },
        "zone" to zones.map { it.label },
    )
    val tablePoints = listOf(
        Pair(0.0, 0.0),
        Pair(0.57735027, PI / 6),
        Pair(1.0, PI / 4),
    )
    val tableData = mapOf(
        "x" to tablePoints.map { it.first },
        "y" to tablePoints.map { it.second },
    )
    val zoneColors = mapOf(
        "Граничные тесты" to "#FF6D00",
        "Сравнительные тесты" to "#651FFF",
        "Обработка ошибок" to "#FF1744",
        "Малые значения" to "#FFD600",
    )

    val plot = ggplot() +
        // Зоны (фон)
        geomRect(data = zoneData, alpha = 0.28, size = 0.0) {
            xmin = "xmin"
            xmax = "xmax"
            ymin = "ymin"
            ymax = "ymax"
            fill = "zone"
        } +
        scaleFillManual(
            values = zoneColors.values.toList(),
            breaks = zoneColors.keys.toList(),
            labels =
                listOf(
                    "Граничные тесты\n|x| ∈ (0.98, 1.0], x = ±1\nдопуск 1e-3",
                    "Сравнительные тесты\n|x| ∈ (0.01, 0.98]\n13 точек vs Math.atan()\nдопуск 1e-6",
                    "Обработка ошибок\n|x| > 1.0\nряд расходится → IllegalArgumentException",
                    "Малые значения\n|x| ≤ 0.01\narctan(x) ≈ x\nдопуск 1e-9",
                ),
            name = "Группы тестов",
        ) +
        // Ряд Тейлора
        geomLine(data = taylorData, color = "#1565C0", size = 2.0) {
            x = "x"
            y = "y"
        } +
        // Эталон
        geomLine(
            data = refData,
            color = "#FFFFFF",
            linetype = "dashed",
            size = 0.8,
        ) {
            x = "x"
            y = "y"
        } +
        // Табличные точки
        geomPoint(
            data = tableData,
            color = "#1565C0",
            size = 3.0,
            shape = 21,
        ) {
            x = "x"
            y = "y"
        } +
        coordCartesian(xlim = Pair(-1.5, 1.5), ylim = Pair(-1.0, 1.0)) +
        ggtitle("arctan(x) — ряд Тейлора и тестовые зоны") +
        labs(x = "x", y = "arctan(x)", fill = "Группы тестов") +
        ggsize(1400, 700) +
        themeGrey()

    ggsave(plot, outputFile, path = outputDir)
    println("Визуализация: file://${java.io.File("$outputDir/$outputFile").absolutePath}")
}
