package com.mnavarrosqa.clima.ui

import android.app.ActivityManager
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp

/**
 * Reuse the GPU display list of the screen behind the navigation. No bitmap copy or
 * readback: the screen is drawn normally and a small second layer is cropped and blurred.
 * The navigation itself is never part of the source (no feedback/recursive blur).
 */
@Stable
class NavBackdrop internal constructor(internal val layer: GraphicsLayer) {
    internal var sourceOrigin by mutableStateOf<Offset?>(null)
        private set

    internal fun captureModifier(): Modifier = Modifier
        .onGloballyPositioned { sourceOrigin = it.positionInRoot() }
        .drawWithContent {
            layer.record { this@drawWithContent.drawContent() }
            drawLayer(layer)
        }
}

/** Only enable real backdrop blur where RenderEffect and accelerated drawing are available. */
@Composable
internal fun rememberNavBackdrop(enabled: Boolean): NavBackdrop? {
    val view = LocalView.current
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val lowRam = remember(context) {
        context.getSystemService(ActivityManager::class.java)?.isLowRamDevice == true
    }
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        isPreview || !view.isHardwareAccelerated || lowRam
    ) return null

    val layer = rememberGraphicsLayer()
    return remember(layer) { NavBackdrop(layer) }
}

/** Place underneath the tint/indicator. Modifier.blur uses a local GPU layer on Android 12+. */
@Composable
internal fun NavBackdropGlass(backdrop: NavBackdrop, radius: Dp, modifier: Modifier = Modifier) {
    var origin by remember { mutableStateOf<Offset?>(null) }
    Box(
        modifier
            .onGloballyPositioned { origin = it.positionInRoot() }
            .blur(radius)
            .drawBehind {
                val source = backdrop.sourceOrigin ?: return@drawBehind
                val destination = origin ?: return@drawBehind
                translate(source.x - destination.x, source.y - destination.y) {
                    drawLayer(backdrop.layer)
                }
            },
    )
}
