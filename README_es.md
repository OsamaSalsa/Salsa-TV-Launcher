[English](README.md) | **Español** | [Português](README_pt.md) | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – Lanzador para TV (v6.15)

**Lanzador y pantalla de inicio sin publicidad para Android TV con reproductor IPTV integrado, centro multimedia y compatibilidad con Google TV. También funciona en teléfonos y tabletas Android.**

Creado con Kotlin y Jetpack Compose. Compatible con Android 8.0+ (Android TV, Google TV, TV boxes y teléfonos/tabletas móviles).

![Pantalla de inicio de Salsa TV Launcher en Android TV](docs/screenshots/home_es.jpg)

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-6.15-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![APK Size](https://img.shields.io/badge/APK-8.17%20MB-0284C7.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

</div>

---

## Características

La mayoría de las pantallas de inicio de smart TV están saturadas de banners promocionales, vistas previas automáticas de video y filas patrocinadas. Salsa TV Launcher es un lanzador sin publicidad: no muestra anuncios propios ni incluye SDK de análisis o rastreo. Combina las herramientas diarias de TV y dispositivos móviles en un único centro ligero.

1. **Reproductor IPTV con favoritos**: Reproductor compatible con múltiples listas M3U y guía XMLTV EPG con favoritos en 1 clic en la pantalla de inicio, cambio numérico 0–9 y recuperación inteligente de errores (Siguiente canal más reintento automático en 15 segundos). Pulsar OK tres veces en la tarjeta IPTV vacía desbloquea un regalo oculto.
2. **YouTube TV (TV y Móvil)**: Experiencia completa de YouTube TV Leanback tanto en Modo TV como en Modo Móvil, con estabilidad SurfaceView y H.264, capas transparentes y nombres en 33 idiomas. En Modo Móvil, una cruceta D-Pad y botón Atrás transparentes en la esquina inferior derecha se ocultan durante la reproducción y dejan el 15% inferior libre para Saltar anuncio y controles.
3. **Descargador (Downloader)**: Rápido descargador de archivos y APK localizado en los 33 idiomas (por ejemplo Downloader y داونلودر), con instalación de APK en 1 clic y guardado directo en Descargas.
4. **Tienda en vivo (Live Store)**: Catálogo de aplicaciones en línea sin listas fijas codificadas. Incluye navegadores web, redes sociales, reproductores y utilidades en 9 categorías.
5. **Cuatro portales de juegos y marcadores web**: Disfruta de juegos web HTML5 con soporte de ratón virtual en CrazyGames, Poki, Playhop y EasyGames (easy-games.io). Los marcadores web incluyen TechnoBaldy, YouTube Kids TV, Google y sitios personalizados, con descarga automática de iconos en alta resolución y activación del teclado en campos de texto.
6. **Escudo AdGuard DNS**: Filtro DNS local basado en VPN con dos modos: Bloqueo de anuncios y rastreadores y Modo Familiar protegido por PIN. (Los sitios web externos, YouTube y portales de juegos pueden mostrar su propia publicidad de terceros).
7. **Búsqueda por voz y búsqueda difusa**: Busca simultáneamente en aplicaciones instaladas, canales IPTV, entradas de la Tienda y consultas en la web o YouTube en 33 idiomas con tolerancia a erratas.
8. **Centro de Notificaciones, Recordatorios y Google Calendar**: Ábrelo desde el icono de campana en la barra superior para ver el **Mes completo**, el **Día completo (24 h)** y los **Próximos recordatorios**. Crea o edita eventos con **Alarma vinculada** (notificación exacta y aviso en pantalla) o **Solo evento**, sincroniza la cuenta de Google Calendar propia de cada perfil (mediante el calendario del dispositivo o enlace `.ics`), añade automáticamente festivos religiosos y nacionales de Google por país y oculta elementos sin borrarlos.

> Consulta el historial completo de versiones de v3.1 a v6.15 en [CHANGELOG.md](CHANGELOG.md) y en [GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Novedades en la v6.15

Última versión estable: **v6.15** (Build 90 • APK compacto de `8,17 MB` • SHA-256 verificado)

* **Reordenar el dock móvil, fondos en GitHub e Inputs (v6.15)**: Pulsación larga y arrastre directo de los iconos del dock inferior en Modo Móvil **sin mostrar menú** (orden guardado por perfil, RTL/LTR); los **202 fondos** (con miniaturas y créditos de título/autor en la presentación) se trasladaron a GitHub; iconos móviles más grandes con etiquetas de 2 líneas y nuevo logo; **Inputs** en menú flotante con el icono estándar de Android TV y categoría cristiana 4K.
* **Ajustes Live UI y recuperación instantánea del control remoto (v6.11)**: Se corrigió la navegación D-pad dentro de Live UI Settings, se eliminaron bucles duplicados de aurora, se evitó que el modo infantil cerrara la ventana y se desactivó la retención de foco al salir para que las flechas funcionen al instante.
* **Recuperación total del foco en toda la app (v6.09 y v6.11)**: Al salir de Ajustes, Clima, Economía, Deportes, Noticias, Alertas, Red, IPTV, Búsqueda, Perfiles o Live UI, el foco vuelve directamente al icono de origen con protección automática para las flechas, saltos RTL/LTR fluidos en Ajustes, tooltips integrados sin `PopupWindow` y corrección de teclas en el reproductor IPTV y alarmas.
* **Etiquetas cortas y fuente Cairo en tooltips árabes (v6.11)**: Nombres del menú superior más concisos en **33 idiomas** situados justo debajo de cada icono enfocado, usando la fuente **Cairo** para etiquetas árabes.
* **Asistente de configuración inicial (v6.08–v6.11)**: Fondo dinámico principal atenuado al **50%** con bloques translúcidos al **80% de visibilidad** (`alpha = 0.80f`), selector de idioma compacto, Launcher Manager solo en horizontal cuando hace falta y selector de canales favoritos en 2 columnas.
* **Fondo de presentación 4K, fuentes RSS y mejoras clave (v6.08–v6.10)**: Presentación 4K cada 15 minutos con fundido suave y visibilidad predeterminada al **80%**, tarjetas negras sin borde (`0dp`, opacidad `50%`), **Gestor de fuentes de noticias RSS/Atom**, velas `12H` en Economía, sincronización automática de Google Calendar cada 15 min, audio de inicio sin conexión y protección reforzada compatible con Google Play Protect.

---

## Pantalla de inicio y personalización

* **Pantalla de inicio limpia**: La cuadrícula inferior no tiene botón de edición. Reordena aplicaciones con pulsación larga de OK en TV o arrastrando en Modo Móvil. El cursor de TV se oculta discretamente y el reloj central se reduce a una barra superior compacta al desplazarse más de 240dp.
* **Diseño visual plano**: Bordes planos y resaltes de foco nítidos en cada pantalla, tarjeta, diálogo y botón, sin sombras ni halos borrosos.
* **Controles de diseño, cristal y color**: Elige iconos de la barra superior (Centro de control, Ajustes directos o Ambos) y muestra u oculta las etiquetas del menú superior (ocultas por defecto). Ajusta la posición de inicio de apps (6 niveles, por defecto 450), de 3 a 7 iconos por fila y opacidad de 10% a 100%. También disponible: colores dinámicos Material You, 8 tonos de acento por perfil y panel HUD de ajustes en la pantalla de inicio.
* **Reloj, fecha y saludos multilingües**: Interfaz y tipografía completas en 33 idiomas, incluyendo Cairo para árabe y Playpen Sans Arabic / Comic Relief para niños. Opciones de reloj en formato 12h o 24h con segundos opcionales y 3 tamaños. Formatos de fecha internacionales o de EE. UU., y saludos personalizados o poéticos que cambian cada hora.
* **Modo Móvil y barra de acceso rápido**: Diseñado para teléfonos y tabletas Android además de televisores. Desliza una barra vertical de acceso rápido en horizontal o usa un dock inferior fijo en vertical. Las aplicaciones añadidas aparecen con iconos sin marco y admiten reordenación táctil directa.
* **Ticker de noticias inferior en vivo (opcional)**: Desactivado por defecto y oculto en Modo Niños. Actívalo en los ajustes de Live UI para mostrar una barra fluida de borde a borde en la pantalla de inicio. Alterna entre Noticias de última hora con código de color, Economía (índices bursátiles, 4 divisas y 4 criptomonedas/metales con flechas de tendencia verdes y rojas, y eventos del calendario económico con banderas de países), Deportes (titulares de fútbol y los últimos 3 partidos por liga con escudos de clubes) y Clima (boletín y pronóstico de 5 días con mini iconos). El desplazamiento táctil y con D-pad permanece despejado.

---

## Rendimiento

* **Precarga paralela rápida**: Los paquetes de apps, iconos y banners se decodifican de forma concurrente en procesadores multinúcleo al inicio, garantizando una respuesta inmediata.
* **Transiciones fluidas a 60 fps**: Las transiciones de foco por hardware con graphicsLayer tardan solo 110 ms, y los degradados ambientales ligeros mantienen el desplazamiento fluido incluso en TV boxes básicos.
* **Compilación compacta (alrededor de ~8.17 MB)**: La reducción de código con R8, la optimización de banners en WebP y la ausencia de recursos innecesarios mantienen la instalación muy ligera. No se ejecutan servicios en segundo plano de análisis ni rastreo.

---

## Salvapantallas y modo de reposo ambiental

* **Traspaso externo (desactivado)**: Libera el bloqueo FLAG_KEEP_SCREEN_ON para que el salvapantallas del sistema de Android TV o una app ambiental externa tomen el control.
* **Reposo ambiental integrado (activado)**: El tiempo de espera predeterminado es de 10 minutos, con opciones de 2, 5, 10, 15 y 30 minutos y vista previa instantánea. Hay cinco modos disponibles:
  * **Modo reloj (8 temas)**: Minimalista clásico, Reflejo de aurora esmeralda (reloj y clima espejados), Anillos de actividad tecnológica (RAM, almacenamiento y CPU), Cronógrafo dorado real (agujas en movimiento, subesferas de telemetría y marca de agua) y 4 temas de alarma kawaii coordinados con el Modo Niños.
  * **Fondos 4K e información**: Un degradado en esquina de 45 grados muestra paisajes en 4K o auroras (9 paletas de aurora) con reloj, fecha y saludo.
  * **Video cinematográfico y reproducción USB local (m.youtube.com y Media3)**: 5 ajustes preestablecidos de video ambiental, URLs o IDs personalizadas de YouTube, títulos oficiales de YouTube en caché en el idioma de la app y archivos de video locales o USB a través de Storage Access Framework (SAF).
  * **Pase de diapositivas de fotos**: Reproduce carpetas de almacenamiento local o USB, imágenes seleccionadas o paquetes 4K. Opciones de movimiento: Ken Burns, zoom suave y estático. 6 transiciones, 7 capas de partículas (nieve, luciérnagas, lluvia, hojas de otoño, sakura, estrellas, bokeh), música de fondo o MP3 y atenuación nocturna.
  * **Paneles inteligentes y texto dinámico (12 temas)**: Alterna automáticamente paneles de Clima, Noticias, Economía y Deportes, o muestra 12 fondos animados de texto con lector de voz TTS y pistas de música tranquila.

---

## Perfiles, Modo Niños y controles de privacidad

* **Perfiles multiusuario**: Cada usuario cuenta con preferencias independientes de color de acento, fondo de pantalla, salvapantallas, idioma, listas y favoritos IPTV, ciudad del clima y equipos deportivos favoritos. Cada perfil también define acceso abierto, protegido por PIN u oculto para apps, juegos, web, IPTV, ajustes y Live UI.
* **Modo Niños con PIN obligatorio**: Cuatro temas disponibles: Unicornio arcoíris, Jardín mágico, Explorador espacial y Selva de dinosaurios (temas 1920×1080 de GitHub). La protección de doble pulsación (2×) protege los botones restringidos, los sonidos son divertidos y AdGuard DNS se bloquea automáticamente en modo familiar.
* **Códigos PIN y recuperación de administrador**: No hay PIN por defecto (el antiguo 1234 ha sido eliminado). La creación de PIN requiere introducirlo dos veces. Los ajustes opcionales incluyen bloqueo de entrada al perfil, copia de seguridad y restauración cifrada en JSON (con contraseña o exclusión de PIN) y PIN maestro de administrador en el perfil principal para recuperación.
* **Gestor de almacenamiento de apps y 10 accesos directos del sistema**: Consulta aplicaciones ordenadas por tamaño de APK (MB), desinstala apps no utilizadas y accede a Wi-Fi, Ethernet, pantalla, sonido, fecha y hora, opciones de desarrollador, ajustes del sistema, información de la app, gestor de almacenamiento y Launcher Manager mediante ADB local.

> **Aviso importante sobre el Modo Niños y Protección Familiar**: Salir del Modo de Protección Familiar dentro del lanzador requiere su PIN de 4 dígitos. Sin embargo, un lanzador por sí solo no puede evitar que un niño salga a través de otra app instalada o el botón Inicio del sistema. Para evitarlo, establezca Salsa TV Launcher como la aplicación de inicio predeterminada del dispositivo y bloquee también los Ajustes del Sistema (u otros lanzadores y navegadores) con el PIN de bloqueo de aplicaciones.

---

## Paneles informativos en vivo integrados

Ábrelos desde la barra superior o desde el salvapantallas de paneles:

* **Clima en vivo**: Revelación horizontal en 4 etapas que comienza con cielo animado; desliza hacia arriba para ver tarjetas de pronóstico. Incluye modo vertical, pronóstico de 7 días, métricas por hora, búsqueda directa de ciudad y detección GPS de ciudad, en °C o °F.
* **Centro de noticias en vivo**: Diseño editorial en tarjetas completas en 5 categorías sin duplicados en 33 idiomas, con lector de voz de noticias opcional (TTS).
* **Panel económico**: Indicadores de mercado en tiempo real, divisas e índices financieros en un diseño limpio adaptado para TV.
* **Centro de 9 deportes en vivo (365Scores)**: Resultados en directo, probabilidades de victoria, clasificaciones, máximos goleadores, titulares y fondos dinámicos de estadios para fútbol, baloncesto, tenis, balonmano, voleibol, fútbol americano, hockey sobre hielo, béisbol y rugby.
* **Notificaciones y Google Calendar**: Planificador mensual, diario (24 h) y de recordatorios desde la barra superior, con alarmas vinculadas, sincronización por perfil, festivos automáticos de Google y ocultación sin borrado.

---

## Seguridad y permisos

Salsa TV Launcher no incluye ningún SDK de análisis o rastreo y aplica estrictas prácticas de privacidad en el propio dispositivo:

* **HTTPS por defecto** (`network_security_config.xml`): El tráfico HTTP sin cifrar está deshabilitado globalmente (cleartextTrafficPermitted="false"), con excepciones mínimas estrictamente delimitadas para emisiones heredadas.
* **Navegación segura en WebView**: Google Safe Browsing está activo en los WebViews integrados (EnableSafeBrowsing=true) con exclusión voluntaria de métricas (MetricsOptOut=true).
* **Actualizaciones OTA verificadas**: AppUpdateManager comprueba version.json y lanzamientos de GitHub. Antes de instalar una actualización, verifica la suma de comprobación SHA-256, el nombre del paquete y el certificado de firma coincidente del APK.
* **Sin permisos invasivos de almacenamiento o multimedia**: No solicita MANAGE_EXTERNAL_STORAGE ni READ_MEDIA_*. Los fondos de pantalla, pases de diapositivas, videos y audios utilizan el Photo Picker estándar de Android sin permisos y el Storage Access Framework (SAF). Las descargas se guardan en Descargas mediante MediaStore en Android 10+.

| Permiso | Por qué es necesario |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Transmisión de canales IPTV, carga de paneles de clima, noticias, economía y deportes, catálogo de la Tienda y actualizaciones OTA de GitHub. |
| `ACCESS_COARSE_LOCATION` | Ubicación aproximada a nivel de ciudad para el widget y panel del clima local (opcional). Sin rastreo GPS preciso. |
| `RECORD_AUDIO` | Opcional. Se utiliza únicamente al iniciar la búsqueda por voz para buscar apps, canales IPTV o consultas web. |
| `REQUEST_INSTALL_PACKAGES` | Se utiliza solo al instalar explícitamente un APK a través del Descargador, la Tienda o el actualizador OTA de GitHub. |
| `REQUEST_DELETE_PACKAGES` | Se utiliza únicamente cuando pulsas Desinstalar de forma explícita en el Gestor de almacenamiento o Gestión de apps. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Se utiliza solo al activar el escudo local de AdGuard DNS / Protección Familiar, que enruta consultas DNS a AdGuard DNS sin servidores externos. |
| `RECEIVE_BOOT_COMPLETED` | Inicia el lanzador y restaura el escudo DNS opcional tras reiniciar el dispositivo. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Opcional. Se usa solo al vincular una alarma a un evento del calendario para avisar a tiempo. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Opcional. Se usa solo cuando un perfil vincula su cuenta de Google Calendar en el dispositivo para sincronizar o añadir eventos. |

---

## Capturas de pantalla

<div align="center">

| Pantalla de inicio y resplandor ambiental | Fondos de pantalla 4K y fotos |
| :---: | :---: |
| ![Pantalla de inicio de Salsa TV Launcher con resplandor ambiental](docs/screenshots/home_screen.png) | ![Cuadrícula de fondos 4K en Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

| Reproductor IPTV integrado | Tienda de aplicaciones |
| :---: | :---: |
| ![Reproductor IPTV en Salsa TV Launcher](docs/screenshots/iptv_player.png) | ![Pantalla de la Tienda en Salsa TV Launcher](docs/screenshots/store_screen.png) |

| Portales de juegos | Descargador (Downloader) |
| :---: | :---: |
| ![Portales de juegos web en Salsa TV Launcher](docs/screenshots/gaming_portals.png) | ![Pantalla del Descargador en Salsa TV Launcher](docs/screenshots/mini_downloader.png) |

| Ajustes y accesos directos de TV | Salvapantallas ambientales |
| :---: | :---: |
| ![Pantalla de ajustes y accesos directos de TV](docs/screenshots/settings_screen.png) | ![Modos de salvapantallas ambiental](docs/screenshots/screensaver_modes.jpg) |

| Centro de noticias | Centro de deportes en vivo |
| :---: | :---: |
| ![Centro de noticias en vivo en Salsa TV Launcher](docs/screenshots/news_center.png) | ![Centro de deportes en vivo en Android TV](docs/screenshots/sports_hub.png) |

| Panel económico | Clima en vivo |
| :---: | :---: |
| ![Panel económico en Android TV](docs/screenshots/economic_dashboard.png) | ![Pantalla de clima en vivo en Android TV](docs/screenshots/weather_screen.png) |

| Búsqueda por voz y universal |
| :---: |
| ![Búsqueda universal y por voz en Salsa TV Launcher](docs/screenshots/voice_search.png) |

| Ticker de noticias inferior en vivo |
| :---: |
| ![Ticker de noticias en vivo en la parte inferior de la pantalla de inicio](docs/screenshots/home_news_ticker.png) |

| Ajustes del Modo Móvil | Lanzador en Modo Móvil |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Ajustes de Modo Móvil en Salsa TV Launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV Launcher ejecutándose en Modo Móvil en un teléfono" /> |

</div>

---

## Instalación

> **Nota sobre la plataforma**: Salsa TV Launcher se ejecuta de forma nativa en Android TV, Google TV y TV boxes con navegación mediante control remoto D-pad. También es compatible con teléfonos y tabletas Android mediante el Modo Móvil, que ofrece reordenación por arrastre táctil, orientación vertical, horizontal y automática, iconos de apps móviles sin marco y un dock inferior (vertical) o barra de acceso rápido deslizable (horizontal). Las herramientas exclusivas de TV, como Launcher Manager por ADB local y atajos de mando, son para dispositivos de TV. En teléfonos y tabletas, define el lanzador predeterminado en los ajustes de inicio estándar de Android.

### Opción 1: Descarga directa de APK

Descarga el APK más reciente en tu Android TV o dispositivo móvil:

👉 **[Descargar el APK más reciente de Salsa TV Launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Enlace corto de Downloader (código AFTVnews 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(acortador de URLs externo de Downloader)*

**Suma de comprobación SHA-256 (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Opción 2: Instalar mediante ADB

```bash
# Conéctate a la dirección IP de tu Android TV
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Instala el APK
adb install -r salsa-tv-launcher.apk
```

### Opción 3: Establecer como lanzador de inicio predeterminado

Usa la herramienta integrada Launcher Manager mediante ADB local, sin necesidad de un ordenador:

1. Abre Ajustes > Sistema y accesos directos de TV dentro de Salsa TV Launcher y selecciona Launcher Manager. En el móvil, usa Establecer/Cambiar lanzador predeterminado en los ajustes de Android.
2. Sigue el asistente de 3 pasos para TV: activa las opciones de desarrollador y la depuración USB/red, pulsa Conectar (confirma «Permitir siempre» una vez en tu TV) y luego pulsa «Set as HOME».

La aplicación muestra un aviso de seguridad antes de deshabilitar el lanzador de fábrica. Puedes restaurar el lanzador original en cualquier momento con un solo toque.

---

## Atajos del mando a distancia

| Tecla del mando | Acción |
| :--- | :--- |
| **Flechas de dirección (D-pad)** | Navegación rápida y fluida entre apps, canales y ajustes. |
| **OK / Centro de la cruceta** | Abre la aplicación seleccionada o reproduce un canal IPTV. |
| **Pulsación larga de OK** | Abre el menú de gestión de aplicaciones y canales: reordenar, bloqueo por PIN, ocultar, mover a Juegos, información de la app y desinstalar. |
| **Teclas numéricas (0–9)** | Cambio rápido de canal: salta directamente al número de canal IPTV desde Inicio, la lista de canales o el reproductor. Pulsa OK para confirmar o Atrás para corregir. |
| **Menú (☰)** | Contextual: abre Ajustes en Inicio, Ajustes IPTV en IPTV (donde INFO o GUIDE alternan la interfaz del reproductor) y Modo Ratón Virtual en portales web y juegos. |
| **Tecla de ajustes (KEYCODE_SETTINGS)** | Abre el Centro de control rápido o va directamente a Ajustes, según tu preferencia para la barra superior. |
| **Atrás (Back)** | Vuelve a la pantalla anterior o permanece en Inicio sin salir al sistema operativo. |
| **Doble pulsación (2×)** | Protección del Modo Niños: la primera pulsación en Ajustes, Menú, Perfiles, IPTV o pulsación larga de OK muestra un aviso de 2 segundos. Una segunda pulsación dentro de esos 2 segundos abre el diálogo de PIN. |

---

## Pila tecnológica

* **Lenguaje**: [Kotlin](https://kotlinlang.org/)
* **Framework de UI**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Arquitectura**: MVVM con Coroutines y StateFlow
* **Carga de imágenes**: [Coil](https://coil-kt.github.io/coil/)
* **Reproducción multimedia**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Soporte y contacto

Salsa TV Launcher es gratuito. Para soporte, preguntas o sugerencias, escribe a: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Licencia y derechos de autor

Diseñado y desarrollado por © Osama Salsa. Este repositorio aloja el APK oficial de lanzamiento, documentación multilingüe, registro de cambios, capturas de pantalla y manifiestos de actualización OTA verificados (version.json).

## Preguntas frecuentes

### ¿Cuál es la última versión de Salsa TV Launcher?
La última versión es **v6.15** (Build 90, APK compacto de `8,17 MB`) con recuperación completa de foco para mando TV, corrección de Live UI, etiquetas cortas y presentación 4K.

### ¿Cómo instalar Salsa TV Launcher con Downloader?
Abre la app Downloader en Android TV o Google TV, introduce el código **`8829018`** (o `https://aftv.news/8829018`) e instala la versión **v6.15**.

### ¿Es gratis, sin anuncios y compatible con IPTV?
Sí. Es gratis, sin anuncios propios ni rastreo, con reproductor M3U/XMLTV EPG, favoritos, cambio numérico `0–9` y **33 idiomas**.

**Palabras clave**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Lanzador Android TV, Google TV e IPTV sin anuncios — Última versión: v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Diseñado para ofrecer una experiencia de lanzador limpia, rápida y sin anuncios en todo el mundo.</sub>
</div>
