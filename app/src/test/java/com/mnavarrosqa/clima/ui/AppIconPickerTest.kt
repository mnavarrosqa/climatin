package com.mnavarrosqa.clima.ui

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.mnavarrosqa.clima.ui.theme.ClimaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class AppIconPickerTest {
    @get:Rule val compose = createComposeRule()

    private fun show(fontScale: Float = 1f) {
        Locale.setDefault(Locale.forLanguageTag("es-AR"))
        compose.setContent {
            ClimaTheme {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                    Surface(Modifier.fillMaxSize()) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            var selected by remember { mutableStateOf(AppIcon.ATMOSFERA) }
                            Text("Ícono de la app", style = MaterialTheme.typography.headlineSmall)
                            AppIconPicker(selected, { selected = it })
                            Text("Máscaras y tema", style = MaterialTheme.typography.titleMedium)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                LauncherIconPreview(AppIcon.ATMOSFERA, Modifier.size(48.dp), CircleShape)
                                LauncherIconPreview(AppIcon.ATMOSFERA, Modifier.size(48.dp), RoundedCornerShape(28))
                                LauncherIconPreview(AppIcon.ATMOSFERA, Modifier.size(48.dp), RoundedCornerShape(16))
                                LauncherIconPreview(AppIcon.ATMOSFERA, Modifier.size(48.dp), CircleShape, themed = true)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                listOf(AppIcon.RADAR, AppIcon.BRISA, AppIcon.ECLIPSE, AppIcon.MONOGRAMA).forEach {
                                    LauncherIconPreview(it, Modifier.size(48.dp), CircleShape, themed = true)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun selection() {
        show()
        compose.onNodeWithText(AppIcon.ATMOSFERA.label).assertIsSelected()
        for (choice in listOf(AppIcon.RADAR, AppIcon.BRISA, AppIcon.ECLIPSE, AppIcon.MONOGRAMA, AppIcon.NOCHE, AppIcon.ATARDECER, AppIcon.CLARO, AppIcon.ATMOSFERA)) {
            compose.onNodeWithText(choice.label).performScrollTo().performClick().assertIsSelected()
        }
    }

    private fun capture(name: String, fontScale: Float = 1f) {
        show(fontScale)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/capturas/$name.png")
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun telefono() = capture("iconos-telefono")
    @Test @Config(qualifiers = "w411dp-h891dp-night-xxhdpi")
    fun oscuro() = capture("iconos-oscuro")
    @Test @Config(qualifiers = "w841dp-h900dp-xhdpi")
    fun plegable() = capture("iconos-plegable")
    @Test @Config(qualifiers = "w1280dp-h800dp-xhdpi")
    fun tablet() = capture("iconos-tablet")
    @Test @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun letraGrande() = capture("iconos-letra-grande", 1.5f)
}
