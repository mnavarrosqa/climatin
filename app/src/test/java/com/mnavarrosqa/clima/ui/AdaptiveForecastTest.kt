package com.mnavarrosqa.clima.ui

import org.junit.Assert.*
import org.junit.Test

class AdaptiveForecastTest {
    @Test fun layoutsUseAvailableWidthNotDeviceWidth() {
        assertEquals(ForecastLayout.SINGLE, forecastLayout(411f, 1f))
        assertEquals(ForecastLayout.SINGLE, forecastLayout(599f, 1f))
        assertEquals(ForecastLayout.DUAL, forecastLayout(600f, 1f))
        assertEquals(ForecastLayout.DUAL, forecastLayout(841f - 96f, 1f))
        assertEquals(ForecastLayout.DUAL, forecastLayout(1099f, 1f))
        assertEquals(ForecastLayout.TRIPLE, forecastLayout(1280f - 96f, 1f))
        assertEquals(ForecastLayout.SINGLE, forecastLayout(841f - 96f, 1.5f))
        assertEquals(ForecastLayout.DUAL, forecastLayout(1280f - 96f, 1.5f))
    }

    @Test fun cardsStayVisibleOnceAndRespectCustomOrder() {
        val custom = listOf(ForecastCard.DAYS, ForecastCard.DETAILS, ForecastCard.HOURS)
        assertEquals(listOf(custom), forecastPaneCards(ForecastLayout.SINGLE, custom))
        assertEquals(listOf(listOf(ForecastCard.DETAILS), listOf(ForecastCard.DAYS, ForecastCard.HOURS)),
            forecastPaneCards(ForecastLayout.DUAL, custom))
        val triple = forecastPaneCards(ForecastLayout.TRIPLE, custom)
        assertTrue(triple[0].isEmpty())
        assertEquals(listOf(ForecastCard.DAYS, ForecastCard.HOURS), triple[1])
        assertEquals(listOf(ForecastCard.DETAILS), triple[2])
        ForecastLayout.entries.forEach { layout ->
            val cards = ForecastCard.entries
            assertEquals(cards.size, forecastPaneCards(layout, cards).flatten().size)
            assertEquals(cards.toSet(), forecastPaneCards(layout, cards).flatten().toSet())
        }
    }

    @Test fun anchorsFollowTheCardAcrossPanes() {
        val dual = listOf(listOf("encabezado", "frase", "DETAILSALL"), listOf("HOURSALL", "DAYSALL", "pie"))
        assertEquals(ForecastAnchor(1, 1), forecastAnchor(dual, "DAYSALL"))
        assertEquals(ForecastAnchor(0, 2), forecastAnchor(dual, "DETAILSALL"))
        assertNull(forecastAnchor(dual, "RADARALL"))
        assertNull(forecastAnchor(dual, 42))
    }

    @Test fun narrowRowsAndLargeFontKeepAllWeatherValues() {
        // 72 label + 40 rain + 2*36 temp + 28 icon + 44 range = 256 dp
        assertTrue(dailyRowNeedsTwoLines(255f, 72f, 40f, 36f))
        assertFalse(dailyRowNeedsTwoLines(256f, 72f, 40f, 36f))
        assertTrue(dailyRowNeedsTwoLines(330f, 110f, 60f, 55f))
        assertTrue(detailTilesTwoAcross(320f, 1f))
        assertFalse(detailTilesTwoAcross(270f, 1f))
        assertFalse(detailTilesTwoAcross(320f, 1.5f))
    }
}
