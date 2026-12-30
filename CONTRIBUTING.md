# Contribuir a ParkSpot

> **Estado del proyecto:** ParkSpot está **finalizado** en su versión `1.0.0`.
> No se aceptan nuevas funcionalidades ni se garantiza revisión de issues o
> pull requests. Para cambios propios, se recomienda hacer un fork.

## Cómo contribuir si haces un fork

1. Haz un fork del repositorio y crea una rama descriptiva:
   `feat/mi-mejora` o `fix/mi-correccion`.
2. Mantén el estilo del proyecto:
   - Kotlin oficial (`kotlin.code.style=official`).
   - MVI en presentación: `Screen`, `ViewModel`, `State`, `Intent` y `Effect`.
   - Clean Architecture por feature: `data`, `domain` y `presentation`.
   - Una clase, interfaz u objeto por archivo.
   - Componentes UI en `components` y un componente por archivo.
   - Los ViewModels dependen de casos de uso, nunca de repositorios.
3. Ejecuta las comprobaciones locales antes de abrir un pull request:

```bash
./gradlew :androidapp:assembleDebug
./gradlew :composeApp:compileKotlinIosSimulatorArm64
```

4. Describe claramente el cambio, su motivación y adjunta capturas si afecta a
   la interfaz.

## Reportar problemas

Los issues pueden quedar sin respuesta debido al estado final del proyecto. Si
encuentras una vulnerabilidad, sigue [SECURITY.md](SECURITY.md) en lugar de
abrir un issue público.
