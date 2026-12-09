# PulseUp (Android)

[![CI](https://github.com/tihago1998/pulseup_adroid_studio/actions/workflows/ci.yml/badge.svg?branch=dev)](https://github.com/tihago1998/pulseup_adroid_studio/actions/workflows/ci.yml)
[![Versión](https://img.shields.io/badge/versi%C3%B3n-1.1.0-blue)](https://github.com/tihago1998/pulseup_adroid_studio/releases/tag/v1.1.0)

Aplicación móvil nativa para Android que ayuda a las personas a planificar sus rutinas de ejercicio y a cumplirlas semana a semana. Se conecta a la API de [PulseUp Backend](https://github.com/tihago1998/pulse_up_backend).

📄 Documentación de la aplicación: [docs/README.md](docs/README.md).

📚 Documentación del proyecto (en el repositorio del backend): [pulse_up_backend/docs](https://github.com/tihago1998/pulse_up_backend/tree/dev/docs). Para esta app interesan sobre todo:

- **DOC-05** Plan de calidad y pruebas.
- **DOC-08** Matriz de trazabilidad.
- **DOC-09** Informe de cierre.
- **DOC-10** Declaración de uso de IA.

Versión actual: **1.1.0** ([notas de la versión](https://github.com/tihago1998/pulseup_adroid_studio/releases/tag/v1.1.0) · [todas las versiones](https://github.com/tihago1998/pulseup_adroid_studio/releases) · [CHANGELOG](CHANGELOG.md)).

## Características

- Inicio de sesión y registro de usuarios.
- Roles: Usuario, Administrador y SuperAdministrador.
- Catálogo de ejercicios con fotos, búsqueda, filtros, créditos de las fotos y recomendación personalizada según el perfil físico.
- Calorías aproximadas del entrenamiento (≈ kcal) por ejercicio y por día del plan, estimadas por el servidor con el perfil físico; sin perfil, la app pide completarlo.
- Rutinas (plantillas del sistema y propias).
- Plan semanal con los ejercicios de cada día (agregar, editar y quitar) y avisos de la regla de 48 h que no bloquean.
- Calendario con racha y Home con la semana, "Hoy toca", el progreso de la semana y una frase del día.
- Perfil físico (fecha de nacimiento, sexo opcional, peso, estatura y nivel).
- Bienestar, que funciona dentro de la app sin servidor:
  - Sueño: calculadora de la hora de acostarse según la hora de despertar (ciclos de 90 min) y "Dormir ahora".
  - Dormir mejor: consejos para dormir en tarjetas desplegables.
  - Videos y enlaces: canales de YouTube de Calistenia, Gimnasio y En casa.
- Edición de perfil y cambio de contraseña.
- Administración de usuarios (Administrador y SuperAdministrador): resumen por rol y confirmación antes de eliminar o cambiar un rol.

## Instalación en Android

Para usar la app sin Android Studio:

1. En el celular, abre la página de [Releases del repositorio](https://github.com/tihago1998/pulseup_adroid_studio/releases) y descarga el archivo `PulseUp-v1.1.0.apk` de la última versión.
2. Abre el archivo descargado. Si Android lo pide, permite **instalar apps de esta fuente** (el navegador o el gestor de archivos con el que lo abriste) y vuelve atrás.
3. Pulsa **Instalar** y luego **Abrir**. La app aparece como **PulseUp**.

Requisitos:

- Android 7.0 o superior (API 24).
- Conexión a internet.

> El servidor (https://santiago98.pythonanywhere.com) es de demostración: la primera petición puede tardar unos segundos en responder y puede estar fuera de servicio en algunos momentos.

## Tecnologías

- Kotlin y Jetpack Compose (Material 3)
- Navigation Compose
- Retrofit, Gson y OkHttp (cliente HTTP)
- Coil (carga de imágenes)
- Coroutines
- SharedPreferences (solo la hora de despertar de Sueño, guardada en el teléfono)
- JUnit 4 y kotlinx-coroutines-test (pruebas unitarias)
- Gradle (Kotlin DSL) y GitHub Actions (integración continua)

## Requisitos

- Android Studio actualizado.
- Android 7.0 o superior (API 24+).
- El backend de PulseUp en ejecución (ver su README).
- Celular y computador en la misma red Wi-Fi, o el emulador de Android Studio.

## Instalación y ejecución

1. Clona el repositorio:

```bash
   git clone https://github.com/tihago1998/pulseup_adroid_studio.git
```

2. Ábrelo con Android Studio y espera a que termine la sincronización de Gradle.
3. Configura la URL del backend (ver la sección siguiente).
4. Arranca el backend y pulsa **Run** en Android Studio.

## Configuración de la URL del backend

La dirección del backend no está escrita en el código. Se lee desde el archivo `local.properties` (en la raíz del proyecto), que no se sube a git, y cambia según el tipo de compilación. El repositorio trae [local.properties.example](local.properties.example) con las dos claves y valores de ejemplo: copia esas líneas en tu `local.properties` (Android Studio ya lo crea con `sdk.dir`; no lo reemplaces) y pon tus valores.

```properties
# Debug (Run en Android Studio): el backend local
pulseup.baseUrl=http://192.168.X.X:5050
# Release (APK para usuarios), opcional: si falta se usa https://santiago98.pythonanywhere.com
pulseup.baseUrl.release=https://santiago98.pythonanywhere.com
```

- Reemplaza `192.168.X.X` por la IP de tu computador en la red local. El backend la imprime al arrancar con `python app.py`.
- La `/` del final se agrega sola si falta.
- Si `pulseup.baseUrl` no existe, debug usa `http://192.168.0.187:5050/`.
- Solo debug permite `http`; el release solo usa `https` y no se compila con una URL `http`.
- Si cambias de red Wi-Fi, actualiza la IP, pulsa **Sync Now** y vuelve a ejecutar.

## Generar el APK (desarrolladores)

El APK de release se firma con un keystore propio que **no** está en el repositorio.

1. Crea el keystore una sola vez y guárdalo fuera del repositorio, con una copia de seguridad.
2. Crea `keystore.properties` en la raíz del proyecto (está en `.gitignore`):

   ```properties
   storeFile=C:/ruta/fuera/del/repo/pulseup-release.jks
   storePassword=...
   keyAlias=pulseup
   keyPassword=...
   ```

3. Ejecuta:

   ```bash
   ./gradlew assembleRelease
   ```

4. El APK queda en `app/build/outputs/pulseup/PulseUp-v1.1.0.apk` (la copia de Gradle sigue en `app/build/outputs/apk/release/app-release.apk`).

Sin `keystore.properties` el build de release se detiene con un mensaje que explica qué falta; debug funciona igual que siempre.

## Pruebas

Las pruebas unitarias están en `app/src/test` (lógica del dominio, mapeadores, repositorios y ViewModels; no necesitan emulador ni servidor):

```bash
./gradlew testDebugUnitTest
```

Resultado actual: **284 pruebas en 32 clases, 0 fallos**. El reporte queda en `app/build/reports/tests/testDebugUnitTest/index.html`.

## Integración continua

El workflow [.github/workflows/ci.yml](.github/workflows/ci.yml) se ejecuta en GitHub Actions en cada pull request y en cada push a `dev` o `main`:

1. Instala Java 21 (Temurin) y acepta las licencias del SDK de Android preinstalado en el runner.
2. Ejecuta las pruebas unitarias (`./gradlew testDebugUnitTest`).
3. Compila el APK de depuración (`./gradlew assembleDebug`).
4. Guarda el reporte de pruebas como artefacto `reporte-pruebas`, aunque algo falle.

El distintivo **CI** del inicio muestra el estado de la rama `dev`. El APK de release no se compila en CI, porque necesita el keystore, que no está en el repositorio.

## Estructura del proyecto

```
app/src/main/java/com/example/pulseup/
├── MainActivity.kt           # Punto de entrada de la aplicación
├── AppNavegacion.kt          # Rutas y navegación entre pantallas
├── LoginScreen.kt            # Inicio de sesión            ┐
├── RegisterScreen.kt         # Registro de usuarios        │ Pantallas antiguas:
├── ChangePasswordScreen.kt   # Cambio de contraseña        │ llaman a Retrofit
├── EditProfileScreen.kt      # Edición de perfil           │ directamente
├── UserScreen.kt             # Usuarios del sistema        ┘
├── data/
│   ├── ApiService.kt         # Endpoints de usuarios y cuenta (Retrofit)
│   ├── Models.kt             # Modelos de usuarios y cuenta
│   ├── RetrofitClient.kt     # Cliente HTTP y URL del backend
│   ├── Session.kt            # Token y usuario de la sesión actual (solo en memoria)
│   ├── FrasesMotivadoras.kt  # Frases motivadoras
│   ├── remote/               # EntrenamientoApi, PlanApi, PerfilFisicoApi y sus DTO (dto/)
│   ├── mapper/               # DTO -> modelos del dominio y mensajes de error
│   ├── local/                # Preferencias de Sueño en el teléfono
│   └── repository/           # Implementación de los repositorios y llamadas seguras
├── domain/
│   ├── Resultado.kt          # Éxito o fallo de una operación
│   ├── model/                # Modelos y lógica pura (semana, sueño, bienestar, validaciones...)
│   └── repository/           # Interfaces de los repositorios
├── presentation/             # Pantalla + ViewModel por función
│   ├── home/                 # Home, barra inferior y menú de perfil
│   ├── ejercicios/           # Catálogo, detalle, recomendación y créditos de fotos
│   ├── rutinas/              # Lista, detalle y creación de rutinas
│   ├── plan/                 # Plan semanal, plan del día, calendario y calorías
│   ├── perfil/               # Perfil físico
│   ├── bienestar/            # Bienestar: Sueño, Dormir mejor y Videos y enlaces
│   ├── usuarios/             # Textos de Usuarios del sistema
│   ├── componentes/          # Componentes comunes (campos de contraseña, imágenes...)
│   └── ViewModelFabrica.kt   # Crea los ViewModel con sus dependencias
├── di/Dependencias.kt        # Arma los repositorios
└── ui/theme/                 # Colores, tema y tipografía
```

Las pruebas siguen la misma estructura en `app/src/test/java/com/example/pulseup/` (`data/`, `domain/` y `presentation/`).

**Arquitectura:** las pantallas nuevas (Home, ejercicios, rutinas, plan, calendario, perfil físico y Bienestar) siguen
`presentation (pantalla + ViewModel) → domain (repositorio) → data (API o almacenamiento local)`.

**Limitación conocida:** las 5 pantallas antiguas (inicio de sesión, registro, cambio de contraseña, edición de perfil y usuarios) todavía llaman a Retrofit directamente (`RetrofitClient` y `ApiService`), sin ViewModel ni repositorio. Se migrarán al mismo esquema.

## Autores

- Santiago Varela Peña — líder y desarrollador

Colaboración inicial de Sebastián Navarro López (se retiró del equipo en noviembre de 2026).

Proyecto del programa Tecnología en Análisis y Desarrollo de Software (ADSO) del SENA, Ficha 3223873.

## Licencia

Distribuido bajo la licencia MIT. Consulta el archivo [LICENSE](LICENSE).