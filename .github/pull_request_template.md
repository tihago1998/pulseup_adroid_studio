<!-- La rama base debe ser dev (GitHub propone main). Solo los release/* van a main. -->

## Resumen

<!-- Qué cambia y por qué, en 2 o 3 líneas. -->

## Requisito relacionado

<!-- Historia de usuario o requisito (ver DOC-03 y la matriz DOC-08 del backend). Ejemplo: HU-07. Issue: #12 -->

## Tipo de cambio

- [ ] Funcionalidad nueva (`feat`)
- [ ] Corrección de un defecto (`fix`)
- [ ] Documentación (`docs`)
- [ ] Pruebas (`test`)
- [ ] Refactorización sin cambio de comportamiento (`refactor`)
- [ ] Integración continua o configuración (`ci`, `chore`)

## Pruebas

<!-- Qué ejecutaste y el resultado. -->

- [ ] `./gradlew testDebugUnitTest` sin fallos (número de pruebas: ___)
- [ ] Probado en emulador o teléfono (modelo y versión de Android: ___)
- [ ] Pruebas nuevas o actualizadas para el cambio

## Capturas

<!-- Antes y después si cambia la interfaz. Sin datos reales de usuarios. Escribe "No aplica" si no hay cambios visuales. -->

## Riesgos

<!-- Qué podría romperse, pantallas afectadas, cambios que dependen del backend. Escribe "Ninguno conocido" si es el caso. -->

## Checklist

- [ ] La rama sale de `dev` actualizada y el PR apunta a `dev`.
- [ ] Commits en español con Conventional Commits (ver [CONTRIBUTING.md](../CONTRIBUTING.md)).
- [ ] Respeta la arquitectura `presentation → domain → data` y la inyección en `di/`.
- [ ] Colores solo desde `ui/theme`, textos en español y botones de al menos 48 dp.
- [ ] No incluye `local.properties`, `keystore.properties`, el keystore, APK ni contraseñas.
- [ ] CHANGELOG.md actualizado en `[Unreleased]` si el cambio es visible para el usuario.
- [ ] El check de CI pasa.
