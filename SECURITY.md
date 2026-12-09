# Política de seguridad

## Versiones con soporte

| Versión | Soporte |
|---|---|
| 1.1.x | Sí |
| Anteriores a 1.1 | No |

Las correcciones de seguridad se publican como una nueva versión 1.1.x en [Releases](https://github.com/tihago1998/pulseup_adroid_studio/releases). Instala siempre la última.

## Cómo reportar una vulnerabilidad

No abras un issue público. Usa el reporte privado de GitHub:

1. Entra a la pestaña **Security** de este repositorio.
2. Pulsa **Report a vulnerability**.
3. Describe el problema, los pasos para reproducirlo, la pantalla o función afectada, la versión de la app y de Android, y el impacto que esperas.

No incluyas tokens, contraseñas ni datos reales de usuarios en el reporte.

Si la vulnerabilidad está en la API (el servidor), repórtala en el repositorio del [backend](https://github.com/tihago1998/pulse_up_backend), que tiene su propia política de seguridad.

## Medidas de la app

- Solo HTTPS en el APK de release; `http` solo se permite en debug para el backend local.
- La sesión (token) se guarda solo en memoria y no se escribe en el teléfono.
- Copia de seguridad desactivada (`android:allowBackup="false"`).
- El log de peticiones existe solo en debug y no escribe contraseñas ni el token.
- El APK de release se firma con un keystore que no está en el repositorio.
