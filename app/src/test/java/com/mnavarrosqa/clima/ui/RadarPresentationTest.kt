package com.mnavarrosqa.clima.ui

import org.junit.Assert.*
import org.junit.Test

class RadarPresentationTest {
    @Test fun provenanceNeverMistakesModelForObservation() {
        assertEquals(RadarSource.LOADING, radarSourceFor(-1, false, 1000))
        assertEquals(RadarSource.OBSERVED, radarSourceFor(970, true, 1000))
        assertEquals(RadarSource.ESTIMATE, radarSourceFor(970, false, 1000))
        assertEquals(RadarSource.ESTIMATE, radarSourceFor(1000, false, 1000))
        assertEquals(RadarSource.FORECAST, radarSourceFor(1060, false, 1000))
    }

    @Test fun panelUsesAvailableSpaceAndFontScale() {
        assertFalse(radarPanelSpec(411f, 891f, 1f).docked)
        assertTrue(radarPanelSpec(745f, 900f, 1f).docked)
        assertEquals(420f, radarPanelSpec(745f, 900f, 1f).widthDp, .01f)
        assertTrue(radarPanelSpec(1184f, 800f, 1f).docked)
        assertFalse(radarPanelSpec(745f, 900f, 1.5f).docked)
        assertFalse(radarPanelSpec(320f, 600f, 1f).docked)
        assertTrue(radarPanelSpec(795f, 411f, 1f).zoomInHeader)
        assertTrue(radarPanelSpec(411f, 600f, 1.8f).zoomInHeader)
        assertEquals(296f, radarPanelSpec(320f, 600f, 1f).widthDp, .01f)
    }

    @Test fun uncoveredPointIsUnknownNotZeroRain() {
        fun cell(x: Double, y: Double) = radarCellIndex(x, y, 0.0, 0.0, 12.0, 16.0, 12, 16)
        assertEquals(0, cell(0.0, 0.0))
        assertEquals(191, cell(11.99, 15.99))
        assertEquals(65, cell(5.5, 5.5))
        assertNull(cell(-0.01, 0.0))
        assertNull(cell(12.0, 4.0))
        assertNull(cell(0.0, -0.01))
        assertNull(cell(0.0, 16.0))
        assertNull(cell(Double.NaN, 5.0))
    }
}
