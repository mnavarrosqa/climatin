package com.mnavarrosqa.clima.ui

import android.app.Application
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.mnavarrosqa.clima.data.RainFrame
import com.mnavarrosqa.clima.data.RainMap
import com.mnavarrosqa.clima.data.WeatherCodes
import com.mnavarrosqa.clima.ui.theme.ClimaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.ZoneId
import java.util.Locale
import kotlin.math.exp
import kotlin.math.roundToInt

/** UI real de los controles; mapa y precipitaciones son fixtures, no red ni datos físicos. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class RadarChromeTest {
    @get:Rule val compose = createComposeRule()

    private fun content(fontScale: Float = 1f, initial: Float = 3f) {
        Locale.setDefault(Locale.forLanguageTag("es-AR"))
        val rain = listOf(0f, .3f, .8f, 1.2f, 2.6f, 4f, 6f, 4f, 2.5f, 1.4f, .6f, .3f, .1f, 0f, 0f, 0f)
        val now = java.time.LocalDateTime.of(2026, 12, 20, 20, 0).toEpochSecond(java.time.ZoneOffset.UTC)
        val frames = rain.mapIndexed { i, mm ->
            RainFrame(now + (i - 3) * 3600L, FloatArray(RainMap.COLUMNS * RainMap.ROWS) { k ->
                val x = (k % RainMap.COLUMNS - (5 + i * .14)).toDouble() / 3
                val y = (k / RainMap.COLUMNS - 6).toDouble() / 4
                ((mm + .7) * 2.5 * exp(-x*x-y*y)).toFloat()
            })
        }
        val overlays = frames.map(RainMap::overlay)
        compose.setContent {
            ClimaTheme {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val rail = maxWidth >= NavRailMinWidth && maxHeight >= 320.dp
                        var selected by remember { mutableFloatStateOf(initial) }
                        var playing by remember { mutableStateOf(false) }
                        var info by remember { mutableStateOf(false) }
                        var zoom by remember { mutableFloatStateOf(7f) }
                        val index = selected.roundToInt().coerceIn(0, frames.lastIndex)
                        val source = radarSourceFor(frames[index].epochSeconds, index in 1..3, now)
                        CompositionLocalProvider(LocalBottomBarSpace provides if (rail) 0.dp else BottomBarSpace) {
                            Box(Modifier.fillMaxSize().padding(start = if (rail) navRailSpace(fontScale) else 0.dp)) {
                                Canvas(Modifier.fillMaxSize()) {
                                    drawRect(Color(0xFF1B232C))
                                    // Basemap esquemático fijo; el overlay usa la paleta real de RainMap.
                                    for (i in 0..12) {
                                        val y = size.height * i / 12f
                                        drawLine(Color(0xFF44505B), Offset(0f, y), Offset(size.width, y + size.height * .10f), strokeWidth = 1f)
                                        val x = size.width * i / 12f
                                        drawLine(Color(0xFF34414B), Offset(x, 0f), Offset(x - size.width * .11f, size.height), strokeWidth = 1f)
                                    }
                                    drawImage(overlays[index], dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                                        filterQuality = FilterQuality.High)
                                    drawCircle(Color(0xFFB8DAFF), radius = 7.dp.toPx(), center = Offset(size.width * .56f, size.height * .40f))
                                    drawCircle(Color(0xFF367BD4), radius = 4.dp.toPx(), center = Offset(size.width * .56f, size.height * .40f))
                                }
                                RadarChrome(
                                    placeName = "Córdoba", display = RadarDisplay(
                                        source = source, time = String.format(Locale.US, "%02d:00", (20 + index - 3 + 24) % 24),
                                        day = if (index >= 7) "lunes 21 de diciembre" else "domingo 20 de diciembre",
                                        relative = if(index == 3) "ahora" else if(index < 3) "hace ${3-index} h" else "en ${index-3} h",
                                        center = if(source == RadarSource.OBSERVED) "Lluvia según el radar" else "Lluvia moderada · 2,6 mm",
                                        modelTimelineKnown = true),
                                    playing = playing, hasTimeline = true, atNow = index == 3, showInfo = info,
                                    canZoomIn = zoom < 9, canZoomOut = zoom > 4,
                                    onCenter = { zoom = 7f }, onZoomIn = { zoom++ }, onZoomOut = { zoom-- },
                                    onPlay = { playing = !playing }, onNow = { selected = 3f; playing = false },
                                    onRetry = {}, onInfo = { info = !info }, canAddPlace = true,
                                ) {
                                    RainTimeline(frames = frames, rain = rain, position = { selected },
                                        current = index, stateText = source.label, radarSpan = 1f..3f,
                                        nowPosition = 3f, zone = ZoneId.of("UTC"),
                                        onScrub = { selected = it; playing = false })
                                }
                            }
                        }
                        FloatingNavBar(
                            selected = NavTab.MAPA, overSky = false, onSelect = {}, mapEnabled = true,
                            icon = { tab, tint, _ ->
                                when (tab) {
                                    NavTab.CLIMA -> Image(painterResource(WeatherCodes.icon(2)), null, Modifier.size(24.dp))
                                    NavTab.MAPA -> Icon(MapTabIcon, null, tint = tint)
                                    NavTab.CIUDADES -> Icon(CitiesTabIcon, null, tint = tint)
                                    NavTab.AJUSTES -> Icon(Icons.Rounded.Settings, null, tint = tint)
                                }
                            },
                            modifier = if (rail) Modifier.align(Alignment.CenterStart).padding(start = 12.dp)
                                else Modifier.align(Alignment.BottomCenter).padding(horizontal = 12.dp, vertical = 12.dp),
                            vertical = rail,
                        )
                    }
                }
            }
        }
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun controlsSwitchSourcesAndReturnToNow() {
        content()
        compose.onNodeWithText("Radar observado").assertExists()
        compose.onNodeWithContentDescription("Reproducir").performClick()
        compose.onNodeWithContentDescription("Pausar").assertExists()
        compose.onNodeWithContentDescription("Línea de tiempo de la lluvia")
            .performSemanticsAction(SemanticsActions.SetProgress) { it(7f) }
        compose.waitForIdle()
        compose.onNodeWithText("Pronóstico").assertExists()
        compose.onNode(hasText("Ahora") and hasClickAction()).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Radar observado").assertExists()
        compose.onNodeWithContentDescription("Ver la ayuda y las fuentes").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Ocultar la ayuda y las fuentes").assertExists()
        compose.onNodeWithContentDescription("Acercar").performClick()
        compose.onNodeWithContentDescription("Acercar").performClick().assertIsNotEnabled()
        compose.onNodeWithContentDescription("Volver al lugar").performClick()
        compose.onNodeWithContentDescription("Acercar").assertIsEnabled()
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun radarTelefono() { content(); compose.onRoot().captureRoboImage("build/capturas/radar-telefono.png") }

    @Test @Config(qualifiers = "w841dp-h900dp-xhdpi")
    fun radarPlegable() { content(initial = 6f); compose.onRoot().captureRoboImage("build/capturas/radar-plegable.png") }

    @Test @Config(qualifiers = "w841dp-h900dp-xhdpi")
    fun radarLetraGrande() { content(fontScale = 1.5f); compose.onRoot().captureRoboImage("build/capturas/radar-letra-grande.png") }

    @Test @Config(qualifiers = "w891dp-h411dp-xhdpi")
    fun radarApaisado() { content(); compose.onRoot().captureRoboImage("build/capturas/radar-apaisado.png") }
}
