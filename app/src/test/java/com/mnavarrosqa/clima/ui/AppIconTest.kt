package com.mnavarrosqa.clima.ui

import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class AppIconTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test fun defaultAndLegacyAliasesKeepTheirIdentity() {
        assertEquals(".MainActivity", AppIcon.ATMOSFERA.componentName(context).className.removePrefix("com.mnavarrosqa.clima"))
        assertEquals(AppIcon.ATMOSFERA, AppIcon.readEnabled(context))
        val old = mapOf(AppIcon.NOCHE to ".IconoNoche", AppIcon.ATARDECER to ".IconoAtardecer", AppIcon.CLARO to ".IconoClaro")
        for ((choice, suffix) in old) {
            assertEquals("com.mnavarrosqa.clima" + suffix, choice.componentName(context).className)
            // Estado que deja la versión anterior cuando se selecciona una paleta alternativa.
            val pm = context.packageManager
            pm.setComponentEnabledSetting(AppIcon.ATMOSFERA.componentName(context),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
            pm.setComponentEnabledSetting(choice.componentName(context),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
            assertEquals(choice, AppIcon.readEnabled(context))
            pm.setComponentEnabledSetting(choice.componentName(context),
                PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP)
        }
    }

    @Test fun everyChoiceEnablesOnlyItsOwnAlias() {
        for (choice in AppIcon.entries + listOf(AppIcon.RADAR, AppIcon.BRISA, AppIcon.ATMOSFERA)) {
            AppIcon.enableAlias(context, choice)
            assertEquals(choice, AppIcon.readEnabled(context))
            for (other in AppIcon.entries) {
                assertEquals(if (choice == other) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    context.packageManager.getComponentEnabledSetting(other.componentName(context)))
            }
        }
    }

    @Test fun allIconsAreAdaptiveAndHaveThemedLayersAndAliases() {
        assertEquals(8, AppIcon.entries.size)
        assertEquals(8, AppIcon.entries.map { it.componentName(context) }.toSet().size)
        for (icon in AppIcon.entries) {
            val native = context.getDrawable(icon.launcher) as AdaptiveIconDrawable
            assertNotNull(icon.name + " background", native.background)
            assertNotNull(icon.name + " foreground", native.foreground)
            assertNotNull(icon.name + " monochrome", native.monochrome)
            assertNotNull(context.getDrawable(icon.background))
            assertNotNull(context.getDrawable(icon.foreground))
            assertNotNull(context.getDrawable(icon.monochrome))
            @Suppress("DEPRECATION")
            val info = context.packageManager.getActivityInfo(icon.componentName(context), PackageManager.MATCH_DISABLED_COMPONENTS)
            assertTrue(info.targetActivity?.endsWith(".ClimaActivity") == true)
        }
    }
}
