# Changelog

Todos los cambios relevantes de ParkSpot se documentan en este archivo.

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)
y el versionado usa [Semantic Versioning](https://semver.org/lang/es/).

## [1.0.0] - 2026-12-30

Versión final del proyecto. No habrá nuevas versiones ni mantenimiento activo.

### Añadido

- App Kotlin Multiplatform para Android e iOS con onboarding, mapa, guardado de
  aparcamientos, historial y detalle de tickets.
- Mapa multiplataforma con MapLibre Compose y estilo oscuro gratuito de
  OpenFreeMap.
- Timer de aparcamiento con notificaciones nativas, avisos por hitos y deep
  links al detalle del ticket.
- Widgets adaptativos de Android (acción rápida, compacto, timer y mapa) con
  estilos Material 3 Expressive y soporte de modo claro/oscuro.
- Captura de fotos, notas, edición del tiempo límite, reutilización de
  aparcamientos anteriores y eliminación desde el historial.
- Documentación open source: README, licencia MIT, contribución, código de
  conducta, política de seguridad y changelog.

### Cambiado

- Rediseño completo con Material 3 Expressive: paleta dinámica generada desde
  `#C20000`, formas cookie, superficies tonales filled, botones pill y grupos
  de botones.
- Migración de la capa de presentación a MVI (state, intent, effect, screen,
  ViewModel y componentes separados).
- Refactorización a Clean Architecture por features con capas `data`, `domain`
  y `presentation`, casos de uso y repositorios desacoplados.
- Organización de archivos con una única declaración de tipo por archivo y
  componentes UI en carpetas `components`.
- Migración de iconos a los iconos Material de Composables.
- Estilo del mapa actualizado al tema oscuro de OpenFreeMap.

### Eliminado

- Dependencias de Mapbox y de librerías de iconos antiguas.

[1.0.0]: https://github.com/christopher-two/ParkSpot/releases/tag/v1.0.0
