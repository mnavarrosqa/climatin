package com.mnavarrosqa.clima.ui

import com.mnavarrosqa.clima.ui.theme.LocalDarkTheme
import com.mnavarrosqa.clima.data.tr
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import com.mnavarrosqa.clima.data.windText
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.MutableState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import java.time.LocalDateTime
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mnavarrosqa.clima.data.Hour
import com.mnavarrosqa.clima.data.WeatherCodes
import com.mnavarrosqa.clima.data.degrees
import com.mnavarrosqa.clima.data.shortHour
import com.mnavarrosqa.clima.data.compactHour
import com.mnavarrosqa.clima.data.mmText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Icon

private val SLOT = 60.dp

/** Curva de temperatura por hora con íconos y probabilidad de lluvia, desplazable de costado. */
@Composable
fun HourlyChart(
    hours: List<Hour>,
    modifier: Modifier = Modifier,
    sunEvents: List<SunEvent> = emptyList(),
    /** Temperatura de ayer a la misma hora, alineada con [hours]: línea punteada para comparar. */
    yesterday: List<Double?> = emptyList(),
    /** Alertas vigentes en estas horas: una franja de su color arriba del gráfico. */
    alerts: List<AlertSpan> = emptyList(),
    // El inicio adaptativo puede conservar ambos estados cuando el gráfico cambia de panel.
    selectionState: MutableState<Int?>? = null,
    scrollState: ScrollState? = null,
) {
    if (hours.isEmpty()) return
    // Los colores salen de la superficie donde está el gráfico: blancos sobre el vidrio del
    // pronóstico, los del tema en la hoja de un día.
    val ink = surfaceInk()
    // Una entrada de caché por hora: si no, al dibujar la curva se vuelven a medir los 24 textos en cada cuadro.
    val measurer = rememberTextMeasurer(cacheSize = 32)
    // Recordado: el dibujo en caché del gráfico se rearma si cambia algo de lo que usa, y un estilo
    // nuevo en cada recomposición (al tocar una hora) lo rearmaba entero.
    val baseLabel = MaterialTheme.typography.labelLarge
    val labelStyle = remember(baseLabel, ink.content) { baseLabel.copy(color = ink.content) }
    // La escala incluye la línea de ayer, para que no se salga del gráfico.
    val ghost = yesterday.takeIf { list -> list.size == hours.size && list.count { it != null } >= 2 }
    val min = minOf(hours.minOf { it.temperature }, ghost?.filterNotNull()?.minOrNull() ?: Double.MAX_VALUE)
    val max = maxOf(hours.maxOf { it.temperature }, ghost?.filterNotNull()?.maxOrNull() ?: -Double.MAX_VALUE)
    val span = (max - min).coerceAtLeast(1.0)
    // La curva se dibuja de izquierda a derecha al aparecer y cuando llegan datos nuevos.
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(hours.first().time, hours.size) {
        reveal.snapTo(0f)
        reveal.animateTo(1f, tween(1100, easing = EaseOutCubic))
    }

    val localSelection = rememberSaveable(hours.first().time) { mutableStateOf<Int?>(null) }
    var selected by (selectionState ?: localSelection)
    val view = LocalView.current
    val select: (Int) -> Unit = { index ->
        Haptics.tick(view)
        selected = if (selected == index) null else index
    }
    val localScroll = rememberScrollState()
    val scroll = scrollState ?: localScroll
    // Hora y marca de sol de cada columna, calculadas una vez: Hour.dateTime parsea el texto en
    // cada acceso y antes se recalculaba en cada recomposición.
    val labels = remember(hours) { hours.mapIndexed { i, h -> if (i == 0) tr("Ahora", "Now") else compactHour(h.dateTime) } }
    val sunMarks = remember(hours, sunEvents) {
        hours.map { hour ->
            val start = hour.dateTime
            sunEvents.firstOrNull { !it.time.isBefore(start) && it.time.isBefore(start.plusHours(1)) }
        }
    }
    val onDark = ink.onDark
    val lineColors = remember(hours, onDark) {
        hours.map { TempColors.forTheme(TempColors.of(it.temperature), onDark) }.let { if (it.size < 2) it + it else it }
    }
    val highlight = ink.highlight
    val ghostColor = ink.variant.copy(alpha = 0.6f)
    val rainColor = ink.rain.copy(alpha = 0.5f)
    val fillColor = ink.accent
    val dotRing = ink.knockout

    Column(modifier) {
    Column(
        Modifier
            .fadingEdges(fadeStart = { scroll.value > 0 }, fadeEnd = { scroll.canScrollForward })
            .horizontalScroll(scroll)
            .padding(horizontal = 8.dp),
    ) {
        // La curva, el relleno, los puntos y los textos se arman una vez por tamaño y datos; en cada
        // cuadro de la animación (o al tocar una hora) solo se dibujan.
        Spacer(
            Modifier
                .width(SLOT * hours.size)
                .height(84.dp)
                .pointerInput(hours.size) {
                    detectTapGestures { tap -> select((tap.x / (size.width / hours.size)).toInt().coerceIn(0, hours.lastIndex)) }
                }
                .drawWithCache {
                    val slot = size.width / hours.size
                    val top = 30.dp.toPx()
                    val bottom = size.height - 8.dp.toPx()
                    val points = hours.mapIndexed { i, h ->
                        val fraction = ((h.temperature - min) / span).toFloat()
                        Offset(slot * i + slot / 2, bottom - fraction * (bottom - top))
                    }
                    val line = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val cur = points[i]
                            val midX = (prev.x + cur.x) / 2
                            cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                        }
                    }
                    val fill = Path().apply {
                        addPath(line)
                        lineTo(points.last().x, size.height)
                        lineTo(points.first().x, size.height)
                        close()
                    }
                    val fillBrush = Brush.verticalGradient(listOf(fillColor.copy(alpha = 0.3f), fillColor.copy(alpha = 0f)))
                    val lineBrush = Brush.horizontalGradient(lineColors, startX = points.first().x, endX = points.last().x)
                    val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    val texts = hours.map { measurer.measure(it.temperature.degrees(), labelStyle) }
                    // Ayer: la misma curva suave, punteada, solo donde se sabe.
                    val ghostPath = ghost?.let { values ->
                        Path().apply {
                            var started = false
                            var prev: Offset? = null
                            values.forEachIndexed { i, t ->
                                if (t == null) {
                                    started = false
                                    return@forEachIndexed
                                }
                                val p = Offset(slot * i + slot / 2, bottom - ((t - min) / span).toFloat() * (bottom - top))
                                val last = prev
                                if (!started || last == null) moveTo(p.x, p.y) else {
                                    val midX = (last.x + p.x) / 2
                                    cubicTo(midX, last.y, midX, p.y, p.x, p.y)
                                }
                                started = true
                                prev = p
                            }
                        }
                    }
                    val ghostStroke = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())))
                    // Lluvia: barras desde abajo, más altas cuantos más milímetros (5 mm llena).
                    val rainBars = hours.indices.map { i -> (rainAfter(hours, i).second ?: 0.0).coerceIn(0.0, 5.0).toFloat() / 5f }
                    val rainMax = 22.dp.toPx()
                    val barWidth = slot * 0.36f
                    // Franjas de alerta: qué columnas cubre cada una.
                    val alertCols = hours.map { h ->
                        val start = h.dateTime
                        alerts.firstOrNull { it.start.isBefore(start.plusHours(1)) && it.end.isAfter(start) }?.color
                    }
                    val band = 4.dp.toPx()
                    val corner = CornerRadius(16.dp.toPx())
                    val gap = 4.dp.toPx()
                    val labelGap = 6.dp.toPx()
                    onDrawBehind {
                        selected?.let { index ->
                            // La columna de la hora tocada se resalta; abajo sigue en la fila de íconos.
                            drawPath(
                                Path().apply {
                                    addRoundRect(
                                        RoundRect(
                                            Rect(slot * index + gap, 0f, slot * (index + 1) - gap, size.height),
                                            topLeft = corner,
                                            topRight = corner,
                                        ),
                                    )
                                },
                                highlight,
                            )
                        }
                        alertCols.forEachIndexed { i, color ->
                            if (color != null) drawRect(color, topLeft = Offset(slot * i, 0f), size = Size(slot, band))
                        }
                        rainBars.forEachIndexed { i, fraction ->
                            if (fraction <= 0f) return@forEachIndexed
                            val h = rainMax * fraction.coerceAtLeast(0.08f)
                            drawRoundRect(
                                rainColor,
                                topLeft = Offset(slot * i + (slot - barWidth) / 2, size.height - h),
                                size = Size(barWidth, h),
                                cornerRadius = CornerRadius(barWidth / 2),
                            )
                        }
                        val visibleWidth = size.width * reveal.value
                        clipRect(right = visibleWidth) {
                            ghostPath?.let { drawPath(it, ghostColor, style = ghostStroke) }
                            drawPath(fill, fillBrush)
                            // La curva cambia de color con la temperatura, como en Mercury Weather.
                            drawPath(line, lineBrush, style = stroke)
                        }
                        points.forEachIndexed { i, p ->
                            // Cada punto aparece cuando la curva llega hasta él.
                            if (p.x > visibleWidth + slot / 2) return@forEachIndexed
                            val big = i == selected
                            drawCircle(dotRing, radius = (if (big) 7f else 5f).dp.toPx(), center = p)
                            drawCircle(lineColors[i], radius = (if (big) 5f else 3.5f).dp.toPx(), center = p)
                            val text = texts[i]
                            drawText(text, topLeft = Offset(p.x - text.size.width / 2f, p.y - text.size.height - labelGap))
                        }
                    }
                },
        )
        Row {
            hours.forEachIndexed { index, hour ->
                val label = labels[index]
                // En Open-Meteo la lluvia de cada hora es la de la hora anterior: la columna de las 16
                // muestra la de las 17 (de 16 a 17), igual que el aviso "lluvia a las 16".
                val probability = rainAfter(hours, index).first ?: 0
                val time = label
                Column(
                    // La temperatura está dibujada en el gráfico: TalkBack la lee desde acá.
                    Modifier
                        .width(SLOT)
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                        .then(if (index == selected) Modifier.background(highlight) else Modifier)
                        .clickable { select(index) }
                        .clearAndSetSemantics {
                            contentDescription = "$time: ${hour.temperature.degrees()}, ${WeatherCodes.description(hour.code)}" +
                                if (probability >= 10) ", " + tr("lluvia", "rain") + " $probability%" else ""
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(WeatherCodes.icon(hour.code, hour.isDay)),
                        contentDescription = WeatherCodes.description(hour.code),
                        modifier = Modifier.size(30.dp),
                    )
                    Text(
                        if (probability >= 10) "$probability%" else " ",
                        style = MaterialTheme.typography.labelSmall,
                        // Celeste fijo: el terciario del tema cambiaba con el color dinámico.
                        color = ink.rain,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = ink.variant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    // Si el sol sale o se pone en esta hora, se marca debajo, como en el Clima de Apple.
                    sunMarks[index]?.let { event ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (event.sunrise) ArrowUpIcon else ArrowDownIcon,
                                contentDescription = null,
                                tint = ink.sun,
                                modifier = Modifier.size(10.dp),
                            )
                            Text(
                                compactHour(event.time),
                                style = MaterialTheme.typography.labelSmall,
                                color = ink.sun,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
    if (ghost != null) {
        Text(
            tr("Punteada: ayer a la misma hora", "Dotted: yesterday at the same time"),
            style = MaterialTheme.typography.labelSmall,
            color = ink.variant,
            modifier = Modifier.padding(start = 16.dp, top = 2.dp),
        )
    }
    AnimatedVisibility(
        visible = selected != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        selected?.let { index -> hours.getOrNull(index)?.let { hour -> HourDetail(hour, rainAfter(hours, index), isNow = index == 0) } }
    }
    }
}

/** Una alerta del SMN en la hora del lugar, con el color de su nivel. */
data class AlertSpan(val start: java.time.LocalDateTime, val end: java.time.LocalDateTime, val color: Color)

/** Probabilidad y milímetros de lluvia de la hora que empieza en [index] (vienen en la siguiente). */
internal fun rainAfter(hours: List<Hour>, index: Int): Pair<Int?, Double?> {
    val source = hours.getOrNull(index + 1) ?: hours[index]
    return source.precipitationProbability to source.precipitation
}

/** Lo que pasa en la hora tocada: estado, sensación térmica, viento y lluvia. */
@Composable
private fun HourDetail(hour: Hour, rain: Pair<Int?, Double?>, isNow: Boolean) {
    val colors = MaterialTheme.colorScheme
    val time = if (isNow) tr("Ahora", "Now") else shortHour(hour.dateTime)
    val facts = listOfNotNull(
        hour.feelsLike?.let { tr("Sensación", "Feels like") + " ${it.degrees()}" },
        hour.windSpeed?.let { tr("Viento", "Wind") + " ${windText(it)}" },
        rain.first?.takeIf { it > 0 }?.let { tr("Lluvia", "Rain") + " $it%" },
        rain.second?.takeIf { it > 0 }?.let { mmText(it) },
    )
    // Sobre el vidrio del cielo, un recuadro más claro del mismo vidrio; en una hoja, el del tema.
    val ink = LocalSurfaceInk.current
    Surface(
        color = ink?.highlight ?: colors.secondaryContainer,
        contentColor = ink?.content ?: colors.onSecondaryContainer,
        shape = ClimaShapes.inner,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(WeatherCodes.icon(hour.code, hour.isDay)),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "$time · ${hour.temperature.degrees()} · ${WeatherCodes.description(hour.code)}",
                    style = MaterialTheme.typography.titleSmall,
                )
                if (facts.isNotEmpty()) {
                    Text(facts.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

/** Desvanece los bordes de una fila desplazable para que se note que sigue. */
private fun Modifier.fadingEdges(fadeStart: () -> Boolean, fadeEnd: () -> Boolean): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val edge = (32.dp.toPx() / size.width).coerceIn(0f, 0.5f)
            drawRect(
                Brush.horizontalGradient(
                    0f to if (fadeStart()) Color.Transparent else Color.Black,
                    edge to Color.Black,
                    1f - edge to Color.Black,
                    1f to if (fadeEnd()) Color.Transparent else Color.Black,
                ),
                blendMode = BlendMode.DstIn,
            )
        }

/** Amanecer o atardecer, para marcarlo en la fila de horas. */
data class SunEvent(val time: LocalDateTime, val sunrise: Boolean)

fun sunEventsOf(days: List<com.mnavarrosqa.clima.data.Day>): List<SunEvent> = days.flatMap { day ->
    listOfNotNull(
        runCatching { SunEvent(LocalDateTime.parse(day.sunrise), true) }.getOrNull(),
        runCatching { SunEvent(LocalDateTime.parse(day.sunset), false) }.getOrNull(),
    )
}
