<div align="center">

# ParkSpot

<img src="docs/screenshots/map.webp" alt="Pantalla del mapa de ParkSpot en modo oscuro" width="250" align="right"/>

**Guarda dónde aparcaste, encuéntralo al instante y olvídate de dar vueltas.**

[![Estado](https://img.shields.io/badge/estado-finalizado%20%C2%B7%20sin%20actualizaciones-9D4336?style=for-the-badge)](#estado-del-proyecto)
[![Versión](https://img.shields.io/badge/versi%C3%B3n-1.0.0-5BD5FA?style=for-the-badge)](#descarga)
[![Licencia](https://img.shields.io/badge/licencia-MIT-FFAC9F?style=for-the-badge)](LICENSE)

[![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/christopher-two/ParkSpot/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Compose%20Multiplatform-1.13-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Material 3 Expressive](https://img.shields.io/badge/Material%203-Expressive-9D4336?style=flat-square)](https://m3.material.io/)
[![MapLibre](https://img.shields.io/badge/MapLibre-Compose-295DAA?style=flat-square)](https://maplibre.org/)


## Estado del proyecto

> **Proyecto finalizado.** ParkSpot ha completado su desarrollo con la versión
> **1.0.0**. Este repositorio es un archivo de la versión final y **no recibirá
> más actualizaciones, nuevas funcionalidades ni mantenimiento activo**.
> El código queda disponible bajo licencia MIT para consulta, estudio y forks.

</div>

## Descarga

La APK firmada de la versión final está disponible en
**[GitHub Releases](https://github.com/christopher-two/ParkSpot/releases/latest)**:

- **Archivo:** `ParkSpot-v1.0.0.apk`
- **Android mínimo:** 7.0 (API 24)
- **Firma:** compilada y firmada localmente, sin GitHub Actions

> Al instalar una APK fuera de Play Store, Android pedirá permitir la
> instalación de aplicaciones desconocidas para el navegador o gestor de
> archivos utilizado.

## Interfaz

Capturas reales de la app tomadas desde un emulador Android:

<div align="center">
<table>
  <tr>
    <td align="center"><img src="docs/screenshots/map.webp" width="220" alt="Mapa con aparcamiento activo y temporizador"/><br/><sub><b>Mapa</b> · marcador activo, clustering y timer</sub></td>
    <td align="center"><img src="docs/screenshots/save-spot.webp" width="220" alt="Hoja para guardar un aparcamiento con nota, fotos y tiempo límite"/><br/><sub><b>Guardar aparcamiento</b> · nota, fotos y tiempo límite</sub></td>
    <td align="center"><img src="docs/screenshots/history.webp" width="220" alt="Historial con búsqueda, filtros y tarjeta de aparcamiento"/><br/><sub><b>Historial</b> · búsqueda, filtros y estado</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/detail.webp" width="220" alt="Detalle de aparcamiento con cuenta atrás, ubicación y nota"/><br/><sub><b>Detalle</b> · cuenta atrás, ubicación y nota</sub></td>
    <td align="center"><img src="docs/screenshots/onboarding.webp" width="220" alt="Onboarding de bienvenida a ParkSpot"/><br/><sub><b>Onboarding</b> · bienvenida y guía inicial</sub></td>
  </tr>
</table>
</div>

ParkSpot está construido con **Material 3 Expressive** de principio a fin:

| | |
| --- | --- |
| **Paleta dinámica Expressive** | Tema generado con MaterialKolor a partir de `#C20000`, con superficies tonales cálidas, acentos coral y cian, y soporte de modo claro/oscuro. |
| **Superficies filled** | Tarjetas y secciones tonales sin bordes ni estilos outline; bordes redondeados `largeIncreased` y contenedores `surfaceContainer*`. |
| **Formas y botones** | Badges con formas cookie, botones pill con `ButtonDefaults.shapes()`, `ButtonGroup` para filtros y presets de tiempo, y `LoadingIndicator` Expressive. |
| **Mapa oscuro** | Mapa MapLibre con estilo oscuro de OpenFreeMap, clustering de aparcamientos recientes y marcadores de activos sin fondo para mayor precisión. |
| **Widgets adaptativos** | Widgets Android que cambian entre acción rápida, timer compacto, timer grande y vista de mapa, con paleta y tipografía de la app. |
| **Feedback nativo** | Animaciones Expressive, haptics visuales mediante estados filled/tonales, snackbars y estados vacíos cuidados. |

## Características

- **Guardar aparcamientos** con ubicación GPS o punto ajustado en el mapa.
- **Notas y fotos** para recordar detalles del lugar.
- **Tiempo límite** con selector de hora y notificaciones de aviso.
- **Historial** con búsqueda, filtros (todos, activos, pasados), detalle y borrado.
- **Detalle completo** con mapa de ubicación, cuenta atrás en vivo, fotos con zoom,
  edición del timer y opción de reutilizar o finalizar el aparcamiento.
- **Mapa con clustering** de aparcamientos recientes y prioridad visual para el activo.
- **Widgets Android** con contador en vivo, vista previa del mapa y accesos directos.
- **Notificaciones con deep links** que abren el ticket correspondiente.
- **100 % local**: sin cuentas, sin backend y sin compartir datos con la nube.

## Stack tecnológico

| Área | Tecnología |
| --- | --- |
| Lenguaje y UI | Kotlin Multiplatform + Compose Multiplatform |
| Diseño | Material 3 Expressive + MaterialKolor + Material Shapes |
| Arquitectura | MVI + Clean Architecture por features |
| Inyección de dependencias | Koin |
| Persistencia | Room + DataStore Preferences |
| Mapas | MapLibre Compose + OpenFreeMap |
| Iconos | Material Icons de Composables |
| Imágenes | Coil 3 |
| Notificaciones | Foreground Service y AlarmManager en Android; UNUserNotificationCenter en iOS |
| Widgets | RemoteViews + snapshot MapLibre en Android |

## Arquitectura

El proyecto está dividido por features y capas:

```text
feature/
├── car/
│   ├── data/repository/
│   ├── domain/{model,repository,usecase}/
│   └── presentation/car/{state,intent,effect,components}/
├── parking/
│   ├── data/{local/room,repository,notification,widget}/
│   ├── domain/{model,repository,service,usecase}/
│   └── presentation/detail/{state,intent,effect,components}/
├── onboarding/
│   ├── data/{local/datastore,repository}/
│   ├── domain/{repository,usecase}/
│   └── presentation/onboarding/{state,intent,effect,model,components}/
├── history/presentation/history/{state,intent,effect,components}/
└── home/presentation/home/{state,intent,effect,components}/
```

- **MVI:** cada pantalla tiene `Screen`, `ViewModel`, `State`, `Intent`, `Effect`
  y componentes separados uno por archivo.
- **Clean Architecture:** repositorios con interfaz en `domain` e implementación
  en `data`; los ViewModels solo dependen de casos de uso.
- **Core:** navegación, coordinadores, deep links, tema, formato y utilidades
  compartidas viven en `core/`.
- **Calidad:** una clase/interfaz/objeto por archivo, componentes en `components`
  y separación estricta de responsabilidades.

## Instalación y compilación local

### Requisitos

- Android Studio o Android SDK con `compileSdk 37.2`
- JDK 11+
- Para iOS: Xcode con deployment target iOS 15.5+

### Android

```bash
# APK de depuración
./gradlew :androidapp:assembleDebug

# APK de release sin firmar
./gradlew :androidapp:assembleRelease
```

La APK de release de esta versión se firmó localmente con `apksigner`; no se
utiliza ningún flujo de GitHub Actions.

### iOS

```bash
./gradlew :composeApp:compileKotlinIosSimulatorArm64
```

Después abre `iosApp/` en Xcode y ejecuta el target `iosApp`.

## Permisos Android

- Ubicación precisa/aproximada: mostrar la posición y guardar el aparcamiento.
- Cámara: añadir fotos al ticket.
- Notificaciones: avisos del tiempo límite.
- Servicio en primer plano y alarmas exactas: mantener activo el contador del
  aparcamiento.

## Documentación del repositorio

- [Licencia MIT](LICENSE)
- [Guía de contribución](CONTRIBUTING.md)
- [Código de conducta](CODE_OF_CONDUCT.md)
- [Política de seguridad](SECURITY.md)
- [Changelog](CHANGELOG.md)

## Créditos y licencias de terceros

- [Kotlin Multiplatform](https://kotlinlang.org/) y
  [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/)
- [Material 3 Expressive](https://m3.material.io/) y
  [MaterialKolor](https://github.com/jordond/materialkolor)
- [MapLibre Compose](https://github.com/maplibre/maplibre-native) y
  [OpenFreeMap](https://openfreemap.org/)
- [Koin](https://insert-koin.io/), [Room](https://developer.android.com/training/data-storage/room),
  [Coil](https://coil-kt.github.io/coil/) y [Composables Icons](https://github.com/composables/icons)

## Licencia

Distribuido bajo licencia **MIT**. Consulta [LICENSE](LICENSE) para más
detalles.

<div align="center">

**ParkSpot v1.0.0 — versión final, sin más actualizaciones.**

</div>
