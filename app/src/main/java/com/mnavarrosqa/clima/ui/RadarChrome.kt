package com.mnavarrosqa.clima.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mnavarrosqa.clima.data.RainMap
import com.mnavarrosqa.clima.data.tr

internal data class RadarDisplay(
    val source: RadarSource,
    val time: String? = null,
    val relative: String? = null,
    val day: String? = null,
    val center: String? = null,
    val probe: String? = null,
    val error: String? = null,
    val loading: Boolean = false,
    val modelTimelineKnown: Boolean = false,
)

/** Pares de texto y color consistentes con la fuente que está dibujada. */
internal val RadarSource.label: String
    get() = when (this) {
        RadarSource.LOADING -> tr("Mapa de lluvia", "Rain map")
        RadarSource.OBSERVED -> tr("Radar observado", "Observed radar")
        RadarSource.ESTIMATE -> tr("Estimación del modelo", "Model estimate")
        RadarSource.FORECAST -> tr("Pronóstico", "Forecast")
    }

private val RadarSource.provider: String?
    get() = when (this) {
        RadarSource.LOADING -> null
        RadarSource.OBSERVED -> "RainViewer"
        RadarSource.ESTIMATE, RadarSource.FORECAST -> "Open-Meteo"
    }

/** Vidrio del mapa: suficiente contraste incluso cuando la lluvia es blanca. */
private val RadarGlass = SkySurface.Tint.copy(alpha = 0.91f)

/**
 * Interfaz del mapa independiente de las descargas y del Canvas geográfico.
 * Todos los estados y acciones provienen del motor existente; no hay datos de ejemplo en producción.
 */
@Composable
internal fun RadarChrome(
    placeName: String,
    display: RadarDisplay,
    playing: Boolean,
    hasTimeline: Boolean,
    atNow: Boolean,
    showInfo: Boolean,
    canZoomIn: Boolean,
    canZoomOut: Boolean,
    onCenter: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onPlay: () -> Unit,
    onNow: () -> Unit,
    onRetry: () -> Unit,
    onInfo: () -> Unit,
    canAddPlace: Boolean,
    modifier: Modifier = Modifier,
    timeline: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        val spec = radarPanelSpec(maxWidth.value, maxHeight.value, LocalDensity.current.fontScale)
        val bottomSpace = maxOf(12.dp, LocalBottomBarSpace.current)
        val controlsHeight = minOf(
            maxHeight * (if (spec.docked) 0.77f else 0.60f),
            (maxHeight - bottomSpace - (if (spec.docked && spec.zoomInHeader) 64.dp else 120.dp)).coerceAtLeast(0.dp),
        )
        val panelPosition = if (spec.docked) Alignment.BottomStart else Alignment.BottomCenter
        Column(
            Modifier.align(Alignment.TopStart).fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                Surface(
                    color = RadarGlass, contentColor = SkySurface.content,
                    shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, SkySurface.border),
                    modifier = Modifier.widthIn(max = 280.dp),
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(20.dp))
                        Column {
                            Text(placeName, style = MaterialTheme.typography.titleSmall,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (!spec.zoomInHeader && placeName != tr("Mapa de lluvia", "Rain map")) {
                                Text(tr("Mapa de lluvia", "Rain map"), style = MaterialTheme.typography.labelSmall,
                                    color = SkySurface.contentVariant)
                            }
                        }
                    }
                }
                }
                if (spec.zoomInHeader) {
                    RadarMapButton(onZoomIn, canZoomIn) { Icon(Icons.Rounded.Add, tr("Acercar", "Zoom in")) }
                    RadarMapButton(onZoomOut, canZoomOut) { MinusGlyph(tr("Alejar", "Zoom out")) }
                }
                RadarMapButton(onCenter) { Icon(Icons.Rounded.LocationOn, tr("Volver al lugar", "Back to the place")) }
            }
            if (display.source != RadarSource.LOADING) RadarLegend(display.source,
                Modifier.align(if (spec.docked && spec.zoomInHeader) Alignment.End else Alignment.Start))
        }
        if (!spec.zoomInHeader) {
            // En una sola columna, ubicamos los botones dentro del espacio que deja
            // el panel, para que no queden detrás de él si se amplía el texto.
            val zoomPosition = if (spec.docked) Modifier.align(Alignment.CenterEnd)
                else Modifier.align(Alignment.TopEnd).padding(top =
                    ((maxHeight - controlsHeight - bottomSpace - 104.dp) * 0.55f).coerceAtLeast(72.dp))
            Column(zoomPosition.padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RadarMapButton(onZoomIn, canZoomIn) { Icon(Icons.Rounded.Add, tr("Acercar", "Zoom in")) }
                RadarMapButton(onZoomOut, canZoomOut) { MinusGlyph(tr("Alejar", "Zoom out")) }
            }
        }
        RadarPlaybackPanel(
            display, playing, hasTimeline, atNow, showInfo, onPlay, onNow, onRetry, onInfo,
            canAddPlace,
            modifier = Modifier.align(panelPosition).padding(start = 12.dp, end = 12.dp, bottom = bottomSpace)
                .width(spec.widthDp.dp).heightIn(max = controlsHeight),
            timeline = timeline,
        )
    }
}

@Composable
private fun RadarMapButton(onClick: () -> Unit, enabled: Boolean = true, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick, enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) RadarGlass else RadarGlass.copy(alpha = 0.65f),
        contentColor = if (enabled) SkySurface.content else SkySurface.contentVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, SkySurface.barBorder),
    ) { Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { content() } }
}

/** El radar no entrega mm/h (solo colores). No le aplicamos una escala de Open-Meteo. */
@Composable
internal fun RadarLegend(source: RadarSource, modifier: Modifier = Modifier) {
    Surface(
        color = RadarGlass, contentColor = SkySurface.content,
        shape = ClimaShapes.inner, border = BorderStroke(1.dp, SkySurface.border),
        modifier = modifier.widthIn(max = 206.dp).semantics(mergeDescendants = true) {},
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (source == RadarSource.OBSERVED) {
                Text(tr("Señal del radar", "Radar signal"), style = MaterialTheme.typography.labelLarge)
                Text(tr("Intensidad relativa · sin mm/h", "Relative intensity · no mm/h"),
                    style = MaterialTheme.typography.labelSmall, color = SkySurface.contentVariant)
            } else {
                Text(tr("Precipitación estimada", "Estimated precipitation"), style = MaterialTheme.typography.labelLarge)
                Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(
                    Brush.horizontalGradient(listOf(0.4f, 3f, 8f, 25f).map {
                        Color(RainMap.rainColor(it) or 0xFF000000.toInt())
                    })))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tr("Ligera", "Light"), style = MaterialTheme.typography.labelSmall, color = SkySurface.contentVariant)
                    Text(tr("Extrema", "Extreme"), style = MaterialTheme.typography.labelSmall, color = SkySurface.contentVariant)
                }
            }
        }
    }
}

/** Preferencia: el panel de abajo del mapa abierto (true) o achicado a una fila. */
private const val PANEL_OPEN = "mapa_panel_abierto"

@Composable
internal fun RadarPlaybackPanel(
    display: RadarDisplay,
    playing: Boolean,
    hasTimeline: Boolean,
    atNow: Boolean,
    showInfo: Boolean,
    onPlay: () -> Unit,
    onNow: () -> Unit,
    onRetry: () -> Unit,
    onInfo: () -> Unit,
    canAddPlace: Boolean,
    modifier: Modifier = Modifier,
    timeline: @Composable () -> Unit,
) {
    Surface(color = RadarGlass, contentColor = SkySurface.content, shape = ClimaShapes.card,
        border = BorderStroke(1.dp, SkySurface.border), modifier = modifier) {
        OnSkyGlass {
            val ink = surfaceInk()
            val accent = if (display.source == RadarSource.OBSERVED) ink.accent else SkySurface.content
            // Abierto ocupaba media pantalla y tapaba el mapa: se puede achicar a una fila y la
            // elección se recuerda entre aperturas.
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences("clima", android.content.Context.MODE_PRIVATE) }
            var expanded by rememberSaveable { mutableStateOf(prefs.getBoolean(PANEL_OPEN, true)) }
            val toggle = {
                expanded = !expanded
                prefs.edit().putBoolean(PANEL_OPEN, expanded).apply()
            }
            val turn by animateFloatAsState(if (expanded) 0f else 180f, Motion.snappy(), label = "flecha panel")
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth().height(3.dp)) {
                    if (display.loading) LinearProgressIndicator(
                        color = ink.accent, trackColor = ink.track,
                        modifier = Modifier.fillMaxWidth().height(2.dp).semantics {
                            contentDescription = tr("Cargando", "Loading")
                        },
                    )
                }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // La fila se reordena en pantallas estrechas o con letra ampliada,
                    // sin abreviar el nombre de la fuente ni achicar las áreas táctiles.
                    val stacked = maxWidth < (295f * LocalDensity.current.fontScale.coerceIn(1f, 1.8f)).dp
                    val glassButton = ButtonDefaults.textButtonColors(
                        contentColor = ink.accent, disabledContentColor = ink.variant.copy(alpha = 0.65f),
                    )
                    @Composable
                    fun Source(modifier: Modifier = Modifier) {
                        if (!expanded) {
                            // Compacto: fuente, hora y cuánto falta en una sola línea.
                            Text(
                                listOfNotNull(display.source.label, display.time, display.relative).joinToString(" · "),
                                style = MaterialTheme.typography.titleSmall,
                                color = ink.content,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = modifier,
                            )
                            return
                        }
                        Column(modifier) {
                            AnimatedContent(targetState = display.source, transitionSpec = { Motion.tabSwitch() },
                                label = "fuente del radar") { source ->
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(Modifier.size(7.dp).clip(CircleShape).background(
                                        if (source == RadarSource.OBSERVED) ink.accent else ink.variant))
                                    Text(source.label, style = MaterialTheme.typography.labelLarge,
                                        color = accent, fontWeight = FontWeight.Medium)
                                }
                            }
                            display.time?.let { Text(it, style = MaterialTheme.typography.headlineSmall,
                                color = ink.content, fontWeight = FontWeight.SemiBold) }
                            val detail = listOfNotNull(display.day, display.relative).joinToString(" · ")
                            if (detail.isNotEmpty()) Text(detail, style = MaterialTheme.typography.labelSmall,
                                color = ink.variant)
                        }
                    }
                    @Composable
                    fun Play() {
                        if (!hasTimeline) return
                        val scale by animateFloatAsState(if (playing) 1f else 0.96f, Motion.snappy(), label = "reproducir")
                        FilledTonalIconButton(
                            onClick = onPlay, modifier = Modifier.size(48.dp).semantics {
                                stateDescription = if (playing) tr("Reproduciendo", "Playing") else tr("En pausa", "Paused")
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = ink.content, contentColor = SkySurface.Tint),
                        ) {
                            Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
                                if (playing) PauseGlyph(tr("Pausar", "Pause"))
                                else Icon(Icons.Rounded.PlayArrow, tr("Reproducir", "Play"))
                            }
                        }
                    }
                    @Composable
                    fun Toggle() {
                        IconButton(onClick = toggle, modifier = Modifier.size(48.dp)) {
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                contentDescription = if (expanded) tr("Achicar el panel", "Collapse the panel")
                                    else tr("Agrandar el panel", "Expand the panel"),
                                tint = ink.variant,
                                modifier = Modifier.graphicsLayer { rotationZ = turn },
                            )
                        }
                    }
                    @Composable
                    fun Now() {
                        if (hasTimeline) TextButton(onClick = onNow, enabled = !atNow || playing,
                            colors = glassButton, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(tr("Ahora", "Now"))
                        }
                    }
                    if (stacked && expanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Source(Modifier.weight(1f))
                                Toggle()
                            }
                            if (hasTimeline) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Play()
                                Spacer(Modifier.weight(1f))
                                Now()
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (expanded) 10.dp else 6.dp)) {
                            Play()
                            Source(Modifier.weight(1f))
                            // Achicado y angosto, "Ahora" no entra: queda la flecha para abrir.
                            if (expanded || !stacked) Now()
                            Toggle()
                        }
                    }
                }
                // El error se ve siempre, aunque el panel esté achicado.
                display.error?.let { message ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(message, style = MaterialTheme.typography.bodySmall, color = ink.content, modifier = Modifier.weight(1f))
                        TextButton(onClick = onRetry,
                            colors = ButtonDefaults.textButtonColors(contentColor = ink.accent)) { Text(tr("Reintentar", "Retry")) }
                    }
                }
                AnimatedVisibility(expanded, enter = expandVertically(animationSpec = Motion.gentle()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = Motion.gentle()) + fadeOut()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val contextText = display.probe?.let { tr("Punto seleccionado: ", "Selected point: ") + it }
                    ?: display.center?.let { tr("Centro del mapa: ", "Map center: ") + it }
                contextText?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = ink.content) }
                if (hasTimeline) {
                    if (display.modelTimelineKnown) Text(tr("Lluvia estimada en el centro", "Estimated rain at map center"),
                        style = MaterialTheme.typography.labelSmall, color = ink.variant)
                    timeline()
                } else if (display.loading && display.error == null) {
                    Text(tr("Cargando…", "Loading…"), style = MaterialTheme.typography.bodySmall, color = ink.variant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(display.source.provider?.let { "$it · ${display.source.label}" }
                        ?: tr("Fuentes y ayuda", "Sources and help"), style = MaterialTheme.typography.labelSmall,
                        color = ink.variant, modifier = Modifier.weight(1f))
                    IconButton(onClick = onInfo, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Info,
                            contentDescription = if (showInfo) tr("Ocultar la ayuda y las fuentes", "Hide help and sources")
                                else tr("Ver la ayuda y las fuentes", "Show help and sources"),
                            tint = if (showInfo) ink.accent else ink.variant)
                    }
                }
                AnimatedVisibility(showInfo, enter = expandVertically(animationSpec = Motion.gentle()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = Motion.gentle()) + fadeOut()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (canAddPlace) tr("Tocá el mapa para consultar un punto; mantené apretado para agregar una ciudad.",
                            "Tap the map to inspect a point; long-press to add a city.")
                            else tr("Tocá el mapa para consultar un punto.", "Tap the map to inspect a point."),
                            style = MaterialTheme.typography.bodySmall, color = ink.variant)
                        Text(tr("RainViewer muestra señal observada donde hay cobertura; Open-Meteo estima la lluvia pasada o futura. Las barras de la línea de tiempo son del modelo, no mediciones del radar.",
                            "RainViewer shows observed signals where coverage is available; Open-Meteo estimates past or future rain. Timeline bars are model estimates, not radar measurements."),
                            style = MaterialTheme.typography.bodySmall, color = ink.variant)
                        Text("RainViewer · Open-Meteo · Esri, HERE, Garmin, © OpenStreetMap",
                            style = MaterialTheme.typography.labelSmall, color = ink.variant)
                    }
                }
                }
                }
            }
        }
    }
}
