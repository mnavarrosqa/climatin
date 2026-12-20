package com.mnavarrosqa.clima.ui

/** La fuente describe lo que realmente se dibuja; la lluvia del modelo nunca es radar. */
internal enum class RadarSource { LOADING, OBSERVED, ESTIMATE, FORECAST }

internal fun radarSourceFor(epochSeconds: Long, radar: Boolean, nowSeconds: Long): RadarSource =
    when {
        epochSeconds < 0L -> RadarSource.LOADING
        radar -> RadarSource.OBSERVED
        epochSeconds > nowSeconds -> RadarSource.FORECAST
        else -> RadarSource.ESTIMATE
    }

/** Los tamaños se deciden con el ancho útil, después del riel y los insets. */
internal data class RadarPanelSpec(val docked: Boolean, val widthDp: Float, val zoomInHeader: Boolean)

internal fun radarPanelSpec(widthDp: Float, heightDp: Float, fontScale: Float): RadarPanelSpec {
    val extra = fontScale.coerceIn(1f, 1.35f)
    val docked = widthDp >= 600f * extra && heightDp >= 240f
    val usable = (widthDp - 24f).coerceAtLeast(0f)
    val width = if (docked) minOf(usable, widthDp * 0.62f, 420f * extra) else usable
    return RadarPanelSpec(docked, width, heightDp < 510f * fontScale.coerceIn(1f, 1.4f))
}

/** No confundir una celda fuera de cobertura con "sin lluvia". */
internal fun radarCellIndex(
    x: Double, y: Double, x0: Double, y0: Double, x1: Double, y1: Double,
    columns: Int, rows: Int,
): Int? {
    if (columns <= 0 || rows <= 0 || x1 <= x0 || y1 <= y0 ||
        !x.isFinite() || !y.isFinite() || x < x0 || x >= x1 || y < y0 || y >= y1) return null
    val column = ((x - x0) / (x1 - x0) * columns).toInt().coerceIn(0, columns - 1)
    val row = ((y - y0) / (y1 - y0) * rows).toInt().coerceIn(0, rows - 1)
    return row * columns + column
}
