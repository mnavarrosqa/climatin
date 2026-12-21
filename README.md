# Climatin

App Android de clima con widgets Material You, al estilo de los Pixel.

- **Kotlin + Jetpack Compose** con Material 3 y colores dinámicos (toman el fondo de pantalla en Android 12+).
- **Cielo animado** detrás del pronóstico: sol, nubes, lluvia, nieve, niebla, estrellas o relámpagos según el clima.
- **Varias ciudades**: buscador, se desliza entre ellas. En *Ciudades* (ícono de lista, arriba a la izquierda) son tarjetas con su cielo y temperatura: se quitan deslizando (con deshacer) y se reordenan manteniéndolas apretadas.
- **Ajustes ordenados por categoría** (engranaje, arriba a la derecha): pantalla del clima, unidades, notificaciones, ubicación, fondo de pantalla, widgets y acerca de, cada una con un resumen de cómo está.
- **Claro y oscuro**: tema del sistema, claro u oscuro, y color de acento (del fondo de pantalla con Material You, azul, verde, naranja, rosa o violeta) en *Ajustes → Apariencia*. Sobre el cielo, los íconos del sistema van siempre claros.
- **Ícono de la app** a elección (Atmósfera, Radar, Brisa, Eclipse, Clásico, Noche, Atardecer o Claro), con `activity-alias`: la actividad real es `ClimaActivity` y el alias del ícono de siempre conserva el nombre `.MainActivity` para no romper los accesos de la pantalla de inicio.
- **Adaptive Weather (1.44)**: portada con encabezado de temperatura e ilustración separados, aviso climático prioritario y tarjetas translúcidas de horas y días. Cinco días visibles (tres en modo compacto), ampliables hasta 14 (7 en compacto).
- **Pantalla del clima a medida** (*Ajustes → Pantalla del clima*): tamaño de la temperatura y qué datos van debajo, pronóstico compacto, cielo animado, reducido o quieto, fondo de cielo o foto del lugar (libre, de Wikimedia Commons, desenfocada y con el crédito del autor), y orden de las tarjetas.
- **Apodos para las ciudades** (deslizar a la derecha en *Ciudades*): se ven en el pronóstico, los widgets y los avisos.
- **Datos**: temperatura por hora en gráfico (tocá una hora para ver sensación térmica, viento y lluvia), humedad, viento, UV, calidad del aire, presión, visibilidad, amanecer/atardecer y fase lunar, con medidores, brújula, arco del sol y dibujo de la luna.
- **Diseño Material 3 Expressive**: tipografía Google Sans Flex (descargable, con Roboto Flex de respaldo), encabezado que se achica al bajar, carga con esqueleto animado, vibración leve y gesto "atrás" predictivo.
- **Notificaciones** (*Ajustes → Notificaciones*): lluvia que empieza (con 15, 30 o 60 min de anticipación, duración e intensidad) o que para, revisando cada 15 minutos; alertas del SMN con nivel amarillo, naranja o rojo y aviso cuando terminan; resumen diario a la hora elegida; cambios bruscos (temperatura, heladas, viento, UV); botones "Ver mapa de lluvia" y "No avisar más hoy"; horario de silencio (las alertas rojas pasan igual); temperatura en la barra de estado con las próximas horas al expandirla; hora dorada antes del amanecer y del atardecer; y avisos de prueba.
- **En vivo (Android 16, Live Updates)**: la lluvia que viene con cuenta regresiva y "Para en…" mientras llueve, alertas naranjas y rojas hasta que terminan, la temperatura como chip y **Salgo ahora** (dos horas de clima en vivo, desde ajustes rápidos, el acceso directo del ícono o Ajustes). Barra `ProgressStyle` y pedido de promoción; el sistema decide si los muestra como chip.
- **Widgets con Glance** (cada uno elige ciudad y estilo al agregarlo o con el lápiz):
  - **Clima ahora**: responsive, de 1x1 (ícono y temperatura) a 4x2 (ciudad, máx/mín y próximas horas).
  - **Pronóstico**: estado actual y próximos días; si lo agrandás, también las próximas horas.
  - **De un vistazo**: fecha y clima sin fondo, como el del Pixel.
  - **Gráfico**: curva de temperatura de las próximas horas.
  - **Burbuja**: círculo con ícono, temperatura y máx/mín.
  - **Píldora**: una línea con ícono, temperatura y estado.
  - **Semana**: los próximos días en lista.
  - **Sol**: arco de amanecer a atardecer con la posición del sol.
  - **Próxima hora**: barras de lluvia cada 15 minutos.
  - **Ciudades**: todas tus ciudades en una lista.
  - **Indicador**: índice UV, calidad del aire, humedad o viento (con brújula) en un medidor.
- **En los widgets**: frase del momento ("Llevá paraguas a las 17", "UV alto", "Mañana 6° más fresco"…), ⟳ para actualizar, › para pasar de ciudad, y tocar un día u hora abre su detalle en la app.
- **Estilos de widget**: Sistema (colores del fondo de pantalla), Color (más intenso), Transparente (texto blanco sobre el fondo de pantalla) o Cielo (degradado del clima actual). Se eligen con vista previa al agregar el widget.
- **Personalización de widgets** con el widget real como vista previa (tres tamaños, sobre fondo claro, oscuro, foto o cielo): estilo, color fijo o del fondo de pantalla, opacidad, esquinas, partes visibles (frase, ciudad, máx/mín, ⟳ y ›), qué hace al tocarlo, ciudad fija o que rota, y copiar de otro widget. En *Ajustes → Widgets* están los 11 para agregarlos sin pasar por el launcher.
- **Vistas previas reales** en el selector de widgets, con los colores del sistema en claro y oscuro; en Android 15+, con tus datos.
- **Mapa de lluvia** animado: la lluvia de Open-Meteo (de 3 horas atrás a 12 adelante, sin clave) sobre el mapa gris de Esri. Se arrastra, se pellizca, doble toque acerca, tocar un punto dice cuánto llueve ahí; muestra tus ciudades, una leyenda de colores y "Ahora" en la línea de tiempo. Es lluvia calculada por el modelo, no radar.
- **Alertas del SMN** para lugares en Argentina, en la app y como notificación opcional.
- **Detalle por día** (curva por hora, lluvia total, viento máximo, UV) y pronóstico de **14 días**.
- **Unidades**: °C/°F, km/h, m/s, mph o nudos, hPa, inHg o mmHg, y 12/24 h.
- **Fondo de pantalla animado** con cuatro diseños (Cielo, Paisaje con sierras, Formas de Material 3 y Oscuro para pantallas OLED). Se corre al pasar de pantalla, entibia los colores al amanecer y al atardecer, puede mostrar la temperatura y tiene modos Fluida, Ahorro y Quieta. Se configura con vista previa en vivo desde la app o desde el selector de fondos.
- **Botón de ajustes rápidos** con el clima.
- **Wear OS** (módulo `wear`): tarjeta y complicación con el clima del reloj.
- **Plegables y tablets**: en pantallas anchas el pronóstico va en dos paneles.
- **Temperatura en la barra de estado** (opcional), con notificación silenciosa.
- **Español e inglés** según el idioma del teléfono (o el elegido para la app en Android 13+).
- **Datos**: [Open-Meteo](https://open-meteo.com) (pronóstico, calidad del aire y buscador de ciudades), gratis y sin API key.
- **Ubicación aproximada** (`ACCESS_COARSE_LOCATION`), y opcionalmente "todo el tiempo" para que los widgets te sigan con la app cerrada.
- **Actualización**: WorkManager cada 30 minutos, solo con conexión.

## Navegación Liquid Glass

La barra flotante usa el componente reutilizable `FloatingNavBar` (`ui/BottomBar.kt`), con cuatro pestañas existentes (Clima, Mapa, Ciudades y Ajustes). En ventanas de al menos 720 dp de ancho y 320 dp de alto pasa al riel lateral. Respeta las áreas seguras y el espacio reservado en el contenido (`LocalBottomBarSpace` / `LocalNavRailSpace`); el mapa conserva su estado por ubicación y la barra sigue oculta en bienvenida/comparación y al bajar en el pronóstico, excepto con TalkBack.

- `LiquidNavStyle`: radio de desenfoque, opacidades sobre cielo y tema, reflejo y elevación.
- `NavBackdrop`: reutiliza la lista de dibujo GPU del contenido anterior y desenfoca solamente detrás de la barra; en Android anterior a 12, sin aceleración o con poca RAM, se usa el acabado translúcido sin desenfoque. Puede desactivarse con `blurRadius = 0.dp` o sin proporcionar el backdrop.
- `LiquidNavGeometry`: geometría común para el riel y la píldora. Ambos extremos del indicador se retargetean de manera independiente con resortes, incluso con selección rápida. Compose respeta la escala de animación del sistema. Se conserva la respuesta háptica estándar y las áreas táctiles de al menos 48 dp cuando hay espacio.
- Pruebas: `./gradlew :app:testGithubDebugUnitTest --tests '*LiquidNav*'`. Incluyen geometría, selección, cambios rápidos, mapa deshabilitado y capturas de teléfono y plegable.

## Actualizaciones

Cada versión nueva (cuando cambia `versionName`) se publica sola en [climatin-releases](https://github.com/mnavarrosqa/climatin-releases/releases), un repo público que solo tiene los APK. La app consulta ahí cada 3 horas como mucho (y al volver a abrirla) y avisa con una notificación dentro de la app; al tocar Actualizar la baja sola (con barra de avance) y abre el instalador de Android (la primera vez pide permitir "Instalar apps desconocidas"); también se puede buscar a mano en *Ajustes → Acerca de y actualizaciones*. La app tiene dos variantes: `github` (la que se instala a mano, con esta actualización) y `play` (para la tienda, sin el permiso de instalar apps; ahí actualiza Play).

Para que funcione, el repo `climatin` necesita el secreto `RELEASES_TOKEN`: un token de GitHub con permiso de escritura de contenido (*Contents: Read and write*) solo sobre `climatin-releases`.

Los APK se firman con una clave de prueba fija (`keystore/debug.keystore`), así cada versión se instala encima de la anterior. Para Play Store se usa la clave propia (ver [PUBLICAR.md](PUBLICAR.md)).

## Instalar el APK

Cada push a `main` compila el APK en GitHub Actions. Entrá a **Actions → Build APK → la última corrida → Artifacts → `clima-apk`**, bajalo e instalalo en el teléfono (hay que permitir "instalar apps desconocidas").

- `app-debug.apk`: para probar.
- `app-github-release.apk`: minificado y firmado con la clave de debug (o con la propia, si está configurada).
- `wear-release.apk`: la app del reloj. Se instala con `adb install` sobre el reloj en modo depuración.

## Compilar en tu máquina

Con Android Studio (Ladybug o posterior) abrí la carpeta y dale Run. Por consola:

```bash
./gradlew assembleDebug
```

Requiere JDK 17 y el SDK de Android 36.

## Estructura

```
core/   Modelos, cliente de Open-Meteo, formatos, unidades e íconos (compartido; tiene tests)
app/    App del teléfono
├── data/        Ubicación, caché, alertas del SMN y radar
├── ui/          Pantallas Compose, cielo animado y tema Material You
├── widget/      Widgets Glance y su configuración
├── wallpaper/   Fondo de pantalla animado
├── tile/        Botón de ajustes rápidos
└── work/        Refresco periódico y notificaciones
wear/   App de Wear OS (tarjeta y complicación)
```

Los tests corren con `./gradlew :core:testDebugUnitTest`. Las capturas de pantalla (teléfono, plegable, tablet; claro, oscuro; español, inglés) se generan con `./gradlew :app:testDebugUnitTest` en `app/build/capturas/`, y el CI las deja en el artifact `capturas`. Para publicar en Play Store, ver [PUBLICAR.md](PUBLICAR.md).

## Ubicación en segundo plano

Sin el permiso "Permitir todo el tiempo", Android no siempre entrega la ubicación con la app cerrada y el widget usa la última conocida. Se activa en *Ajustes → Ubicación → Con la app cerrada*.

### Inicio adaptativo

`ForecastContent` decide los paneles por su ancho útil (descontando riel y áreas seguras): una columna por debajo de 600 dp, dos desde 600 dp y tres desde 1100 dp. Con letra grande los umbrales crecen. En dos paneles, el ahora y las métricas quedan a la izquierda; horas y días a la derecha. Cada panel tiene desplazamiento independiente. Al abrir por primera vez un formato, busca la tarjeta visible por su clave; al regresar a un formato ya visitado, recupera su propia posición. La expansión de días y selección/desplazamiento horizontal de horas también se conservan en la pantalla de la ciudad.

Se conservan el orden y la visibilidad elegidos dentro de cada panel, el tamaño y líneas del encabezado, unidades, densidad, fondos y la barra Liquid Glass. Las filas diarias saltan a dos líneas cuando no cabe el rango; los mosaicos se apilan con poco ancho o letra grande. No hay bibliotecas nuevas. Las animaciones usan las físicas y la escala de duración de Compose, y el vidrio existente mantiene contraste sin exigir desenfoque.

Pruebas: `AdaptiveForecastTest` cubre umbrales, orden, visibilidad, continuidad por clave y adaptación de filas. `CapturasTest` genera teléfono claro/oscuro, plegable claro/oscuro y con letra ampliada, tablet, e incluye el riel o cápsula con su espacio reservado.

### Radar & Motion (1.45)

`RadarChrome` y `RadarPlaybackPanel` reciben un `RadarDisplay` y callbacks, separados de la carga y dibujo de teselas de `RadarScreen`. El ancho útil, alto y escala de fuente deciden si el panel se acopla al inicio o flota de lado a lado; los botones de zoom pasan a la cabecera en alturas reducidas. Se reservan áreas seguras, espacio de navegación y un panel desplazable si no entra su contenido. Los estados del mapa conservan centro, escala y hora por instante al cambiar de formato o recargar el modelo.

La fuente se identifica explícitamente (RainViewer: señal observada; Open-Meteo: estimación o pronóstico). La leyenda del radar no promete milímetros por hora; las barras de la línea de tiempo siempre son estimaciones del modelo. Se mantienen el gesto de pellizco, doble toque, consulta de puntos, agregar ciudades, reintento y botón Ahora. No se interpreta un punto fuera de cobertura como seco.

Transiciones de fuente y ayuda usan Compose y los resortes compartidos; la reproducción mantiene el fundido continuo existente. Si el sistema desactiva animaciones, inicia en pausa y la reproducción activada por el usuario avanza a intervalos en lugar de un bucle instantáneo. El riel aumenta su ancho y el espacio reservado según la escala de fuente (hasta 2×) y admite dos renglones para fuentes grandes.

`RadarPresentationTest` cubre fuente, cobertura y tamaño de panel. `RadarChromeTest` prueba selección de hora, reproducción/pausa, Ahora, ayuda, zoom y regreso al centro, y genera capturas de teléfono, plegable, apaisado y plegable con letra grande con controles reales y un mapa esquemático/lluvia sintética (sin red).

## Atmósfera (1.46.0)

La identidad principal utiliza una C de cinta azul hielo y dorado sobre cielo profundo, en vectores adaptables nativos de 108dp, sin bitmaps ni dependencias nuevas. Las máscaras las decide Android. Cada opción incluye una capa monocromática; las cuatro variantes clásicas conservan el monograma original. El icono predeterminado de teléfono y Wear OS comparte recursos en `core`. La animación de inicio usa la misma C.

En Ajustes → Apariencia se muestran ocho alternativas en una grilla que adapta las columnas al ancho y tamaño de letra, con estado de selección accesible. `.MainActivity` conserva su identidad de componente y muestra Atmósfera; quien desea el antiguo Monograma puede elegir Clásico. Se conservan los alias anteriores de Noche, Atardecer y Claro y sus estados del PackageManager; los cuatro alias nuevos se desactivan por defecto. El cambio enciende el nuevo alias antes de apagar los demás y rearma los accesos directos de Salgo ahora y las ciudades. El launcher puede tardar o requerir agregar de nuevo el acceso como antes.

`AppIconTest` comprueba recursos adaptables/monocromáticos, alias y selección del PackageManager. `AppIconPickerTest` comprueba selección accesible y captura teléfono, oscuro, plegable, tablet, letra grande y máscaras de vista previa. No sustituye pruebas en un launcher o Wear físico.
