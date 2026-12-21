package com.mnavarrosqa.clima.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mnavarrosqa.clima.data.tr
import kotlin.math.roundToInt

/** Pestañas de la barra de abajo. */
enum class NavTab { CLIMA, MAPA, CIUDADES, AJUSTES }

/**
 * Lo que tapa la barra flotante abajo (alto y margen): las listas lo suman a su relleno de abajo
 * para que lo último se pueda leer. Sin barra, 0. No cambia cuando la barra se esconde al
 * desplazar: si cambiara, las listas saltarían.
 */
val LocalBottomBarSpace = compositionLocalOf { 0.dp }

/** Alto de la píldora. */
private val BarHeight: Dp = 60.dp

/** Alto de la barra más su margen con el borde (12 dp arriba y abajo, lo que pone la raíz). */
val BottomBarSpace: Dp = BarHeight + 24.dp

/** Ancho desde el que la barra va de costado, como riel (plegable abierto, tablet, teléfono apaisado). */
val NavRailMinWidth: Dp = 720.dp

/** Ancho del riel. */
internal fun navRailWidth(fontScale: Float): Dp = 72.dp * fontScale.coerceIn(1f, 2f)

/** Ancho del riel más sus márgenes. */
internal fun navRailSpace(fontScale: Float): Dp = navRailWidth(fontScale) + 24.dp

/**
 * Lo que ocupa el riel del lado de inicio, o 0 si la barra va abajo. La raíz ya corre el contenido
 * de las pantallas: no hay que sumarlo de nuevo. Sirve para lo que se dibuja fuera de ese contenido
 * (o para saber si la barra está de costado).
 */
val LocalNavRailSpace = compositionLocalOf { 0.dp }

/** Cuántas "pestañas" de ancho suma la elegida: lleva el nombre al lado del ícono. */
private const val SELECTED_EXTRA = 2f

/** Margen de la píldora con sus pestañas. */
private val PillPadding = 6.dp

/** La marca de la elegida en la píldora: su alto, su margen con la pestaña y su relleno. */
private val IndicatorHeight = 46.dp
private val IndicatorInset = 4.dp
private val IndicatorPadding = 12.dp

/** Separación entre ícono y nombre en la píldora. */
private val LabelGap = 6.dp

/** El riel: alto de cada pestaña, hueco entre ellas y margen arriba y abajo. */
private val RailItemHeight = 60.dp
private val RailItemGap = 4.dp
private val RailPadding = 8.dp

/** Acabado personalizable de la cápsula, compartido por la píldora y el riel. */
data class LiquidNavStyle(
    val blurRadius: Dp = 16.dp,
    val skyOpacity: Float = 0.64f,
    val surfaceOpacity: Float = 0.76f,
    val highlightAlpha: Float = 0.13f,
    val shadowElevation: Dp = 6.dp,
)

/**
 * Barra de navegación flotante y translúcida, como una píldora sobre el contenido. Sobre el cielo
 * va como vidrio oscuro con íconos blancos; sobre Ciudades y Ajustes toma los colores del tema.
 * Los dos extremos de la marca se animan con resortes distintos: se estira y recupera su forma.
 * En la píldora solo la
 * elegida muestra su nombre (al lado del ícono) y las otras quedan en ícono. Con [vertical] es un
 * riel para el borde de inicio en pantallas anchas, con ícono y nombre en todas.
 *
 * [icon] recibe la pestaña, el color y si está elegida (para el ícono lleno o de contorno).
 */
@Composable
fun FloatingNavBar(
    selected: NavTab,
    overSky: Boolean,
    onSelect: (NavTab) -> Unit,
    mapEnabled: Boolean,
    icon: @Composable (NavTab, Color, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    backdrop: NavBackdrop? = null,
    style: LiquidNavStyle = LiquidNavStyle(),
) {
    val hasBlur = backdrop != null && style.blurRadius > 0.dp
    val container by animateColorAsState(
        // Sobre el cielo, el mismo vidrio que las tarjetas pero más opaco: su texto blanco pasa
        // por detrás y con menos se mezclaba con el de la barra.
        if (overSky) {
            if (hasBlur) SkySurface.bar.copy(alpha = style.skyOpacity.coerceIn(0f, 1f)) else SkySurface.bar
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                alpha = if (hasBlur) style.surfaceOpacity.coerceIn(0f, 1f) else 0.92f,
            )
        },
        label = "barra fondo",
    )
    val selectedContent = if (overSky) SkySurface.content else MaterialTheme.colorScheme.onSecondaryContainer
    val otherContent = if (overSky) SkySurface.contentVariant else MaterialTheme.colorScheme.onSurfaceVariant
    val indicator by animateColorAsState(
        if (overSky) Color.White.copy(alpha = 0.30f)
        else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.88f),
        label = "indicador vidrio",
    )
    val border = if (overSky) SkySurface.barBorder else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
    val highlight = Color.White.copy(alpha = style.highlightAlpha.coerceIn(0f, 1f))
    // Centro de referencia para detectar un cambio de dirección incluso durante otro movimiento.
    val target = selected.ordinal.toFloat()
    val position = animateFloatAsState(target, Motion.gentle(), label = "centro pestaña")
    val forward = remember(selected) { target >= position.value }
    // Adelanta el extremo que va hacia el destino; el otro lo sigue, sin reiniciar desde una
    // pestaña anterior al tocar varias veces. Compose conserva el valor y velocidad del resorte
    // al retargetear animateFloatAsState y respeta la escala de animación del sistema.
    val startEdge = animateFloatAsState(
        target,
        spring(dampingRatio = 0.87f, stiffness = if (forward) 145f else 380f),
        label = "extremo inicial líquido",
    )
    val endEdge = animateFloatAsState(
        target,
        spring(dampingRatio = 0.87f, stiffness = if (forward) 380f else 145f),
        label = "extremo final líquido",
    )
    val view = LocalView.current
    val select: (NavTab) -> Unit = { tab ->
        // Un toque leve al cambiar; volver a tocar la elegida hace otra cosa (subir) y no vibra.
        if (tab != selected) Haptics.tab(view)
        onSelect(tab)
    }
    Surface(
        modifier = if (vertical) modifier.width(navRailWidth(LocalDensity.current.fontScale)) else modifier.widthIn(max = 440.dp).fillMaxWidth(),
        shape = RoundedCornerShape(if (vertical) 32.dp else BarHeight / 2),
        color = Color.Transparent,
        border = BorderStroke(1.dp, border),
        shadowElevation = if (overSky) style.shadowElevation / 2 else style.shadowElevation,
    ) {
        Box {
            // Se desenfoca una copia del contenido de abajo, no los íconos ni las etiquetas.
            // Solo el rectángulo de la barra se compone en una capa con el efecto.
            if (hasBlur && backdrop != null) {
                NavBackdropGlass(backdrop, style.blurRadius, Modifier.matchParentSize())
            }
            Box(
                Modifier.matchParentSize().background(container).background(
                    Brush.verticalGradient(listOf(highlight, Color.Transparent, Color.Black.copy(alpha = 0.035f))),
                ),
            )
            if (vertical) {
                RailTabs(selected, startEdge, endEdge, mapEnabled, selectedContent, otherContent, indicator, highlight, select, icon)
            } else {
                PillTabs(selected, startEdge, endEdge, mapEnabled, selectedContent, otherContent, indicator, highlight, select, icon)
            }
        }
    }
}

/**
 * El ancho extra de la seleccionada se reparte con resortes independientes. No se expanden
 * las pestañas intermedias cuando se elige otra lejana. Las áreas táctiles conservan 48 dp
 * siempre que haya espacio; los extremos del indicador se miden por separado.
 */
@Composable
private fun PillTabs(
    selected: NavTab,
    startEdge: State<Float>,
    endEdge: State<Float>,
    mapEnabled: Boolean,
    selectedContent: Color,
    otherContent: Color,
    indicator: Color,
    highlight: Color,
    onSelect: (NavTab) -> Unit,
    icon: @Composable (NavTab, Color, Boolean) -> Unit,
) {
    val tabs = NavTab.entries
    val count = tabs.size
    val reveals = tabs.map { tab ->
        animateFloatAsState(
            if (tab == selected) 1f else 0f,
            spring(dampingRatio = 0.87f, stiffness = 260f),
            label = "ancho ${tab.name}",
        )
    }
    fun reveal(index: Int): Float = reveals[index].value.coerceIn(0f, 1f)
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(BarHeight)
            .padding(horizontal = PillPadding),
    ) {
        // Lo que entra del nombre en la elegida: su ancho menos ícono, márgenes y separación. Con
        // letra grande se corta con "…" en vez de pasarse de la pestaña.
        val baseWidth = (maxWidth / (count + SELECTED_EXTRA)).coerceAtLeast(48.dp).coerceAtMost(maxWidth / count)
        val labelMax = (maxWidth - baseWidth * (count - 1) - 24.dp - IndicatorInset * 2 - IndicatorPadding * 2)
            .coerceAtLeast(LabelGap)
        Layout(
            content = {
                // La marca va primero: queda detrás de los íconos.
                LiquidIndicator(CircleShape, indicator, highlight)
                tabs.forEachIndexed { index, tab ->
                    PillTab(
                        tab,
                        isSelected = tab == selected,
                        enabled = tab != NavTab.MAPA || mapEnabled,
                        reveal = { reveal(index) },
                        labelMax = labelMax,
                        selectedContent = selectedContent,
                        otherContent = otherContent,
                        onSelect = onSelect,
                        icon = icon,
                    )
                }
            },
            modifier = Modifier.fillMaxSize().selectableGroup(),
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val height = constraints.maxHeight
            val unit = navBaseWidth(width.toFloat(), count, 48.dp.toPx(), SELECTED_EXTRA)
            val extra = (width - unit * count).coerceAtLeast(0f)
            val totalReveal = (0 until count).sumOf { reveal(it).toDouble() }.toFloat()
            val widths = FloatArray(count) {
                unit + extra * if (totalReveal > 0.001f) reveal(it) / totalReveal else if (tabs[it] == selected) 1f else 0f
            }
            val lefts = FloatArray(count)
            var x = 0f
            for (index in 0 until count) {
                lefts[index] = x
                x += widths[index]
            }
            val tabPlaceables = measurables.drop(1).mapIndexed { index, measurable ->
                // Bordes redondeados por separado: las pestañas quedan pegadas, sin huecos de un píxel.
                val tabWidth = (lefts[index] + widths[index]).roundToInt() - lefts[index].roundToInt()
                measurable.measure(Constraints.fixed(tabWidth.coerceAtLeast(0), height))
            }
            val mark = liquidRange(
                width.toFloat(), unit, unit + extra, startEdge.value, endEdge.value, IndicatorInset.toPx(),
            )
            val markPlaceable = measurables[0].measure(
                Constraints.fixed(
                    (mark.end.roundToInt() - mark.start.roundToInt()).coerceAtLeast(0),
                    IndicatorHeight.roundToPx().coerceAtMost(height),
                ),
            )
            layout(width, height) {
                markPlaceable.placeRelative(mark.start.roundToInt(), (height - markPlaceable.height) / 2)
                tabPlaceables.forEachIndexed { index, placeable -> placeable.placeRelative(lefts[index].roundToInt(), 0) }
            }
        }
    }
}

/** Una pestaña de la píldora: el ícono y, si está elegida, su nombre al lado. Toda la pestaña se toca. */
@Composable
private fun PillTab(
    tab: NavTab,
    isSelected: Boolean,
    enabled: Boolean,
    reveal: () -> Float,
    labelMax: Dp,
    selectedContent: Color,
    otherContent: Color,
    onSelect: (NavTab) -> Unit,
    icon: @Composable (NavTab, Color, Boolean) -> Unit,
) {
    val alpha by animateFloatAsState(if (enabled) 1f else 0.4f, label = "pestaña")
    val tint by animateColorAsState(if (isSelected) selectedContent else otherContent, label = "pestaña color")
    val iconScale = animateFloatAsState(if (isSelected) 1.10f else 1f, Motion.snappy(), label = "escala ícono")
    Box(
        Modifier
            .clip(CircleShape)
            .selectable(selected = isSelected, enabled = enabled, role = Role.Tab, onClick = { onSelect(tab) })
            // Sin el nombre a la vista, TalkBack igual dice cuál es.
            .semantics { contentDescription = tab.label }
            .graphicsLayer { this.alpha = alpha },
        contentAlignment = Alignment.Center,
    ) {
        Row(Modifier.clearAndSetSemantics { }, verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(24.dp).graphicsLayer {
                    scaleX = iconScale.value
                    scaleY = iconScale.value
                },
                contentAlignment = Alignment.Center,
            ) { icon(tab, tint, isSelected) }
            Text(
                tab.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .graphicsLayer { this.alpha = reveal() }
                    .clipToBounds()
                    // El nombre se mide entero y se muestra la parte que toca: crece de a poco
                    // desde el ícono. Se lee al medir: la animación no recompone.
                    .layout { measurable, _ ->
                        val placeable = measurable.measure(Constraints(maxWidth = labelMax.roundToPx()))
                        val shown = (placeable.width * reveal()).roundToInt()
                        layout(shown, placeable.height) { placeable.placeRelative(0, 0) }
                    }
                    .padding(start = LabelGap),
            )
        }
    }
}

/** Las pestañas del riel, una debajo de otra; la marca baja o sube detrás de ícono y nombre. */
@Composable
private fun RailTabs(
    selected: NavTab,
    startEdge: State<Float>,
    endEdge: State<Float>,
    mapEnabled: Boolean,
    selectedContent: Color,
    otherContent: Color,
    indicator: Color,
    highlight: Color,
    onSelect: (NavTab) -> Unit,
    icon: @Composable (NavTab, Color, Boolean) -> Unit,
) {
    val tabs = NavTab.entries
    Layout(
        content = {
            LiquidIndicator(RoundedCornerShape(22.dp), indicator, highlight)
            tabs.forEach { tab ->
                RailTab(
                    tab,
                    isSelected = tab == selected,
                    enabled = tab != NavTab.MAPA || mapEnabled,
                    selectedContent = selectedContent,
                    otherContent = otherContent,
                    onSelect = onSelect,
                    icon = icon,
                )
            }
        },
        modifier = Modifier.fillMaxWidth().selectableGroup(),
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val pad = RailPadding.roundToPx()
        val gap = RailItemGap.roundToPx()
        // Dos renglones para letra grande, sin que el riel se salga de una pantalla apaisada.
        val preferred = (RailItemHeight + ((fontScale - 1f).coerceIn(0f, 0.9f) * 34).dp).roundToPx()
        val capacity = if (constraints.hasBoundedHeight)
            ((constraints.maxHeight - pad * 2 - gap * (tabs.size - 1)) / tabs.size).coerceAtLeast(1)
            else preferred
        val item = minOf(preferred, capacity)
        val height = pad * 2 + item * tabs.size + gap * (tabs.size - 1)
        val itemPlaceables = measurables.drop(1).map { it.measure(Constraints.fixed(width, item)) }
        val inset = 6.dp.roundToPx()
        val mark = liquidRange(
            (height - pad * 2).toFloat(), (item + gap).toFloat(), item.toFloat(),
            startEdge.value, endEdge.value, 0f,
        )
        val markPlaceable = measurables[0].measure(
            Constraints.fixed((width - inset * 2).coerceAtLeast(0), (mark.end.roundToInt() - mark.start.roundToInt()).coerceAtLeast(0)),
        )
        layout(width, height) {
            markPlaceable.placeRelative(inset, pad + mark.start.roundToInt())
            itemPlaceables.forEachIndexed { index, placeable -> placeable.placeRelative(0, pad + index * (item + gap)) }
        }
    }
}

/** Una pestaña del riel: el ícono y su nombre debajo. */
@Composable
private fun RailTab(
    tab: NavTab,
    isSelected: Boolean,
    enabled: Boolean,
    selectedContent: Color,
    otherContent: Color,
    onSelect: (NavTab) -> Unit,
    icon: @Composable (NavTab, Color, Boolean) -> Unit,
) {
    val alpha by animateFloatAsState(if (enabled) 1f else 0.4f, label = "pestaña")
    val tint by animateColorAsState(if (isSelected) selectedContent else otherContent, label = "pestaña color")
    val iconScale = animateFloatAsState(if (isSelected) 1.10f else 1f, Motion.snappy(), label = "escala ícono")
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .selectable(selected = isSelected, enabled = enabled, role = Role.Tab, onClick = { onSelect(tab) })
            .semantics { contentDescription = tab.label }
            .graphicsLayer { this.alpha = alpha },
        contentAlignment = Alignment.Center,
    ) {
        Column(Modifier.clearAndSetSemantics { }, horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(24.dp).graphicsLayer {
                    scaleX = iconScale.value
                    scaleY = iconScale.value
                },
                contentAlignment = Alignment.Center,
            ) { icon(tab, tint, isSelected) }
            Text(
                tab.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = tint,
                maxLines = 2,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp),
            )
        }
    }
}

/** La superficie seleccionada tiene un reflejo tenue, sin tapar ni desenfocar la iconografía. */
@Composable
private fun LiquidIndicator(shape: Shape, color: Color, highlight: Color) {
    Box(
        Modifier.clip(shape).background(color).background(
            Brush.verticalGradient(listOf(highlight, Color.Transparent)),
        ).border(0.7.dp, highlight, shape),
    )
}

val NavTab.label: String
    get() = when (this) {
        NavTab.CLIMA -> tr("Clima", "Weather")
        NavTab.MAPA -> tr("Mapa", "Map")
        NavTab.CIUDADES -> tr("Ciudades", "Cities")
        NavTab.AJUSTES -> tr("Ajustes", "Settings")
    }

// Íconos propios de las pestañas (solo hay material-icons-core). Contorno con trazo de 2, como
// los de Material, y lleno para la elegida.
private fun tabVector(name: String, build: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .apply(build)
        .build()

// Pares par-impar: lo que queda adentro de otra figura (ventanas) es un hueco, sin depender del sentido del trazo.
private fun ImageVector.Builder.fillPath(path: String) {
    addPath(pathData = addPathNodes(path), pathFillType = PathFillType.EvenOdd, fill = SolidColor(Color.Black))
}

private fun ImageVector.Builder.strokePath(path: String) {
    addPath(
        pathData = addPathNodes(path),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}

/** Mapa plegado en tres paños, de contorno. */
internal val MapTabIcon: ImageVector by lazy {
    tabVector("Clima.MapOutlined") {
        strokePath("M3 6L9 4L15 6L21 4V18L15 20L9 18L3 20Z")
        strokePath("M9 4V18")
        strokePath("M15 6V20")
    }
}

/** Mapa plegado lleno: los tres paños separados por los pliegues. */
internal val MapTabIconFilled: ImageVector by lazy {
    tabVector("Clima.MapFilled") {
        fillPath("M3 6L8.4 4.2V18.2L3 20Z")
        fillPath("M9.6 4.2L14.4 5.8V19.8L9.6 18.2Z")
        fillPath("M15.6 5.8L21 4V18L15.6 19.8Z")
    }
}

/** Ciudad: un edificio alto y uno bajo sobre el suelo, de contorno. */
internal val CitiesTabIcon: ImageVector by lazy {
    tabVector("Clima.CityOutlined") {
        strokePath("M5 20V6L11 4V20")
        strokePath("M11 10H19V20")
        strokePath("M3 20H21")
        fillPath("M7 8H9V10H7Z M7 12H9V14H7Z M7 16H9V18H7Z M14 13H16V15H14Z M14 16H16V18H14Z")
    }
}

/** Ciudad llena: los edificios macizos con las ventanas caladas. */
internal val CitiesTabIconFilled: ImageVector by lazy {
    tabVector("Clima.CityFilled") {
        fillPath(
            "M4 21V5.5L12 3V21Z" +
                "M6.5 8H9.5V10H6.5Z M6.5 12H9.5V14H6.5Z M6.5 16H9.5V18H6.5Z",
        )
        fillPath("M13 9H20V21H13Z M15 12H18V14H15Z M15 16H18V18H15Z")
    }
}
