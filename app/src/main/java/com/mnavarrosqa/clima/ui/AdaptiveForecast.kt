package com.mnavarrosqa.clima.ui

/** Tamaño del contenido, después del riel de navegación y las áreas seguras. */
internal enum class ForecastLayout { SINGLE, DUAL, TRIPLE }

/** Con letra grande exigimos más espacio antes de dividir el contenido. */
internal fun forecastLayout(widthDp: Float, fontScale: Float): ForecastLayout {
    val extra = fontScale.coerceIn(1f, 1.6f)
    return when {
        widthDp >= 1100f * extra -> ForecastLayout.TRIPLE
        widthDp >= 600f * extra -> ForecastLayout.DUAL
        else -> ForecastLayout.SINGLE
    }
}

/** Cada tarjeta visible aparece exactamente una vez, en su orden dentro del panel. */
internal fun forecastPaneCards(layout: ForecastLayout, cards: List<ForecastCard>): List<List<ForecastCard>> =
    when (layout) {
        ForecastLayout.SINGLE -> listOf(cards)
        ForecastLayout.DUAL -> listOf(cards.filter { it.leftPane }, cards.filterNot { it.leftPane })
        ForecastLayout.TRIPLE -> listOf(
            cards.filter { it == ForecastCard.RADAR },
            cards.filterNot { it.leftPane },
            cards.filter { it == ForecastCard.DETAILS },
        )
    }

internal data class ForecastAnchor(val pane: Int, val index: Int)

/** Transfiere una posición por la clave del bloque, no por el índice de la lista anterior. */
internal fun forecastAnchor(panes: List<List<String>>, key: Any): ForecastAnchor? {
    val block = key as? String ?: return null
    panes.forEachIndexed { pane, keys ->
        val index = keys.indexOf(block)
        if (index >= 0) return ForecastAnchor(pane, index)
    }
    return null
}

/** Reserva también el ancho mínimo del rango y dos márgenes internos. */
internal fun dailyRowNeedsTwoLines(widthDp: Float, label: Float, mark: Float, temperature: Float): Boolean =
    widthDp < label + mark + temperature * 2 + 28f + 44f

internal fun detailTilesTwoAcross(widthDp: Float, fontScale: Float): Boolean =
    widthDp >= 290f * fontScale.coerceIn(1f, 1.8f)
