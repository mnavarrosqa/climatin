package com.mnavarrosqa.clima.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiquidNavGeometryTest {
    @Test fun railWidthAndReservedSpaceGrowWithFontScale() {
        org.junit.Assert.assertEquals(72f, navRailWidth(1f).value, 0.001f)
        org.junit.Assert.assertEquals(96f, navRailSpace(1f).value, 0.001f)
        org.junit.Assert.assertEquals(108f, navRailWidth(1.5f).value, 0.001f)
        org.junit.Assert.assertEquals(132f, navRailSpace(1.5f).value, 0.001f)
    }

    @Test fun settledPhoneIndicatorAlignsWithExpandedTab() {
        val width = 300f
        val base = navBaseWidth(width, 4, 48f, 2f)
        val expanded = width - base * 3
        for (i in 0..3) {
            val range = liquidRange(width, base, expanded, i.toFloat(), i.toFloat(), 4f)
            assertEquals(i * base + 4f, range.start, 0.001f)
            assertEquals(i * base + expanded - 4f, range.end, 0.001f)
        }
    }

    @Test fun phoneRetainsTouchTargetsWhenSpaceAllows() {
        for (width in listOf(192f, 228f, 276f, 310f, 428f)) {
            val base = navBaseWidth(width, 4, 48f, 2f)
            assertTrue(base >= 48f)
            assertTrue(width - 3 * base >= base)
        }
        assertEquals(40f, navBaseWidth(160f, 4, 48f, 2f), 0.001f)
    }

    @Test fun leadingEdgeStretchesInEitherDirection() {
        val forward = liquidRange(300f, 50f, 150f, 0.5f, 1.7f, 4f)
        val backward = liquidRange(300f, 50f, 150f, 1.2f, 2.4f, 4f)
        assertTrue(forward.end - forward.start > 142f)
        assertTrue(backward.end - backward.start > 142f)
    }

    @Test fun rapidRetargetingAndOvershootStayWithinTrack() {
        for (a in -3..6) for (b in -3..6) {
            val range = liquidRange(300f, 50f, 150f, a.toFloat(), b.toFloat(), 4f)
            assertTrue(range.start >= 0f)
            assertTrue(range.end <= 300.001f)
            assertTrue(range.end > range.start)
        }
    }

    @Test fun verticalRailSharesTheSameGeometry() {
        val settled = liquidRange(252f, 64f, 60f, 3f, 3f, 0f)
        assertEquals(192f, settled.start, 0.001f)
        assertEquals(252f, settled.end, 0.001f)
        val moving = liquidRange(252f, 64f, 60f, 0.4f, 1.7f, 0f)
        assertTrue(moving.end - moving.start > 60f)
        assertEquals(LiquidRange(0f, 0f), liquidRange(0f, 0f, 0f, 0f, 0f, 4f))
    }
}
