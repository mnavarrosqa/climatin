package com.mnavarrosqa.clima.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Los recursos tienen un lienzo adaptable de 108dp: mostramos la zona central de 72dp. */
@Composable
internal fun LauncherIconPreview(
    icon: AppIcon,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28),
    themed: Boolean = false,
) {
    Box(modifier.clip(shape).background(MaterialTheme.colorScheme.secondaryContainer)) {
        val layer = Modifier.fillMaxSize().graphicsLayer {
            scaleX = 1.5f
            scaleY = 1.5f
        }
        if (themed) {
            Image(painterResource(icon.monochrome), null, layer,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer))
        } else {
            Image(painterResource(icon.background), null, layer)
            Image(painterResource(icon.foreground), null, layer)
        }
    }
}

/** Las opciones siempre quedan visibles y con etiquetas completas, incluso con letra grande. */
@Composable
internal fun AppIconPicker(
    current: AppIcon,
    onSelect: (AppIcon) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainer, shape = ClimaShapes.tile) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(12.dp)) {
            val fontScale = LocalDensity.current.fontScale
            val minWidth = if (fontScale >= 1.3f) 142f else 102f
            val columns = (maxWidth.value / minWidth).toInt().coerceIn(1, 4)
            Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppIcon.entries.chunked(columns).forEach { icons ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        icons.forEach { icon ->
                            val selected = current == icon
                            Column(
                                Modifier.weight(1f)
                                    .clip(ClimaShapes.inner)
                                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(icon) })
                                    .padding(horizontal = 2.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(Modifier.size(70.dp).border(
                                    width = if (selected) 2.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(28),
                                ).padding(4.dp)) {
                                    LauncherIconPreview(icon, Modifier.fillMaxSize())
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.align(Alignment.BottomEnd).size(20.dp)
                                                .background(MaterialTheme.colorScheme.primary, CircleShape).padding(3.dp))
                                    }
                                }
                                Text(icon.label, style = MaterialTheme.typography.labelMedium,
                                    textAlign = TextAlign.Center,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        repeat(columns - icons.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
