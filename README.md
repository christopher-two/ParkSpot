# CarLocate (ParkSpot)

CarLocate es una app Kotlin Multiplatform para guardar la ubicacion de tu auto estacionado, consultar historial de lugares guardados y abrir el detalle de cada ticket.

## Que hace el proyecto

- Onboarding inicial para configurar el flujo de uso.
- Seleccion y guardado de ubicaciones de estacionamiento.
- Historial de lugares guardados con pantalla de detalle.
- Mapa multiplataforma con MapLibre Compose (Android e iOS) usando el estilo gratuito Liberty de OpenFreeMap.
- Timer de ticket de parking con notificaciones.

## Timer y notificaciones de parking

### Flujo funcional

1. El usuario crea un spot desde la pantalla de mapa (`Car`) y puede definir `parkUntil`.
2. Si hay `parkUntil`, se solicita permiso de notificaciones en Android (`POST_NOTIFICATIONS`).
3. Al guardar, se inicia un timer nativo sin depender de abrir `ParkingDetail`.
4. El timer sigue activo con `Foreground Service` mientras haya tiempo restante.

### Android

- Implementacion nativa en `composeApp/src/androidMain/.../ParkingForegroundService.kt`.
- Notificacion persistente con cronometro (`setUsesChronometer(true)`).
- Deep link al ticket al tocar la notificacion.
- Avisos adicionales automaticos con lenguaje claro:
  - Cuando queda la mitad del tiempo: muestra el tiempo real restante (por ejemplo, "Aún te quedan 15 minutos").
  - Cuando queda poco tiempo: avisa con el tiempo real restante (por ejemplo, "Tu aparcamiento termina en 3 minutos").
  - Al finalizar: "Tu tiempo de aparcamiento ha terminado. Toca para ver los detalles.".
- El servicio queda desacoplado de la pantalla de detalle para que el timer continue fuera de UI.

### iOS

- Implementacion en `composeApp/src/iosMain/.../ParkingNotificationService.ios.kt`.
- Usa `UNUserNotificationCenter` para programar avisos locales con el mismo lenguaje claro y un aviso final; tocarlo abre el detalle del aparcamiento.
- No replica aun la experiencia foreground en vivo de Android.

## Stack tecnico

- Kotlin Multiplatform + Compose Multiplatform.
- Inyeccion de dependencias con Koin.
- Persistencia local con Room y DataStore.
- Networking con Ktor.
- Mapa multiplataforma con MapLibre Compose (`org.maplibre.compose:maplibre-compose`) y OpenFreeMap.

## Estructura del workspace

- `composeApp/`: logica compartida y features (`data`, `domain`, `presentation`).
- `androidapp/`: app Android (entry point y configuracion Android).
- `iosApp/`: app iOS (entry point en Xcode).

## Arquitectura (alto nivel)

El proyecto esta organizado por feature y capas:

- `feature/*/data`: repositorios e implementaciones de fuentes de datos.
- `feature/*/domain`: modelos y casos de uso.
- `feature/*/presentation`: `ViewModel` y UI en Compose.
- Modulos DI centralizados en `composeApp/src/commonMain/kotlin/org/christophertwo/car/di/FeaturesModules.kt`.

## Mapa con MapLibre

La app usa `MapLibre Compose` en código compartido para Android e iOS. No requiere token ni API key: el mapa carga el estilo gratuito Liberty de OpenFreeMap (`https://tiles.openfreemap.org/styles/liberty`) definido en `composeApp/src/commonMain/kotlin/org/christophertwo/car/core/common/MapConfig.kt`.

- Android requiere `compileSdk 37.2` o superior.
- iOS requiere un deployment target de iOS 15.5 o superior.

## Widget de inicio (Android)

`ParkSpotWidgetProvider` es un único widget adaptable con variantes según el tamaño y el estado:

- **Sin aparcamiento activo (acción rápida):** pulsa y ParkSpot se abre directamente para seleccionar el punto donde aparcaste.
- **Compacto (2×1):** muestra el aparcamiento activo y el contador.
- **Mediano (2×2):** añade la nota o la fecha de guardado y el botón para abrir el detalle.
- **Grande (4×2 o mayor):** muestra una vista previa del mapa generada con MapLibre (marcador del coche y, si está disponible, tu última ubicación), la distancia aproximada y botones para abrir el mapa interactivo o el detalle.

Limitaciones propias de los widgets de Android: el mapa del widget es una vista previa estática (no se puede hacer zoom ni arrastrar dentro del widget) y la ubicación del usuario solo se actualiza cuando la app sincroniza el estado; para navegar se abre el mapa interactivo de la app.

## Permisos Android relevantes

Declarados en `androidapp/src/main/AndroidManifest.xml`:

- `android.permission.POST_NOTIFICATIONS`
- `android.permission.FOREGROUND_SERVICE`
- `android.permission.FOREGROUND_SERVICE_SPECIAL_USE`
- Permisos de ubicacion y camara para funcionalidades del mapa/captura.

## Ejecutar en Android

```bash
./gradlew :androidapp:assembleDebug
```

## Ejecutar en iOS

Abre `iosApp/` en Xcode y ejecuta el target `iosApp`.

## Notas

- `local.properties` no debe versionarse.
- Si el usuario deniega notificaciones en Android, el timer visual en app funciona pero las notificaciones pueden no mostrarse.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html).
