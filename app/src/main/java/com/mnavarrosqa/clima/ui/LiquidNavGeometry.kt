package com.mnavarrosqa.clima.ui

/** A continuous interval on the bar, in pixels, before RTL placement. */
internal data class LiquidRange(val start: Float, val end: Float)

/** Give every tab a touch target of at least [minimumTouch] whenever the track permits it. */
internal fun navBaseWidth(width: Float, count: Int, minimumTouch: Float, selectedExtra: Float): Float =
    (width / (count + selectedExtra)).coerceAtLeast(minimumTouch).coerceAtMost(width / count)

/**
 * Independent moving edges (in tab units) mapped to the available track. Clamp overshoot
 * and crossings during rapid changes without jumping back to a previous selected tab.
 * The same geometry is used horizontally and vertically.
 */
internal fun liquidRange(
    trackLength: Float,
    stride: Float,
    restExtent: Float,
    startTab: Float,
    endTab: Float,
    inset: Float,
): LiquidRange {
    val limit = trackLength.coerceAtLeast(0f)
    val start = (startTab * stride + inset).coerceIn(0f, limit)
    val end = (endTab * stride + restExtent - inset).coerceIn(0f, limit)
    val minExtent = ((restExtent - inset * 2f) * 0.70f).coerceIn(0f, limit)
    val extent = (end - start).coerceIn(minExtent, limit)
    val left = ((start + end - extent) / 2f).coerceIn(0f, limit - extent)
    return LiquidRange(left, left + extent)
}
