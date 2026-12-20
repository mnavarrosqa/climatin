package com.mnavarrosqa.clima.ui

import android.animation.ValueAnimator
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.sqrt
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import com.mnavarrosqa.clima.data.Coordinates
import com.mnavarrosqa.clima.data.LocationProvider
import com.mnavarrosqa.clima.data.Place
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.sinh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mnavarrosqa.clima.data.CURRENT_PLACE_ID
import com.mnavarrosqa.clima.data.Geo
import com.mnavarrosqa.clima.data.Lang
import com.mnavarrosqa.clima.data.RadarImage
import com.mnavarrosqa.clima.data.RadarList
import com.mnavarrosqa.clima.data.RainFrame
import com.mnavarrosqa.clima.data.RainMap
import com.mnavarrosqa.clima.data.WeatherCodes
import com.mnavarrosqa.clima.data.WeatherRepository
import com.mnavarrosqa.clima.data.degrees
import com.mnavarrosqa.clima.data.mmText
import com.mnavarrosqa.clima.data.shortHour
import com.mnavarrosqa.clima.data.tr
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt

private data class Tile(val x: Int, val y: Int)

/** Punto del mapa que se mantuvo apretado: dónde queda y dónde se dibuja. */
private class MapPoint(val latitude: Double, val longitude: Double, val screen: Offset)

/** Lluvia cargada para una zona del mapa (en coordenadas de tesela de su [zoom]). */
private class RainArea(
    val x0: Double,
    val y0: Double,
    val x1: Double,
    val y1: Double,
    val zoom: Int,
    val frames: List<RainFrame>,
    val overlays: List<ImageBitmap>,
)

/**
 * Un lugar marcado en el mapa: tus ciudades y donde estás. Donde estás lleva además la
 * temperatura y el estado actuales ([temperature] null si no se sabe), para el globo de arriba.
 */
private class MapPin(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val here: Boolean,
    val temperature: Double? = null,
    val code: Int = 0,
    val isDay: Boolean = true,
)

/** Lo que hay en pantalla: lo que midió el radar o lo que calcula el modelo, y de qué hora. */
private data class Shown(val radar: Boolean, val epochSeconds: Long)

/**
 * Lo último que se cargó del modelo. Vive con el proceso: al volver a la pestaña del mapa no se
 * le pide de nuevo a Open-Meteo, que limita las consultas por minuto.
 */
private var keptArea: Pair<Long, RainArea>? = null
private const val KEPT_AREA_MS = 10 * 60_000L

/**
 * Teselas del radar que se tienen a la vez (las de la pantalla por cada imagen de las dos horas).
 * Si no entran, el radar se pide con menos zoom y se estira: son menos descargas y menos memoria.
 */
private const val RADAR_TILE_BUDGET = 160

/** Margen alrededor de la primera y la última imagen del radar en que todavía se muestra. */
private const val RADAR_SLACK_SECONDS = 5 * 60L

/**
 * Mapa de lluvia animado (3 horas atrás y 12 adelante). Hasta ahora se ve lo que midió el radar
 * (RainViewer, cada 10 minutos, donde hay cobertura); de ahí en adelante, y donde el radar no
 * muestra nada, lo que calcula el modelo de Open-Meteo. Se arrastra, se pellizca para acercar,
 * doble toque acerca y tocar un punto dice si llueve ahí a esa hora. Muestra tus ciudades.
 * Mantener apretado un punto ofrece agregarlo a tus ciudades ([onAddPlace]).
 *
 * Es una pestaña de la barra: no tiene flecha de volver y [onBack] no se usa (el botón atrás del
 * sistema lo atiende la raíz). El centro, el zoom y la hora elegida se guardan al cambiar de pestaña.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun RadarScreen(latitude: Double, longitude: Double, onBack: () -> Unit, onAddPlace: ((Place) -> Unit)? = null) {
    val context = LocalContext.current
    // Vista: zoom entero de las teselas, escala del pellizco (0,75 a 1,5) y centro en teselas.
    // Con el lugar como clave: al abrir el mapa de otra ciudad no vuelve a la vista de la anterior.
    var zoom by rememberSaveable(latitude, longitude) { mutableIntStateOf(7) }
    var scale by rememberSaveable(latitude, longitude) { mutableFloatStateOf(1f) }
    var centerX by rememberSaveable(latitude, longitude) { mutableDoubleStateOf(Geo.tileX(longitude, 7)) }
    var centerY by rememberSaveable(latitude, longitude) { mutableDoubleStateOf(Geo.tileY(latitude, 7)) }
    var area by remember {
        mutableStateOf(keptArea?.takeIf { System.currentTimeMillis() - it.first < KEPT_AREA_MS }?.second)
    }
    // La hora que se estaba viendo (epoch), para volver a ella al regresar a la pestaña. En un
    // arreglo y no en un estado: se escribe en cada cuadro y nadie tiene que recomponerse por eso.
    val savedTime = rememberSaveable(latitude, longitude) { longArrayOf(-1L) }
    // Posición en la línea de tiempo, continua (2,4 es "entre las 2 y las 3"): la lluvia se funde de
    // una hora a la otra en vez de saltar.
    val position = remember { Animatable(startPosition(area?.frames.orEmpty(), savedTime[0], null)) }
    val frameIndex by remember { derivedStateOf { position.value.roundToInt() } }
    val scope = rememberCoroutineScope()
    var playing by rememberSaveable { mutableStateOf(ValueAnimator.areAnimatorsEnabled()) }
    var showInfo by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    // Sube para volver a intentar después de un error.
    var attempt by remember { mutableIntStateOf(0) }
    // El último intento atendido: "Reintentar" carga aunque lo que se ve ya esté cubierto.
    var lastAttempt by remember { mutableIntStateOf(0) }
    // Lo que dice el punto tocado: "Lluvia moderada · 2,1 mm".
    var probe by remember { mutableStateOf<Pair<Offset, String>?>(null) }
    // Radar: la lista de imágenes (null si no se pudo bajar: queda solo el modelo), las teselas
    // que se usan ahora y si alguna trae algo. Sin nada en ninguna (zona sin cobertura, o seca
    // las dos horas) se muestra el modelo, como antes.
    var radarList by remember { mutableStateOf<RadarList?>(null) }
    val radarImages = remember { mutableStateMapOf<String, ImageBitmap>() }
    var radarSeen by remember { mutableStateOf(false) }
    var radarLoading by remember { mutableStateOf(false) }
    val cached = remember { WeatherRepository.get(context).allCached() }
    val snapshot = remember(latitude, longitude) {
        cached.firstOrNull { abs(it.latitude - latitude) < 0.01 && abs(it.longitude - longitude) < 0.01 }
    }
    // Las horas del mapa en la zona del lugar que se mira, no en la del teléfono.
    val zone = remember(snapshot) {
        snapshot?.timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
    }
    // El nombre que va arriba, donde antes estaba la flecha.
    val placeName = if (snapshot == null) tr("Mapa de lluvia", "Rain map") else snapshot.place ?: tr("Mi ubicación", "My location")
    // Las ciudades agregadas desde el mapa se marcan enseguida, sin esperar su pronóstico.
    val addedPins = remember { mutableStateListOf<MapPin>() }
    val pins = remember(addedPins.size) {
        cached.map {
            // Donde estás se llama "Mi ubicación" en el mapa: el nombre del barrio ya va arriba.
            val here = it.placeId == CURRENT_PLACE_ID
            MapPin(
                name = if (here) tr("Mi ubicación", "My location") else it.place ?: tr("Mi ubicación", "My location"),
                latitude = it.latitude,
                longitude = it.longitude,
                here = here,
                temperature = if (here) it.current.temperature else null,
                code = it.current.code,
                isDay = it.current.isDay,
            )
        } + addedPins
    }
    // Punto apretado para agregar como ciudad, y su nombre cuando llega del geocodificador.
    var adding by remember { mutableStateOf<MapPoint?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val view = LocalView.current
    adding?.let { point ->
        AddPlaceDialog(
            point = point,
            onDismiss = { adding = null },
            onConfirm = { name ->
                adding = null
                val add = onAddPlace ?: return@AddPlaceDialog
                // Redondeado a ~1 km: tocar dos veces casi el mismo punto no la duplica.
                val id = String.format(java.util.Locale.US, "map:%.2f,%.2f", point.latitude, point.longitude)
                add(Place(id = id, name = name, detail = null, latitude = point.latitude, longitude = point.longitude))
                addedPins += MapPin(name, point.latitude, point.longitude, here = false)
                scope.launch { snackbar.showSnackbar(tr("Agregaste $name", "Added $name"), duration = SnackbarDuration.Short) }
            },
        )
    }
    val images = remember { mutableStateMapOf<String, ImageBitmap>() }
    val tileScope = rememberCoroutineScope()
    val tilesInFlight = remember { mutableSetOf<String>() }
    val frames = area?.frames.orEmpty()

    // La lista del radar cambia cada 10 minutos: se vuelve a pedir mientras el mapa está abierto.
    // Si falla queda la anterior, o ninguna.
    LaunchedEffect(attempt) {
        while (true) {
            RainMap.radarList()?.let { radarList = it }
            delay(5 * 60_000L + 5_000L)
        }
    }
    // Se anota la hora que se ve para volver a ella al regresar a la pestaña.
    LaunchedEffect(frames) {
        if (frames.isEmpty()) return@LaunchedEffect
        snapshotFlow { position.value }.collect { savedTime[0] = timeAt(frames, it) }
    }

    // Reproducir: avanza parejo, una hora cada 0,9 s; al final espera un poco y vuelve al principio.
    LaunchedEffect(playing, frames) {
        if (!playing || frames.size < 2) return@LaunchedEffect
        val last = frames.lastIndex.toFloat()
        while (true) {
            if (position.value >= last - 0.001f) {
                delay(1200)
                position.snapTo(0f)
            }
            val target = (floor(position.value) + 1f).coerceAtMost(last)
            if (ValueAnimator.areAnimatorsEnabled()) {
                position.animateTo(target, tween(((target - position.value) * 900).roundToInt().coerceAtLeast(16), easing = LinearEasing))
            } else {
                // Con animaciones del sistema desactivadas, la reproducción explícita
                // avanza por pasos y nunca ejecuta un bucle de cuadros instantáneos.
                delay(900)
                position.snapTo(target)
            }
        }
    }
    val scrub: (Float) -> Unit = { value ->
        playing = false
        probe = null
        scope.launch { position.snapTo(value.coerceIn(0f, frames.lastIndex.coerceAtLeast(0).toFloat())) }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        // Cada tesela de 256 px se dibuja al doble para que se lea en pantallas densas.
        val tilePx = 512f * scale
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        // El marcador de una consulta es una coordenada de pantalla; se elimina al
        // cambiar la superficie para no señalar otro lugar por error.
        LaunchedEffect(widthPx, heightPx) { probe = null }
        val worldSize = (1 shl zoom).toDouble()
        val halfW = widthPx / 2 / tilePx
        val halfH = heightPx / 2 / tilePx
        val tiles = remember(zoom, floor(centerX - halfW), floor(centerY - halfH), ceil(centerX + halfW), ceil(centerY + halfH)) {
            val max = (1 shl zoom) - 1
            buildList {
                for (x in floor(centerX - halfW).toInt()..ceil(centerX + halfW).toInt()) {
                    for (y in floor(centerY - halfH).toInt()..ceil(centerY + halfH).toInt()) {
                        if (y in 0..max) add(Tile(x, y))
                    }
                }
            }
        }

        // El mapa va siempre oscuro, en tema claro también: la lluvia resalta mucho más sobre gris
        // oscuro y la escala de colores (hasta casi blanco) está pensada para ese fondo. Por cada
        // tesela, el fondo y la capa de nombres, que se dibuja encima de la lluvia. Las direcciones
        // se arman una vez por conjunto de teselas y no en cada cuadro del dibujo.
        val tileUrls = remember(tiles, zoom) {
            val world = 1 shl zoom
            tiles.map { RainMap.baseTileUrl(true, zoom, Math.floorMod(it.x, world), it.y) to RainMap.labelsTileUrl(zoom, Math.floorMod(it.x, world), it.y) }
        }
        // Las teselas se bajan en un alcance que no se cancela al moverse: si el arrastre cruza
        // un borde, la que ya venía bajando se guarda igual en vez de pedirse de nuevo.
        LaunchedEffect(tileUrls) {
            val urls = tileUrls.flatMap { listOf(it.first, it.second) }
            // Al moverse quedan teselas viejas: se descartan para no acumular memoria.
            if (images.size > 160) images.keys.retainAll(urls.toSet())
            urls.filter { it !in images && it !in tilesInFlight }.forEach { url ->
                tilesInFlight += url
                tileScope.launch {
                    RainMap.tile(url)?.let { images[url] = it }
                    tilesInFlight -= url
                }
            }
        }

        // La lluvia se pide para lo visible con un margen; se vuelve a pedir recién cuando lo que
        // se ve sale de lo cargado o cambia el zoom (con una pausa, para no pedir en cada arrastre).
        val loaded = area
        val factor = loaded?.let { 2.0.pow(zoom - it.zoom) } ?: 1.0
        // Cubierto si lo que se ve entra en lo cargado, aunque sea con otro zoom; al acercarse
        // más de un paso la grilla queda gruesa y se pide de nuevo.
        // Arriba y abajo, si lo cargado llega al borde del mundo, más allá no hay nada que pedir.
        val covered = loaded != null && factor <= 2.0 &&
            (centerX - halfW) / factor >= loaded.x0 && (centerX + halfW) / factor <= loaded.x1 &&
            (loaded.y0 <= 0.0 || (centerY - halfH) / factor >= loaded.y0) &&
            (loaded.y1 >= (1 shl loaded.zoom).toDouble() || (centerY + halfH) / factor <= loaded.y1)
        val wantKey = if (covered) null else Triple(zoom, (centerX * 2).roundToInt(), (centerY * 2).roundToInt())
        LaunchedEffect(wantKey, attempt) {
            if (wantKey == null && loaded != null && attempt == lastAttempt) {
                // Lo que se ve ya está cargado: un error de antes ya no corresponde.
                error = null
                return@LaunchedEffect
            }
            lastAttempt = attempt
            // Siempre con una pausa: cada carga son muchos puntos para Open-Meteo, que limita las
            // consultas por minuto, y mientras se arrastra no tiene sentido pedir.
            delay(if (loaded == null && attempt == 0) 150 else 400)
            error = null
            loading = true
            try {
                val x0 = centerX - halfW * 1.6
                val x1 = centerX + halfW * 1.6
                val y0 = (centerY - halfH * 1.4).coerceAtLeast(0.0)
                val y1 = (centerY + halfH * 1.4).coerceAtMost(worldSize)
                val requestZoom = zoom
                runCatching { RainMap.load(x0, y0, x1, y1, requestZoom) }
                    .onSuccess { result ->
                        val previous = area?.frames?.takeIf { it.isNotEmpty() }
                            ?.let { timeAt(it, position.value) } ?: savedTime[0]
                        val fresh = RainArea(x0, y0, x1, y1, requestZoom, result, result.map(RainMap::overlay))
                        // Conserva el instante, no un índice que puede representar otra hora
                        // cuando cambie la ventana del pronóstico o el tamaño del dispositivo.
                        position.snapTo(startPosition(result, previous, radarList?.frames?.lastOrNull()?.epochSeconds))
                        area = fresh
                        keptArea = System.currentTimeMillis() to fresh
                    }
                    .onFailure { failure ->
                        // Si se canceló porque se movió el mapa, no es un error: lo carga el efecto nuevo.
                        if (failure is kotlinx.coroutines.CancellationException) throw failure
                        error = if (failure is RainMap.TooManyRequests) {
                            tr("Open-Meteo pide una pausa: probá de nuevo en un minuto.", "Open-Meteo asks for a break: try again in a minute.")
                        } else {
                            tr("No pude cargar el mapa de lluvia. Revisá la conexión.", "Couldn't load the rain map. Check your connection.")
                        }
                    }
            } finally {
                // También si se canceló: si no, "Actualizando…" podía quedar para siempre.
                loading = false
            }
        }

        // Radar: se pide con el zoom del mapa (hasta el máximo gratuito) o con menos si las teselas
        // de todas las imágenes no entran en el tope. Depende del zoom y del tamaño de la pantalla,
        // no de dónde está el centro: arrastrar no lo cambia.
        val radar = radarList
        val radarCount = radar?.frames?.size ?: 0
        val radarZoom = radarZoomFor(zoom, widthPx, heightPx, radarCount)
        // Cuántas teselas del mapa ocupa de lado una del radar.
        val radarFactor = 2.0.pow(zoom - radarZoom)
        val radarX0 = floor((centerX - halfW) / radarFactor).toInt()
        val radarX1 = floor((centerX + halfW) / radarFactor).toInt()
        val radarY0 = floor((centerY - halfH) / radarFactor).toInt().coerceAtLeast(0)
        val radarY1 = floor((centerY + halfH) / radarFactor).toInt().coerceAtMost((1 shl radarZoom) - 1)
        val radarTiles = remember(radarX0, radarX1, radarY0, radarY1) {
            buildList {
                for (x in radarX0..radarX1) {
                    for (y in radarY0..radarY1) add(Tile(x, y))
                }
            }
        }
        // Dirección de cada tesela, por imagen: se arma una vez y no en cada cuadro del dibujo.
        val radarUrls = remember(radar, radarTiles, radarZoom) {
            if (radar == null) {
                emptyList()
            } else {
                val world = 1 shl radarZoom
                radar.frames.map { image ->
                    radarTiles.map { RainMap.radarTileUrl(radar.host, image.path, radarZoom, Math.floorMod(it.x, world), it.y) }
                }
            }
        }
        LaunchedEffect(radarUrls) {
            if (radarUrls.isEmpty()) return@LaunchedEffect
            val wanted = HashSet<String>()
            radarUrls.forEach { wanted.addAll(it) }
            // Lo que ya no se ve se suelta; lo que quedó en memoria de antes se toma sin bajar.
            radarImages.keys.retainAll(wanted)
            wanted.forEach { url ->
                if (url !in radarImages) RainMap.radarCached(url)?.let { radarImages[url] = it }
            }
            radarSeen = radarImages.values.any { !RainMap.isBlank(it) }
            // De la imagen más nueva a la más vieja: lo de ahora es lo primero que se quiere ver.
            val missing = radarUrls.asReversed().flatten().distinct().filter { it !in radarImages }
            if (missing.isEmpty()) return@LaunchedEffect
            // Con una pausa, para no pedir mientras se arrastra.
            delay(300)
            radarLoading = true
            try {
                val gate = Semaphore(4)
                coroutineScope {
                    missing.forEach { url ->
                        launch {
                            gate.withPermit {
                                RainMap.radarTile(url)?.let { tile ->
                                    radarImages[url] = tile
                                    if (!RainMap.isBlank(tile)) radarSeen = true
                                }
                            }
                        }
                    }
                }
            } finally {
                radarLoading = false
            }
        }
        // Las imágenes del radar que se usan: ninguna si no trajo nada para lo que se ve.
        val radarFrames: List<RadarImage> = if (radar != null && radarSeen) radar.frames else emptyList()
        // Qué hay en pantalla. Cambia unas pocas veces por vuelta, no en cada cuadro.
        val shown by remember(frames, radarFrames) {
            derivedStateOf {
                val index = radarPosition(radarFrames, timeAt(frames, position.value))?.roundToInt()
                if (index != null) {
                    Shown(true, radarFrames[index.coerceIn(0, radarFrames.lastIndex)].epochSeconds)
                } else {
                    Shown(false, frames.getOrNull(position.value.roundToInt())?.epochSeconds ?: -1L)
                }
            }
        }
        // "Ahora" en la línea de tiempo: la última imagen del radar si hay, o la hora en curso.
        val nowPosition = startPosition(frames, -1L, radarFrames.lastOrNull()?.epochSeconds)
        val atNow by remember(nowPosition) { derivedStateOf { abs(position.value - nowPosition) < 0.5f } }

        val markerColor = MaterialTheme.colorScheme.primary
        val measurer = rememberTextMeasurer()
        // Blanco sobre una pastilla oscura: se lee igual sobre el mapa y sobre la lluvia clara.
        val pinStyle = TextStyle(
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
        // Fondo de cada nombre: sin él no se leía sobre la lluvia fuerte (amarilla y blanca).
        val pinHalo = Color(0xD91B1D21)
        // Los nombres se miden una vez: el mapa se redibuja en cada cuadro mientras se reproduce.
        val pinLabels = remember(pins, pinStyle) { pins.map { measurer.measure(it.name, pinStyle) } }
        // Globo de "Mi ubicación": temperatura actual y el ícono del estado, medidos una vez.
        val herePin = pins.firstOrNull { it.here && it.temperature != null }
        val hereIcon = herePin?.let { painterResource(WeatherCodes.icon(it.code, it.isDay)) }
        val bubbleStyle = TextStyle(color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        val hereTemp = remember(herePin, bubbleStyle) { herePin?.temperature?.let { measurer.measure(it.degrees(), bubbleStyle) } }
        // La punta del globo: un solo Path que se rehace en cada cuadro sin crear otro.
        val bubbleTip = remember { Path() }
        val probeLayout = remember(probe?.second, pinStyle, widthPx) {
            probe?.second?.let { label ->
                measurer.measure(label, pinStyle, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    constraints = Constraints(maxWidth = (widthPx - with(density) { 40.dp.toPx() }).roundToInt().coerceAtLeast(1)))
            }
        }

        /** Lluvia en un punto de la pantalla ([w] x [h]), en la hora que se ve. Lee el estado actual. */
        fun rainAt(point: Offset, w: Float, h: Float): Float? {
            val a = area ?: return null
            val f = 2.0.pow(zoom - a.zoom)
            val tile = 512f * scale
            val tx = (centerX + (point.x - w / 2) / tile) / f
            val ty = (centerY + (point.y - h / 2) / tile) / f
            val cell = radarCellIndex(tx, ty, a.x0, a.y0, a.x1, a.y1, RainMap.COLUMNS, RainMap.ROWS) ?: return null
            return a.frames.getOrNull(frameIndex)?.values?.getOrNull(cell)
        }

        /** Lo que marca el radar en un punto de la pantalla, en la imagen que se ve; null si no se sabe. */
        fun radarAt(point: Offset, w: Float, h: Float): String? {
            val index = radarFrames.indexOfFirst { it.epochSeconds == shown.epochSeconds }.takeIf { it >= 0 } ?: return null
            val tile = 512f * scale
            val tx = (centerX + (point.x - w / 2) / tile) / radarFactor
            val ty = (centerY + (point.y - h / 2) / tile) / radarFactor
            val slot = radarTiles.indexOf(Tile(floor(tx).toInt(), floor(ty).toInt()))
            val image = radarUrls.getOrNull(index)?.getOrNull(slot)?.let { radarImages[it] } ?: return null
            // El radar da colores, no milímetros: se dice si marca lluvia o no.
            return if (RainMap.radarWet(image, tx - floor(tx), ty - floor(ty))) {
                tr("Lluvia según el radar", "Rain on the radar")
            } else {
                tr("Sin lluvia según el radar", "No rain on the radar")
            }
        }

        val pinReach = with(density) { 22.dp.toPx() }
        // Tocar: dice qué llueve en el punto; si es una de tus ciudades, además centra el mapa en ella.
        val onMapTap: (Offset, Float, Float) -> Unit = { point, w, h ->
            val tile = 512f * scale
            val pin = pins.firstOrNull {
                val x = w / 2 + ((Geo.tileX(it.longitude, zoom) - centerX) * tile).toFloat()
                val y = h / 2 + ((Geo.tileY(it.latitude, zoom) - centerY) * tile).toFloat()
                abs(x - point.x) < pinReach && abs(y - point.y) < pinReach
            }
            // Se lee antes de mover el mapa.
            val text = if (shown.radar) radarAt(point, w, h) else rainAt(point, w, h)?.let { rainText(it) }
            if (text != null) playing = false
            if (pin != null) {
                centerX = Geo.tileX(pin.longitude, zoom)
                centerY = Geo.tileY(pin.latitude, zoom)
                probe = text?.let { Offset(w / 2, h / 2) to it }
            } else {
                probe = text?.let { point to it }
            }
        }
        // Los gestos se instalan una sola vez: así llaman siempre a la versión de esta composición.
        val tapHandler = rememberUpdatedState(onMapTap)

        Canvas(
            Modifier
                .fillMaxSize()
                .semantics { contentDescription = tr("Mapa de lluvia", "Rain map") }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, gestureZoom, _ ->
                        probe = null
                        // Acercar o alejar alrededor de los dedos, y arrastrar.
                        val before = 512f * scale
                        var newScale = scale * gestureZoom
                        val pointX = centerX + (centroid.x - size.width / 2) / before
                        val pointY = centerY + (centroid.y - size.height / 2) / before
                        var cx = pointX - (centroid.x - size.width / 2) / (512f * newScale)
                        var cy = pointY - (centroid.y - size.height / 2) / (512f * newScale)
                        cx -= pan.x / (512f * newScale)
                        cy -= pan.y / (512f * newScale)
                        var z = zoom
                        // Al pasar de cierto tamaño, se cambia de nivel de teselas.
                        if (newScale > 1.5f && z < RainMap.MAX_ZOOM) {
                            z++; newScale /= 2f; cx *= 2; cy *= 2
                        } else if (newScale < 0.75f && z > RainMap.MIN_ZOOM) {
                            z--; newScale *= 2f; cx /= 2; cy /= 2
                        }
                        newScale = newScale.coerceIn(0.75f, if (z == RainMap.MAX_ZOOM) 2f else 1.5f)
                        zoom = z
                        scale = newScale
                        centerX = cx
                        centerY = cy.coerceIn(0.0, (1 shl z).toDouble())
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (zoom < RainMap.MAX_ZOOM) {
                                zoom++; centerX *= 2; centerY *= 2
                            }
                        },
                        onTap = { point -> tapHandler.value(point, size.width.toFloat(), size.height.toFloat()) },
                        onLongPress = { point ->
                            // Del punto de la pantalla a latitud y longitud (Mercator, al revés).
                            val tile = 512f * scale
                            val world = (1 shl zoom).toDouble()
                            val tx = centerX + (point.x - size.width / 2f) / tile
                            val ty = centerY + (point.y - size.height / 2f) / tile
                            val lon = ((tx / world * 360.0 - 180.0) % 360.0 + 540.0) % 360.0 - 180.0
                            val lat = Math.toDegrees(atan(sinh(PI * (1.0 - 2.0 * ty / world))))
                            if (onAddPlace != null && lat in -85.0..85.0) {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                probe = null
                                val existing = WeatherRepository.get(context).places().firstOrNull {
                                    abs(it.latitude - lat) < 0.02 && abs(it.longitude - lon) < 0.02
                                }
                                if (existing != null) {
                                    scope.launch {
                                        snackbar.showSnackbar(
                                            tr("${existing.shownName} ya está en tus ciudades", "${existing.shownName} is already in your cities"),
                                            duration = SnackbarDuration.Short,
                                        )
                                    }
                                } else {
                                    adding = MapPoint(lat, lon, point)
                                }
                            }
                        },
                    )
                },
        ) {
            drawRect(MapBackground)
            val tileSize = IntSize(tilePx.roundToInt(), tilePx.roundToInt())
            fun screen(tx: Double, ty: Double) = Offset(
                (this.size.width / 2 + (tx - centerX) * tilePx).toFloat(),
                (this.size.height / 2 + (ty - centerY) * tilePx).toFloat(),
            )
            tiles.forEachIndexed { index, tile ->
                images[tileUrls.getOrNull(index)?.first ?: return@forEachIndexed]?.let {
                    val p = screen(tile.x.toDouble(), tile.y.toDouble())
                    drawImage(it, dstOffset = IntOffset(p.x.roundToInt(), p.y.roundToInt()), dstSize = tileSize)
                }
            }
            // Hasta la última imagen del radar se dibuja el radar; después, o si no trajo nada, el modelo.
            val radarPos = radarPosition(radarFrames, timeAt(frames, position.value))
            if (radarPos != null) {
                fun radarLayer(index: Int, alpha: Float) {
                    val urls = radarUrls.getOrNull(index) ?: return
                    if (alpha <= 0.01f) return
                    radarTiles.forEachIndexed { slot, tile ->
                        val image = urls.getOrNull(slot)?.let { radarImages[it] } ?: return@forEachIndexed
                        if (RainMap.isBlank(image)) return@forEachIndexed
                        // Las esquinas se redondean por separado: así no quedan rayas entre teselas.
                        val corner = screen(tile.x * radarFactor, tile.y * radarFactor)
                        val opposite = screen((tile.x + 1) * radarFactor, (tile.y + 1) * radarFactor)
                        val left = corner.x.roundToInt()
                        val top = corner.y.roundToInt()
                        val w = opposite.x.roundToInt() - left
                        val h = opposite.y.roundToInt() - top
                        if (w > 0 && h > 0) {
                            // Suavizado al estirar: más allá del zoom 7 del radar se veían los píxeles.
                            drawImage(image, dstOffset = IntOffset(left, top), dstSize = IntSize(w, h), alpha = alpha * 0.85f, filterQuality = FilterQuality.High)
                        }
                    }
                }
                // Entre dos imágenes se mezclan las dos, igual que el modelo entre dos horas.
                val i0 = floor(radarPos).toInt()
                val t = radarPos - i0
                radarLayer(i0, sqrt(1f - t))
                if (t > 0.01f) radarLayer(i0 + 1, sqrt(t))
            } else loaded?.let { a ->
                val topLeft = screen(a.x0 * factor, a.y0 * factor)
                val bottomRight = screen(a.x1 * factor, a.y1 * factor)
                val dstOffset = IntOffset(topLeft.x.roundToInt(), topLeft.y.roundToInt())
                val dstSize = IntSize((bottomRight.x - topLeft.x).roundToInt(), (bottomRight.y - topLeft.y).roundToInt())
                fun rainLayer(index: Int, alpha: Float) {
                    val overlay = a.overlays.getOrNull(index) ?: return
                    if (alpha > 0.01f) {
                        drawImage(overlay, dstOffset = dstOffset, dstSize = dstSize, alpha = alpha, filterQuality = FilterQuality.High)
                    }
                }
                // Entre dos horas se mezclan las dos (raíz cuadrada: no se apaga en el medio).
                val pos = position.value.coerceIn(0f, (a.overlays.size - 1).coerceAtLeast(0).toFloat())
                val i0 = floor(pos).toInt()
                val t = pos - i0
                rainLayer(i0, sqrt(1f - t))
                if (t > 0.01f) rainLayer((i0 + 1).coerceAtMost(a.overlays.lastIndex), sqrt(t))
            }

            // Los nombres de ciudades y los límites del mapa, encima de la lluvia para que se lean.
            tiles.forEachIndexed { index, tile ->
                images[tileUrls.getOrNull(index)?.second ?: return@forEachIndexed]?.let {
                    val p = screen(tile.x.toDouble(), tile.y.toDouble())
                    drawImage(it, dstOffset = IntOffset(p.x.roundToInt(), p.y.roundToInt()), dstSize = tileSize)
                }
            }

            // Tus ciudades con su nombre, y donde estás con el color de la app y un globo arriba.
            pins.forEachIndexed { index, pin ->
                val p = screen(Geo.tileX(pin.longitude, zoom), Geo.tileY(pin.latitude, zoom))
                // Más margen arriba: el globo de "Mi ubicación" sobresale del punto.
                if (p.x < -60 || p.y < -40 || p.x > this.size.width + 60 || p.y > this.size.height + 80) return@forEachIndexed
                drawCircle(Color.White, radius = (if (pin.here) 9 else 6).dp.toPx(), center = p)
                drawCircle(if (pin.here) markerColor else Color(0xFF5C6370), radius = (if (pin.here) 6 else 4).dp.toPx(), center = p)
                val label = pinLabels.getOrNull(index) ?: return@forEachIndexed
                // Donde estás: el nombre centrado abajo del punto (arriba va el globo); el resto, al costado.
                val at = if (pin.here) {
                    Offset(p.x - label.size.width / 2f, p.y + 11.dp.toPx())
                } else {
                    Offset(p.x + 10.dp.toPx(), p.y - label.size.height / 2f)
                }
                // Una pastilla oscura detrás del nombre. El borde con trazo engordaba las letras hasta
                // volverlas ilegibles en el teléfono, y además se mezclaba con los nombres del mapa.
                val padX = 6.dp.toPx()
                val padY = 2.dp.toPx()
                drawRoundRect(
                    pinHalo,
                    topLeft = Offset(at.x - padX, at.y - padY),
                    size = Size(label.size.width + padX * 2, label.size.height + padY * 2),
                    cornerRadius = CornerRadius(label.size.height.toFloat()),
                )
                drawText(label, topLeft = at)
                val temp = hereTemp
                if (pin.here && temp != null) {
                    val iconSize = 20.dp.toPx()
                    val padding = 9.dp.toPx()
                    val gap = 4.dp.toPx()
                    val iconWidth = if (hereIcon != null) iconSize + gap else 0f
                    val bubbleW = padding * 2 + iconWidth + temp.size.width
                    val bubbleH = maxOf(iconSize, temp.size.height.toFloat()) + 8.dp.toPx()
                    val tip = 6.dp.toPx()
                    val left = p.x - bubbleW / 2
                    val top = p.y - 12.dp.toPx() - tip - bubbleH
                    drawRoundRect(BubbleGlass, topLeft = Offset(left, top), size = Size(bubbleW, bubbleH), cornerRadius = CornerRadius(bubbleH / 2))
                    drawRoundRect(
                        SkySurface.barBorder,
                        topLeft = Offset(left, top),
                        size = Size(bubbleW, bubbleH),
                        cornerRadius = CornerRadius(bubbleH / 2),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    // La punta tapa el borde de abajo: queda como un solo globo que señala el punto.
                    bubbleTip.reset()
                    bubbleTip.moveTo(p.x - tip, top + bubbleH - 1.dp.toPx())
                    bubbleTip.lineTo(p.x + tip, top + bubbleH - 1.dp.toPx())
                    bubbleTip.lineTo(p.x, top + bubbleH + tip)
                    bubbleTip.close()
                    drawPath(bubbleTip, BubbleGlass)
                    hereIcon?.let { icon ->
                        translate(left + padding, top + (bubbleH - iconSize) / 2) {
                            with(icon) { draw(Size(iconSize, iconSize)) }
                        }
                    }
                    drawText(temp, topLeft = Offset(left + padding + iconWidth, top + (bubbleH - temp.size.height) / 2))
                }
            }
            probe?.let { (point, _) ->
                drawCircle(Color.White, radius = 7.dp.toPx(), center = point)
                drawCircle(Color(0xFF1E88E5), radius = 4.dp.toPx(), center = point)
                probeLayout?.let { label ->
                    val padding = 8.dp.toPx()
                    val bw = label.size.width + padding * 2
                    val bh = label.size.height + padding * 2
                    val left = (point.x - bw / 2).coerceIn(0f, (size.width - bw).coerceAtLeast(0f))
                    val top = (point.y - bh - 14.dp.toPx()).coerceAtLeast(0f)
                    drawRoundRect(BubbleGlass, Offset(left, top), Size(bw, bh), CornerRadius(12.dp.toPx()))
                    drawRoundRect(SkySurface.barBorder, Offset(left, top), Size(bw, bh), CornerRadius(12.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx()))
                    drawText(label, topLeft = Offset(left + padding, top + padding))
                }
            }
            // El punto que se está por agregar, con el color de la app.
            adding?.let { point ->
                drawCircle(Color.White, radius = 9.dp.toPx(), center = point.screen)
                drawCircle(markerColor, radius = 6.dp.toPx(), center = point.screen)
            }
        }

        // La UI no necesita conocer las teselas. El motor conserva el instante, zoom
        // y centro, y le entrega a los controles qué fuente se está dibujando.
        val source = radarSourceFor(shown.epochSeconds, shown.radar, System.currentTimeMillis() / 1000)
        val centerPoint = Offset(widthPx / 2f, heightPx / 2f)
        val centerText = when (source) {
            RadarSource.OBSERVED -> radarAt(centerPoint, widthPx, heightPx)
            RadarSource.ESTIMATE, RadarSource.FORECAST -> rainAt(centerPoint, widthPx, heightPx)?.let(::rainText)
            RadarSource.LOADING -> null
        }
        val centerCell = area?.let { a ->
            val f = 2.0.pow(zoom - a.zoom)
            radarCellIndex(centerX / f, centerY / f, a.x0, a.y0, a.x1, a.y1, RainMap.COLUMNS, RainMap.ROWS)
        }
        val centerRain = remember(area, centerCell) {
            val cell = centerCell
            if (cell == null) emptyList() else area?.frames?.mapNotNull { it.values.getOrNull(cell) }
                ?.takeIf { it.size == frames.size }.orEmpty()
        }
        val known = shown.epochSeconds >= 0
        val radarSpan = if (radarFrames.isEmpty()) null else
            positionAt(frames, radarFrames.first().epochSeconds)..positionAt(frames, radarFrames.last().epochSeconds)
        val display = RadarDisplay(
            source = source,
            time = if (known) timeOf(shown.epochSeconds, zone) else null,
            relative = if (known) relativeLabel(shown.epochSeconds, minutes = shown.radar) else null,
            day = if (known) dayLabel(shown.epochSeconds, zone) else null,
            center = centerText,
            probe = probe?.second,
            error = error,
            loading = loading || radarLoading || (frames.isEmpty() && error == null),
            modelTimelineKnown = centerRain.isNotEmpty() && centerRain.size == frames.size,
        )
        RadarChrome(
            placeName = placeName, display = display, playing = playing, hasTimeline = frames.size > 1,
            atNow = atNow, showInfo = showInfo, canZoomIn = zoom < RainMap.MAX_ZOOM, canZoomOut = zoom > RainMap.MIN_ZOOM,
            onCenter = {
                zoom = 7; scale = 1f; centerX = Geo.tileX(longitude, 7); centerY = Geo.tileY(latitude, 7); probe = null
            },
            onZoomIn = {
                if (zoom < RainMap.MAX_ZOOM) { zoom++; centerX *= 2; centerY *= 2; probe = null }
            },
            onZoomOut = {
                if (zoom > RainMap.MIN_ZOOM) { zoom--; centerX /= 2; centerY /= 2; probe = null }
            },
            onPlay = { playing = !playing; probe = null },
            onNow = { scrub(nowPosition) },
            onRetry = { attempt++ }, onInfo = { showInfo = !showInfo },
            canAddPlace = onAddPlace != null,
        ) {
            if (frames.size > 1) RainTimeline(
                frames = frames, rain = centerRain, position = { position.value },
                current = frameIndex, stateText = listOfNotNull(display.time, display.day, display.relative,
                    source.label).joinToString(", "),
                radarSpan = radarSpan, nowPosition = nowPosition, zone = zone, onScrub = scrub,
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 64.dp))

    }
}

/** El zoom con que se pide el radar: el del mapa, hasta el máximo gratuito, o menos si no entra en el tope. */
private fun radarZoomFor(zoom: Int, widthPx: Float, heightPx: Float, images: Int): Int {
    var z = minOf(zoom, RainMap.RADAR_MAX_ZOOM)
    while (z > 0 && radarTileCount(widthPx, heightPx, zoom - z) * images > RADAR_TILE_BUDGET) z--
    return z
}

/** Cuántas teselas del radar puede hacer falta para cubrir la pantalla si cada una se estira [levels] niveles. */
private fun radarTileCount(widthPx: Float, heightPx: Float, levels: Int): Int {
    val side = 512f * (1 shl levels.coerceIn(0, 12))
    return (ceil(widthPx / side).toInt() + 1) * (ceil(heightPx / side).toInt() + 1)
}

/** La hora (epoch) de una posición continua de la línea de tiempo; -1 si no hay horas. */
private fun timeAt(frames: List<RainFrame>, position: Float): Long {
    if (frames.isEmpty()) return -1L
    val p = position.coerceIn(0f, frames.lastIndex.toFloat())
    val i = floor(p).toInt()
    val a = frames[i].epochSeconds
    val b = frames[(i + 1).coerceAtMost(frames.lastIndex)].epochSeconds
    return a + ((b - a) * (p - i)).toLong()
}

/** La posición de la línea de tiempo que corresponde a una hora, sin salirse de los extremos. */
private fun positionAt(frames: List<RainFrame>, time: Long): Float {
    if (frames.size < 2 || time <= frames.first().epochSeconds) return 0f
    val next = frames.indexOfFirst { it.epochSeconds > time }
    if (next < 1) return frames.lastIndex.toFloat()
    val a = frames[next - 1].epochSeconds
    val b = frames[next].epochSeconds
    return (next - 1) + (time - a).toFloat() / (b - a).coerceAtLeast(1L).toFloat()
}

/**
 * Dónde arranca la línea de tiempo: en la hora guardada ([savedTime]) si sigue entre las cargadas;
 * si no, en la última imagen del radar ([radarTime]) o en la hora en curso.
 */
private fun startPosition(frames: List<RainFrame>, savedTime: Long, radarTime: Long?): Float {
    if (frames.isEmpty()) return 0f
    val range = frames.first().epochSeconds..frames.last().epochSeconds
    if (savedTime in range) return positionAt(frames, savedTime)
    if (radarTime != null && radarTime in range) return positionAt(frames, radarTime)
    val now = System.currentTimeMillis() / 1000
    return frames.indexOfLast { it.epochSeconds <= now }.coerceAtLeast(0).toFloat()
}

/**
 * Posición continua entre las imágenes del radar para una hora (1,5 es "entre la segunda y la
 * tercera"), o null si esa hora no la cubre el radar: es más vieja que la primera o es futuro.
 */
private fun radarPosition(images: List<RadarImage>, time: Long): Float? {
    if (images.isEmpty() || time < 0) return null
    if (time < images.first().epochSeconds - RADAR_SLACK_SECONDS) return null
    if (time > images.last().epochSeconds + RADAR_SLACK_SECONDS) return null
    val next = images.indexOfFirst { it.epochSeconds > time }
    if (next < 0) return images.lastIndex.toFloat()
    if (next == 0) return 0f
    val a = images[next - 1].epochSeconds
    val b = images[next].epochSeconds
    return (next - 1) + (time - a).toFloat() / (b - a).coerceAtLeast(1L).toFloat()
}

/** Fondo mientras llegan las teselas: el gris del mapa oscuro de Esri, para que no destelle. */
private val MapBackground = Color(0xFF1B1D21)

/** El globo de "Mi ubicación": el mismo vidrio, algo más opaco porque va directo sobre la lluvia. */
private val BubbleGlass = SkySurface.Tint.copy(alpha = 0.9f)

/** El "−" de alejar, dibujado: el juego de íconos del proyecto no trae uno. */
@Composable
internal fun MinusGlyph(description: String) {
    val color = LocalContentColor.current
    Canvas(Modifier.size(24.dp).semantics { contentDescription = description }) {
        val y = size.height / 2
        drawLine(color, Offset(size.width * 0.23f, y), Offset(size.width * 0.77f, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
    }
}

/** Las dos barras de pausa, dibujadas, del mismo tamaño que el ícono de reproducir. */
@Composable
internal fun PauseGlyph(description: String) {
    val color = LocalContentColor.current
    Canvas(Modifier.size(24.dp).semantics { contentDescription = description }) {
        val bar = Size(size.width / 6f, size.height * 0.5f)
        val top = (size.height - bar.height) / 2
        val radius = CornerRadius(bar.width / 3)
        drawRoundRect(color, topLeft = Offset(size.width / 2 - bar.width * 1.5f, top), size = bar, cornerRadius = radius)
        drawRoundRect(color, topLeft = Offset(size.width / 2 + bar.width * 0.5f, top), size = bar, cornerRadius = radius)
    }
}

/**
 * Línea de tiempo propia: arriba una barra por hora con la lluvia en el centro del mapa (del color
 * de su intensidad); abajo la pista, con lo recorrido resaltado, marcas cada 3 horas, "Ahora" y la
 * perilla que se arrastra o se toca. El cursor se mueve parejo, sin saltos de hora en hora. Si se
 * está usando el radar, su tramo ([radarSpan], en posiciones) va teñido de celeste en la pista.
 */
@Composable
internal fun RainTimeline(
    frames: List<RainFrame>,
    rain: List<Float>,
    position: () -> Float,
    current: Int,
    stateText: String,
    radarSpan: ClosedFloatingPointRange<Float>?,
    nowPosition: Float,
    zone: ZoneId,
    onScrub: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Los colores de donde esté dibujada (acá, el vidrio del control).
    val ink = surfaceInk()
    if (frames.size < 2) return
    val last = frames.lastIndex.toFloat()
    val safeNow = nowPosition.coerceIn(0f, last)
    val nowIndex = safeNow.roundToInt()
    val latestScrub by rememberUpdatedState(onScrub)
    Column(modifier) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(54.dp)
                // Para TalkBack es un control deslizante: una hora por paso.
                .semantics {
                    contentDescription = tr("Línea de tiempo de la lluvia", "Rain timeline")
                    stateDescription = stateText
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current.toFloat().coerceIn(0f, last.coerceAtLeast(0f)),
                        0f..last.coerceAtLeast(0f),
                        (frames.size - 2).coerceAtLeast(0),
                    )
                    setProgress(action = { value ->
                        onScrub(value.roundToInt().toFloat())
                        true
                    })
                }
                .pointerInput(frames.size) {
                    detectTapGestures { latestScrub((it.x / size.width * frames.size - 0.5f).coerceIn(0f, last)) }
                }
                .pointerInput(frames.size) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        latestScrub((change.position.x / size.width * frames.size - 0.5f).coerceIn(0f, last))
                    }
                },
        ) {
            val slot = size.width / frames.size
            // La pista abajo, con lugar para la perilla; las barras arriba, sin tocarla.
            val trackY = size.height - 9.dp.toPx()
            val barsBottom = trackY - 12.dp.toPx()
            val barWidth = slot * 0.5f
            val maxBar = barsBottom
            frames.indices.forEach { i ->
                val mm = rain.getOrNull(i) ?: return@forEach
                val h = if (mm < 0.1f) 2.dp.toPx() else (maxBar * (mm / 6f).coerceIn(0.18f, 1f))
                val color = if (mm < 0.1f) ink.track else rainColorOf(mm)
                // Las horas que ya pasaron, más tenues.
                val alpha = if (nowIndex >= 0 && i < nowIndex) 0.55f else 1f
                drawRoundRect(
                    color.copy(alpha = color.alpha * alpha),
                    topLeft = Offset(slot * i + (slot - barWidth) / 2, barsBottom - h),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(barWidth / 2),
                )
            }
            val start = slot / 2
            val end = slot * last + slot / 2
            val stroke = 4.dp.toPx()
            drawLine(ink.track, Offset(start, trackY), Offset(end, trackY), strokeWidth = stroke, cap = StrokeCap.Round)
            if (radarSpan != null) {
                drawLine(
                    ink.accent.copy(alpha = 0.45f),
                    Offset(slot * radarSpan.start + slot / 2, trackY),
                    Offset(slot * radarSpan.endInclusive + slot / 2, trackY),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
            // Cursor: se lee la posición al dibujar, así moverse no recompone nada.
            val x = slot * position().coerceIn(0f, last) + slot / 2
            // Dejamos visible el tramo observado; la marca de Ahora usa exactamente
            // la posición a la que lleva el botón, incluso entre dos horas del modelo.
            val nowX = slot * safeNow + slot / 2
            drawLine(ink.accent, Offset(nowX, trackY - 8.dp.toPx()), Offset(nowX, trackY + 4.dp.toPx()),
                strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            // Una línea fina sube del cursor por las barras: se ve qué hora está tocando.
            drawLine(ink.content.copy(alpha = 0.45f), Offset(x, 0f), Offset(x, trackY), strokeWidth = 1.dp.toPx())
            drawCircle(ink.content, radius = 8.dp.toPx(), center = Offset(x, trackY))
            drawCircle(ink.knockout, radius = 3.dp.toPx(), center = Offset(x, trackY))
        }
        // Solo tres etiquetas, medidas y ajustadas al ancho real; se omite un extremo
        // si con letra grande se superpone con Ahora. Nunca se recorta la etiqueta central.
        Layout(
            content = {
                Text(timeOf(frames.first().epochSeconds, zone), style = MaterialTheme.typography.labelSmall,
                    color = ink.variant, maxLines = 1)
                Text(tr("Ahora", "Now"), style = MaterialTheme.typography.labelSmall,
                    color = ink.accent, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(timeOf(frames.last().epochSeconds, zone), style = MaterialTheme.typography.labelSmall,
                    color = ink.variant, maxLines = 1)
            },
            modifier = Modifier.fillMaxWidth(),
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val loose = Constraints(maxWidth = width)
            val labels = measurables.map { it.measure(loose) }
            val slot = width.toFloat() / frames.size
            val center = slot * safeNow + slot / 2f
            val middle = (center - labels[1].width / 2f).roundToInt().coerceIn(0, (width - labels[1].width).coerceAtLeast(0))
            val end = width - labels[2].width
            val gap = 4.dp.roundToPx()
            layout(width, labels.maxOf { it.height }) {
                labels[1].place(middle, 0)
                if (labels[0].width + gap <= middle) labels[0].place(0, 0)
                if (middle + labels[1].width + gap <= end) labels[2].place(end, 0)
            }
        }
    }
}

/** Mismo color que la lluvia del mapa, opaco, para las barras de la línea de tiempo y la leyenda. */
private fun rainColorOf(mm: Float): Color = Color(RainMap.rainColor(mm) or 0xFF000000.toInt())

/** "Lluvia moderada · 2,1 mm" para el punto tocado. */
private fun rainText(mm: Float): String {
    // En la unidad elegida (mm o pulgadas).
    val amount = mmText(mm.toDouble())
    return when {
        mm < 0.1f -> tr("Sin lluvia", "No rain")
        // Los mismos tramos que la leyenda: ligera hasta 1,5 mm, moderada hasta 4, fuerte hasta 15.
        mm < 0.5f -> tr("Llovizna", "Drizzle") + " · $amount"
        mm < 1.5f -> tr("Lluvia ligera", "Light rain") + " · $amount"
        mm < 4f -> tr("Lluvia moderada", "Moderate rain") + " · $amount"
        mm < 15f -> tr("Lluvia fuerte", "Heavy rain") + " · $amount"
        else -> tr("Lluvia extrema", "Extreme rain") + " · $amount"
    }
}

private fun timeOf(epochSeconds: Long, zone: ZoneId): String =
    shortHour(Instant.ofEpochSecond(epochSeconds).atZone(zone).toLocalDateTime())

/** "hace 20 min", "ahora", "en 3 h". [minutes]: para el radar, que va de a 10 minutos; el modelo va por hora. */
private fun relativeLabel(epochSeconds: Long, minutes: Boolean): String {
    val seconds = epochSeconds - System.currentTimeMillis() / 1000
    val mins = (seconds / 60.0).roundToInt()
    val hours = (seconds / 3600.0).roundToInt()
    val relative = when {
        minutes && abs(mins) < 3 -> tr("ahora", "now")
        minutes && abs(mins) < 60 -> if (mins < 0) tr("hace ${-mins} min", "${-mins} min ago") else tr("en $mins min", "in $mins min")
        hours == 0 -> tr("ahora", "now")
        hours < 0 -> tr("hace ${-hours} h", "${-hours} h ago")
        else -> tr("en $hours h", "in $hours h")
    }
    return relative
}

/** "miércoles 2 de diciembre" en la zona del lugar que se mira. */
private fun dayLabel(epochSeconds: Long, zone: ZoneId): String =
    Instant.ofEpochSecond(epochSeconds).atZone(zone)
        .format(DateTimeFormatter.ofPattern(tr("EEEE d 'de' MMMM", "EEEE, MMMM d"), Lang.locale))

/**
 * "¿Agregar Córdoba a tus ciudades?". Mientras el geocodificador busca el nombre se dice que se
 * está buscando; si el teléfono no tiene o no encuentra nada, se ofrece con las coordenadas.
 */
@Composable
private fun AddPlaceDialog(point: MapPoint, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val context = LocalContext.current
    val fallback = String.format(java.util.Locale.getDefault(), "%.2f, %.2f", point.latitude, point.longitude)
    // null mientras busca; después, el nombre o las coordenadas.
    val name by produceState<String?>(null, point) {
        value = LocationProvider.placeName(context, Coordinates(point.latitude, point.longitude)) ?: fallback
    }
    val shown = name
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Place, contentDescription = null) },
        title = {
            Text(
                if (shown == null) tr("Buscando el lugar…", "Looking up the place…") else tr("¿Agregar $shown a tus ciudades?", "Add $shown to your cities?"),
            )
        },
        text = {
            Text(
                tr(
                    "Vas a ver su pronóstico al deslizar entre ciudades, en los widgets y en los avisos.",
                    "You'll see its forecast when swiping between cities, in widgets and in alerts.",
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = { if (shown != null) onConfirm(shown) }, enabled = shown != null) {
                Text(tr("Agregar", "Add"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancelar", "Cancel")) } },
    )
}
