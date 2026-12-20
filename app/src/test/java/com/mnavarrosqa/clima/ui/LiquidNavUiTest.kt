package com.mnavarrosqa.clima.ui

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.mnavarrosqa.clima.data.WeatherCodes
import com.mnavarrosqa.clima.ui.theme.ClimaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class LiquidNavUiTest {
    @get:Rule val compose = createComposeRule()

    private val selected = mutableStateOf(NavTab.CLIMA)
    private val mapEnabled = mutableStateOf(true)

    private fun content(vertical: Boolean) {
        compose.setContent {
            ClimaTheme {
                val backdrop = rememberNavBackdrop(true)
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier.fillMaxSize()
                            .then(backdrop?.captureModifier() ?: Modifier)
                            .background(Brush.verticalGradient(listOf(Color(0xFF315E99), Color(0xFF8FAFCE)))),
                    ) {
                        Text("Córdoba · 26°", color = Color.White, modifier = Modifier.align(Alignment.BottomCenter).padding(30.dp))
                    }
                    FloatingNavBar(
                        selected = selected.value,
                        overSky = true,
                        mapEnabled = mapEnabled.value,
                        onSelect = { selected.value = it },
                        vertical = vertical,
                        backdrop = backdrop,
                        modifier = Modifier.align(if (vertical) Alignment.CenterStart else Alignment.BottomCenter).padding(16.dp),
                        icon = { tab, tint, active ->
                            when (tab) {
                                NavTab.CLIMA -> Image(painterResource(WeatherCodes.icon(2, true)), null, Modifier.size(24.dp))
                                NavTab.MAPA -> Icon(if (active) MapTabIconFilled else MapTabIcon, null, tint = tint)
                                NavTab.CIUDADES -> Icon(if (active) CitiesTabIconFilled else CitiesTabIcon, null, tint = tint)
                                NavTab.AJUSTES -> Icon(Icons.Rounded.Settings, null, tint = tint)
                            }
                        },
                    )
                }
            }
        }
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun phoneSelectionAndRapidRetargeting() {
        content(false)
        compose.onNodeWithContentDescription(NavTab.CLIMA.label).assertIsSelected()
        compose.onNodeWithContentDescription(NavTab.MAPA.label).performClick().assertIsSelected()
        // Dispatch actual tab clicks while the animation clock is paused between frames.
        // Restore automatic advancement before reading semantics: Robolectric can defer the
        // final remeasurement/recomposition while the clock is manually controlled.
        compose.mainClock.autoAdvance = false
        for (tab in listOf(NavTab.AJUSTES, NavTab.CLIMA, NavTab.CIUDADES)) {
            compose.onNodeWithContentDescription(tab.label).performClick()
            compose.mainClock.advanceTimeByFrame()
        }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.runOnIdle { org.junit.Assert.assertEquals(NavTab.CIUDADES, selected.value) }
        compose.onNodeWithContentDescription(NavTab.CIUDADES.label).assertIsSelected()
        compose.onRoot().captureRoboImage("build/capturas/liquid-nav-telefono.png")
        compose.runOnIdle { mapEnabled.value = false }
        compose.onNodeWithContentDescription(NavTab.MAPA.label).assertIsNotEnabled()
    }

    @Test @Config(qualifiers = "w841dp-h900dp-night-xhdpi")
    fun expandedRailSelection() {
        content(true)
        compose.onNodeWithContentDescription(NavTab.AJUSTES.label).performClick().assertIsSelected()
        compose.onRoot().captureRoboImage("build/capturas/liquid-nav-plegable.png")
    }
}
