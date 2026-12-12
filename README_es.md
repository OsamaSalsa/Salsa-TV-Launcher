[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | **Español** | [Português](README_pt.md) | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Pantalla de Inicio](docs/screenshots/home_es.jpg)

![Elige tu modo de experiencia - TV o Móvil](docs/screenshots/mode_selection.png)

**Un lanzador y centro multimedia moderno, personalizable, rápido y sin anuncios para Android TV y Móvil creado con Jetpack Compose.**  
*La solución todo en uno para TV y Móvil que reúne apps, IPTV en vivo, portales web y paneles de información.*

✅ **Compatible con Android 8.0+ (Android TV, Google TV, TV Box y Teléfonos/Tablets)**

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.31-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

---

</div>

## 🚀 Módulos Integrados

La mayoría de los lanzadores de Smart TV están saturados de banners promocionales, vistas previas de vídeo y filas patrocinadas. **Salsa TV Launcher** es un lanzador sin anuncios (sin publicidad generada por el propio lanzador y sin SDKs de analítica o rastreo) que reúne todo en un centro ligero:

1. **📺 IPTV integrado y Fila de Favoritos**: Reproductor multi-lista M3U / `XMLTV EPG` con favoritos en 1 clic en Inicio, zapping numérico `0–9`, recuperación de errores (`Siguiente Canal` + reintento 15s) y desbloqueo secreto **3× `OK`** en la tarjeta IPTV vacía.
2. **🎥 YouTube TV localizado**: Experiencia Leanback completa (`YouTube TV`) en Modo TV y Modo Móvil con estabilidad H.264 / `SurfaceView`, superposición flotante transparente **D-Pad + Atrás** en móvil (se oculta al reproducir y deja libre el 15% inferior para Skip Ad) y nombres traducidos en los 21 idiomas.
3. **📥 Downloader**: Descargador rápido de APK y archivos en 21 idiomas (p. ej. **Descargador**) con instalación en 1 clic y guardado en `Downloads`.
4. **🛒 Tienda en vivo (`Store`)**: Catálogo en línea dinámico (sin listas estáticas integradas) con **Navegadores Web**, **Redes Sociales**, reproductores y utilidades en 9 categorías.
5. **🕹️ 4 Portales de Juegos Instantáneos**: Juegos HTML5 con ratón virtual en **CrazyGames**, **Poki**, **Playhop** y **EasyGames** (`easy-games.io`), además de marcadores web (**TechnoBaldy**, **YouTube Kids TV**, **Google**, sitios propios) con iconos HD automáticos y teclado IME automático en campos de entrada.
6. **🛡️ Escudo AdGuard DNS del Sistema**: Filtro DNS VPN local para **Bloqueo de Anuncios y Rastreadores** o **Modo Familiar con PIN** *(los sitios externos, YouTube o portales de juegos pueden mostrar sus propios anuncios de terceros)*.
7. **🎙️ Búsqueda por Voz Universal (`🎤`)**: Busca simultáneamente en apps, canales IPTV, Tienda y búsquedas web/YouTube en los 21 idiomas con tolerancia a errores ortográficos.

---

## 🆕 Novedades (Últimas Versiones)

### Versión 5.30
* 🎥 **YouTube TV en Modo Móvil y D-Pad flotante inteligente**: YouTube abre ahora la interfaz **YouTube TV** también en Modo Móvil con un control flotante transparente **D-Pad + Atrás** abajo a la derecha que se oculta automáticamente al iniciar un vídeo o anuncio, reaparece 10 segundos al tocar la parte superior y mantiene despejado el 15% inferior para pulsar **Omitir anuncio (Skip Ad)** sin bloqueos.
* 🛡️ **Selector de Fotos sin permisos y APK Compacto (5,19 MB)**: Se eliminaron los permisos amplios `READ_MEDIA_*` sustituyéndolos por **Photo Picker** y **SAF** de Android sin permisos, se corrigió el reflejo de flechas RTL y se compiló una versión compacta limpia de 5,19 MB.

### Versión 5.27
* 📱 **Iconos móviles uniformes y Tarjetas Info 2×2 en vertical**: En Modo Móvil, todos los iconos se muestran como iconos móviles cuadrados sin banners rectangulares de TV, mientras que las tarjetas de información en vertical muestran las primeras 4 tarjetas en 2 filas sin solaparse con los iconos y sin resumen superior al reducirse el reloj.
* 🎛️ **Ventana única en Ajustes Live verticales y mejoras en Centro de Control**: En modo vertical, abrir una ventana secundaria en Ajustes Live oculta automáticamente la ventana principal, además de organizar verticalmente el panel Bluetooth y resaltar correctamente la pestaña activa en Ajustes.

### Versión 5.26
* 📱 **Dock inferior persistente en vertical móvil**: En orientación vertical, el Dock de Acceso Rápido se convierte en una barra horizontal fija en la parte inferior sobre los márgenes del sistema, con reordenación táctil manteniendo pulsado.
* 📐 **Pantallas verticales adaptativas y Ajustes Móviles**: Diseño vertical completo en **Ajustes** (barra inferior), **Clima**, **Economía**, **Deportes** y **Noticias**; **Apps por fila** se trasladó a **Ajustes Móviles**.

> 📜 Consulta el historial completo desde la **v3.1 hasta la v5.30** en **[CHANGELOG.md](CHANGELOG.md)** y en **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Pantalla de Inicio, Personalización y Modo Móvil

* **Inicio Limpio (Clean Home Screen)**: Arranca con una cuadrícula inferior limpia sin botón Editar molesto (reordena con **Pulsación Larga `OK`** en TV o **arrastrando** en Modo Móvil), cursor discreto y reloj que se contrae al desplazarse `240dp`.
* **Diseño 100% Plano sin Sombras**: Bordes y resaltados de enfoque nítidos en cada pantalla, tarjeta, diálogo y botón.
* **Diseño, Cristal y Color**: Configura iconos superiores (**Centro de Control**, **Ajustes Directos**, o **Ambos**), etiquetas de barra (ocultas por defecto), **Posición inicial de apps** (6 niveles, defecto `450`), **3–7 iconos por fila**, opacidad (10%–100%), **Material You**, **8 colores por perfil** y **HUD Live UI**.
* **Reloj, Fecha y Saludos en 21 Idiomas**: Tipografía completa (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), formatos `12h/24h` con segundos y 3 tamaños, 9 formatos de fecha y saludos personalizados.
* **Modo Móvil y Dock de Acceso Rápido**: Pensado para teléfonos y tablets Android — dock lateral en horizontal (barra fija inferior en vertical), apps de teléfono sin marco y reordenación táctil.

---

## ⚡ Rendimiento e Ingeniería Ligera

* **Precarga Paralela de Iconos**: Decodificación simultánea de paquetes, iconos y banners en múltiples núcleos CPU al iniciar.
* **Transiciones GPU a 60fps**: Animaciones `graphicsLayer` de 110ms y gradientes radiales ligeros para desplazarse con fluidez incluso en TV Box básicos.
* **APK Compacto (~5,2 MB)**: Optimización R8 y banners WebP sin bibliotecas publicitarias ni telemetría.

---

## 🌙 Protector de Pantalla Inteligente y Reposo

* **Entrega al Sistema (`Desactivado`)**: Libera `FLAG_KEEP_SCREEN_ON` para permitir el protector de pantalla del sistema Android TV.
* **Reposo Ambiental Integrado (`Activado`)**: Tiempo por defecto de **10 minutos** (`2`, `5`, `10`, `15`, `30` min) con **Vista Previa en Vivo** y 5 modos:
  * **Modo Reloj (8 Temas)**: Clásico Minimalista, **Aurora Esmeralda con Reflejo** (reflejo vertical alineado en vivo + clima), **Anillos Tech** (RAM/Almacenamiento/CPU), **Cronógrafo Oro Real** (agujas fluidas, subesferas y marca de corona) más **4 relojes Kawaii Infantiles**.
  * **Fondos 4K e Info**: Degradado angular de 45° con fondos 4K o Aurora dinámica (9 paletas), reloj, fecha y saludo.
  * **Vídeo Cinemático y USB Local (`m.youtube.com` / `Media3`)**: 5 escenas predeterminadas, URL/ID de YouTube con títulos oficiales traducidos o vídeos locales/USB vía SAF.
  * **Presentación de Fotos (`Slideshow`)**: Carpetas locales/USB, fotos elegidas o colecciones 4K con **Ken Burns / Zoom Suave / Estático**, 6 transiciones, 7 partículas atmosféricas (Nieve, Luciérnagas, Lluvia, Hojas de otoño, Sakura, Estrellas, Bokeh), música/MP3 y atenuación nocturna.
  * **Paneles de Información y Texto Broadcast (12 Temas)**: Rotación automática Clima / Noticias / Economía / Deportes, o 12 temas de texto animados con **Lectura de Voz (TTS)** y música tranquila.

---

## 🔒 Perfiles, Modo Niños, Privacidad y Herramientas

* **Perfiles Multiusuario Aislados**: Preferencias independientes por perfil (color de acento, fondo, protector, idioma, listas/favoritos IPTV, ciudad/unidad de clima, favoritos deportivos y permisos **Abierto / Bloqueado por PIN / Oculto** para **Apps, Juegos, Web, IPTV, Ajustes y Live UI**).
* **Modo Niños con PIN Obligatorio (`4 Temas`)**: **Unicornio Arcoíris**, **Jardín Mágico**, **Explorador Espacial** y **Selva Dino** (`1920×1080` en GitHub), protección **Doble toque (`2×`)**, efectos de sonido y **DNS Protección Familiar** bloqueado.
* **PINs Cifrados y `Master PIN` Admin**: Sin PIN predeterminado (`1234` eliminado); doble entrada al crear, bloqueo opcional de acceso al perfil, copia de seguridad JSON cifrada y **`Master PIN` del perfil `Main`**.
* **Gestor de Almacenamiento y 10 Accesos Rápidos**: Ordena apps por tamaño (`MB`) con desinstalación directa, más Wi-Fi, Ethernet, Pantalla, Sonido, Fecha/Hora, Opciones de desarrollador, Ajustes del sistema, Info de app y **Launcher Manager (ADB local)**.

> ⚠️ **Nota importante sobre el Modo Niños / Protección Familiar**: Salir de la Protección Familiar dentro del lanzador está protegido con tu PIN de 4 dígitos. Sin embargo, **un lanzador por sí solo no puede impedir que un niño salga a través de otra app instalada o del botón `Inicio` (`Home`) del sistema**, a menos que **Salsa TV Launcher** esté configurado como **App de Inicio Predeterminada** y también bloquees los **Ajustes del Sistema** (y otros lanzadores/navegadores) con el PIN.

---

## 🌐 4 Paneles en Vivo Integrados

Accesibles desde la Barra Superior o el Protector de Paneles:
* **🌤️ Clima en Vivo**: Pantalla progresiva de 3 etapas (escenas animadas, pronóstico de 7 días, detalles por hora), búsqueda de ciudad y detección GPS (`°C` / `°F`).
* **📰 Centro de Noticias**: Tarjetas editoriales a pantalla completa en 5 secciones y 21 idiomas con **Lectura de Voz (TTS)**.
* **💹 Panel Económico**: Índices bursátiles, divisas e indicadores financieros en directo.
* **🏆 Centro Deportivo 9 Deportes (365Scores)**: Marcadores en vivo, probabilidades, clasificaciones, líderes, noticias y fondos animados para **9 deportes principales**: **Fútbol**, **Baloncesto**, **Tenis**, **Balonmano**, **Voleibol**, **Fútbol Americano**, **Hockey sobre hielo**, **Béisbol** y **Rugby**.

---

## 🛡️ Seguridad y Transparencia de Permisos

Salsa TV Launcher **no incluye SDKs de analítica ni rastreo** y prioriza la privacidad en el dispositivo:
* **HTTPS por defecto (`network_security_config.xml`)**: Tráfico HTTP sin cifrar deshabilitado globalmente (`cleartextTrafficPermitted="false"`), salvo excepciones acotadas para servicios heredados.
* **WebView Safe Browsing**: Google Safe Browsing activo en todas las WebViews (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Actualizaciones OTA Verificadas**: `AppUpdateManager` valida **hash SHA-256** (`version.json`), **nombre del paquete** y **certificado de firma APK** antes de instalar.
* **Sin permisos amplios de almacenamiento/medios (`Sin MANAGE_EXTERNAL_STORAGE`, `Sin READ_MEDIA_*`)**: Emplea el **Photo Picker** y los selectores **SAF** de Android sin permisos, junto con descargas en el espacio de la app (reflejadas en `Downloads` vía `MediaStore` en Android 10+).

| Permiso | Para qué se necesita |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Reproducción IPTV, paneles Clima/Noticias/Economía/Deportes, catálogo Store y actualizaciones GitHub OTA. |
| `ACCESS_COARSE_LOCATION` | Ubicación aproximada opcional (nivel ciudad, sin GPS preciso) para widget y panel del Clima. |
| `RECORD_AUDIO` | Opcional; se usa exclusivamente al abrir la **Búsqueda por Voz (`🎤`)**. |
| `REQUEST_INSTALL_PACKAGES` | Solo cuando decides instalar un APK vía **Downloader**, **Store** o **Actualizador OTA**. |
| `REQUEST_DELETE_PACKAGES` | Solo cuando eliges **Desinstalar** en el **Gestor de Almacenamiento**. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Solo cuando activas el **Escudo AdGuard DNS / Protección Familiar** para filtrar DNS localmente. |
| `RECEIVE_BOOT_COMPLETED` | Inicia el lanzador y restaura el escudo DNS opcional al encender el dispositivo. |

---

## 📱 Capturas de Pantalla

<div align="center">

| Pantalla de Inicio y Brillo | Fondos 4K y Fotos Propias |
| :---: | :---: |
| ![Pantalla de Inicio](docs/screenshots/home_screen.png) | ![Fondos](docs/screenshots/wallpaper_grid.png) |

| Reproductor IPTV Integrado | Tienda (`Store`) |
| :---: | :---: |
| ![Reproductor IPTV](docs/screenshots/iptv_player.png) | ![Tienda](docs/screenshots/store_screen.png) |

| Portales de Juegos | Downloader |
| :---: | :---: |
| ![Portales de Juegos](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Ajustes y Accesos TV | Protectores Ambientales |
| :---: | :---: |
| ![Ajustes y Accesos TV](docs/screenshots/settings_screen.png) | ![Protectores Ambientales](docs/screenshots/screensaver_modes.jpg) |

| Centro de Noticias | Centro Deportivo |
| :---: | :---: |
| ![Centro de Noticias](docs/screenshots/news_center.png) | ![Centro Deportivo](docs/screenshots/sports_hub.png) |

| Panel Económico | Clima en Vivo |
| :---: | :---: |
| ![Panel Económico](docs/screenshots/economic_dashboard.png) | ![Clima en Vivo](docs/screenshots/weather_screen.png) |

| Búsqueda Universal y por Voz |
| :---: |
| ![Búsqueda Universal y por Voz](docs/screenshots/voice_search.png) |

| Elige tu modo de experiencia (TV / Móvil) |
| :---: |
| ![Elige tu modo de experiencia (TV / Móvil)](docs/screenshots/mode_selection.png) |

| Ajustes Modo Móvil | Lanzador en Modo Móvil |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Ajustes Modo Móvil" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Lanzador en Modo Móvil" /> |

</div>

---

## 📥 Descarga e Instalación del APK

> ℹ️ **Nota de Plataforma**: Salsa TV Launcher funciona de forma nativa en **Android TV, Google TV y TV Box** (control remoto D-Pad) y es compatible con **teléfonos y tablets Android** mediante su **Modo Móvil** integrado (arrastrar y soltar táctil, orientación Vertical/Horizontal/Auto, iconos móviles sin marco y Dock inferior fijo en vertical o lateral en horizontal). Herramientas de TV como `Launcher Manager` por ADB local y atajos de mando están pensadas para televisores; en teléfonos el lanzador predeterminado se configura desde los ajustes de Inicio de Android.

### Opción 1: Descarga directa del APK
Descarga el último APK compilado directamente en tu Android TV o móvil:

👉 **[Descargar Último APK de Salsa TV Launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Enlace corto externo Downloader (Código AFTVnews `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(acortador externo de terceros)*

### Opción 2: Instalación por ADB
```bash
# Conecta con la IP de tu Android TV
adb connect <DIRECCION_IP_TV>:5555

# Instala el APK
adb install -r salsa-tv-launcher.apk
```

### Opción 3: Establecer como Inicio Predeterminado (`Launcher Manager` vía ADB local)
1. Abre **Ajustes > Sistema y Accesos TV** y elige **Launcher Manager** (o usa los ajustes de Inicio de Android en teléfonos).
2. Sigue el asistente de 3 pasos: activa **Opciones de desarrollador y Depuración de red**, pulsa **Conectar** y **Establecer como HOME**, con aviso de seguridad y restauración en 1 clic.

---

## 🎮 Atajos del Mando a Distancia

| Tecla | Acción |
| :--- | :--- |
| **Flechas (D-Pad)** | Navegación fluida por apps, canales y ajustes. |
| **OK / Centro** | Abre la app o reproduce el canal IPTV seleccionado. |
| **Pulsación Larga OK** | Menú de gestión (Reordenar, Bloqueo PIN, Ocultar, Juegos, Info/Desinstalar). |
| **Teclas Numéricas (`0–9`)** | **Zapping Rápido**: escribe el número de canal en Inicio, Lista IPTV o Reproductor (`OK` confirma, `Atrás` edita). |
| **Menú (`☰` Tres Rayas)** | Contextual: abre **Ajustes** en Inicio, **Ajustes IPTV** en IPTV (`INFO`/`GUIDE` muestra OSD) y **Ratón Virtual** en Web y Juegos. |
| **Voz / Asistente (`🎤`)** | Abre la Búsqueda por Voz universal. |
| **Botón Ajustes** | Abre el Centro de Control o Ajustes según tu preferencia. |
| **Botón Atrás** | Vuelve atrás o permanece en Inicio de forma segura sin salir al sistema. |
| **Doble Toque (`Double-tap • 2×`)** | **Protección Modo Niños**: el 1er toque en Ajustes, Menú (`☰`), Perfiles, IPTV o `OK` largo muestra un aviso de 2s; el 2º abre el PIN. |

---

## 🛠️ Stack Tecnológico

* **Lenguaje**: [Kotlin](https://kotlinlang.org/)
* **Framework UI**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Arquitectura**: MVVM + Coroutines & StateFlow
* **Imágenes**: [Coil](https://coil-kt.github.io/coil/)
* **Reproducción**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Soporte y Contacto

Salsa TV Launcher es una herramienta gratuita y útil. Para soporte, dudas o sugerencias, contáctanos en 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Licencia y Derechos de Autor

Diseñado y desarrollado por **© Osama Salsa**.  
Este repositorio aloja el APK oficial compilado, documentación multilingüe, registro de cambios, capturas de pantalla y manifiestos OTA verificados (`version.json`).

<div align="center">
  <sub>Hecho con ❤️ para una experiencia de lanzador limpia, rápida y sin anuncios en todo el mundo.</sub>
</div>
