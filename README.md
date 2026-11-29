# PulseUp (Android)

Aplicación móvil nativa para Android que ayuda a las personas a planificar sus rutinas de ejercicio y a cumplirlas semana a semana. Se conecta a la API de [PulseUp Backend](https://github.com/tihago1998/pulse_up_backend).

📄 Documentación de la aplicación: [docs/README.md](docs/README.md).

## Características

- Inicio de sesión y registro de usuarios.
- Roles: Usuario, Administrador y SuperAdministrador.
- Catálogo de ejercicios con fotos, filtros y recomendación personalizada según el perfil físico.
- Rutinas (plantillas y propias).
- Plan semanal con los ejercicios de cada día (agregar, editar y quitar) y avisos de la regla de 48 h que no bloquean.
- Calendario con racha y Home con la semana, "Hoy toca" y el progreso de la semana.
- Perfil físico (edad, peso, estatura y nivel).
- Edición de perfil y cambio de contraseña.
- Administración de usuarios para los roles con permisos.

## Instalación en Android

Para usar la app sin Android Studio:

1. En el celular, abre la página de [Releases del repositorio](https://github.com/tihago1998/pulseup_adroid_studio/releases) y descarga el archivo `PulseUp-v1.0.1.apk` de la última versión.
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
- Coroutines y DataStore
- Gradle (Kotlin DSL)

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

La dirección del backend no está escrita en el código. Se lee desde el archivo `local.properties` (en la raíz del proyecto), que no se sube a git, y cambia según el tipo de compilación:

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

4. El APK queda en `app/build/outputs/pulseup/PulseUp-v1.0.1.apk` (la copia de Gradle sigue en `app/build/outputs/apk/release/app-release.apk`).

Sin `keystore.properties` el build de release se detiene con un mensaje que explica qué falta; debug funciona igual que siempre.

## Estructura del proyecto

```
app/src/main/java/com/example/pulseup/
├── MainActivity.kt           # Punto de entrada de la aplicación
├── AppNavegacion.kt          # Rutas y navegación entre pantallas
├── LoginScreen.kt            # Inicio de sesión
├── RegisterScreen.kt         # Registro de usuarios
├── PerfilScreen.kt           # Paleta de colores Pu* y tarjeta de perfil de ejemplo
├── EditProfileScreen.kt      # Edición de perfil
├── ChangePasswordScreen.kt   # Cambio de contraseña
├── UserScreen.kt             # Administración de usuarios
├── data/
│   ├── ApiService.kt         # Endpoints de usuarios y perfil (Retrofit)
│   ├── Models.kt             # Modelos de usuarios y perfil
│   ├── FrasesMotivadoras.kt  # Frases del Home
│   ├── RetrofitClient.kt     # Cliente HTTP y URL del backend
│   ├── Session.kt            # Token y usuario de la sesión actual
│   ├── remote/               # EntrenamientoApi, PlanApi, PerfilFisicoApi y sus DTO
│   ├── mapper/               # DTO -> modelos del dominio
│   └── repository/           # Implementación de los repositorios
├── domain/                   # Modelos, lógica de la semana, interfaces de repositorio y Resultado (sin Android)
├── presentation/             # ViewModel + pantalla por función (home, ejercicios, rutinas, plan, perfil)
├── di/Dependencias.kt        # Arma los repositorios
└── ui/theme/                 # Colores, tema y tipografía
```

**Arquitectura:** el Home, ejercicios, rutinas, plan y perfil físico siguen
`presentation (pantalla + ViewModel) → domain (repositorio) → data (API)`.
Las pantallas antiguas (login, registro, cuenta y usuarios) se irán migrando a este esquema.

## Autores

- Santiago Varela Peña
- Sebastián Navarro López

Proyecto del programa Tecnología en Análisis y Desarrollo de Software (ADSO) del SENA, Ficha 3223873.

## Licencia

Distribuido bajo la licencia MIT. Consulta el archivo [LICENSE](LICENSE).