# Changelog

Todos los cambios importantes de este proyecto se documentan en este archivo.

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el proyecto usa [Versionado Semántico](https://semver.org/lang/es/).
## [Unreleased]

### Added

- Integración continua con GitHub Actions (`.github/workflows/ci.yml`): en cada pull request y en cada push a `dev` o `main` instala Java 21, acepta las licencias del SDK de Android preinstalado en el runner, ejecuta las pruebas unitarias (`testDebugUnitTest`), compila el APK de depuración (`assembleDebug`) y guarda el reporte de pruebas como artefacto `reporte-pruebas`.
- Plantillas de pull request y de issues (historia de usuario, defecto y tarea técnica) y política de seguridad (`SECURITY.md`) con reporte privado en GitHub.
- `local.properties.example` con las claves `pulseup.baseUrl` y `pulseup.baseUrl.release`.

### Changed

- README: secciones de pruebas e integración continua, distintivo de CI, Bienestar y calorías en las características, estructura del proyecto actual, enlaces a la documentación del backend y autores.

## [1.1.0] - 2026-11-29

### Added

- Pestaña "Bienestar" en la barra inferior (entre Ejercicios y Perfil) con tres módulos que funcionan dentro de la app, sin servidor: "Sueño", "Dormir mejor" y "Videos y enlaces", y el aviso de que el contenido es informativo.
- "Sueño": calculadora de la hora de acostarse según la hora de despertar (despertar − ciclos × 90 min − 15 min para dormirse), con 6 ciclos (9 h) y 5 ciclos (7 h 30 min, recomendado), nunca menos de 7 h; "Dormir ahora" calcula al revés desde la hora actual. La última hora elegida se guarda solo en el teléfono.
- "Dormir mejor": 8 hábitos en tarjetas desplegables, con el aviso de que son recomendaciones generales y sus fuentes.
- "Videos y enlaces": canales externos de YouTube por categoría (Calistenia, Gimnasio y En casa) que se abren en la app de YouTube o en el navegador, con el aviso de que son de terceros.
- Usuarios del sistema: resumen por persona ("N personas" y "X SuperAdmin · Y Admin · Z Usuario", cada persona una vez por su rol más alto), etiqueta de rol con color, "Tu cuenta" en la tarjeta propia, confirmación antes de eliminar o de cambiar un rol, espacio de la barra de estado arriba y mensajes sin espacios dobles.
- Plan del día y detalle del ejercicio: los grupos musculares se muestran con tilde (Tríceps, Glúteos, Cuádriceps), igual que en la lista, sin cambiar el valor que se envía al servidor.

### Security

- Retrofit y converter-gson pasan a 2.11.0, que trae Gson 2.10.1 (antes 2.8.5, con la vulnerabilidad CVE-2022-25647).
- Las contraseñas usan un teclado de contraseña sin autocorrección, así el teclado no las sugiere ni las aprende; los correos usan el teclado de correo.
- Los errores muestran el mensaje del servidor cuando es un error de la petición (incluido "Demasiados intentos"), "Algo salió mal. Inténtalo de nuevo en un momento." si falla el servidor y "Sin conexión. Revisa tu internet e inténtalo de nuevo." sin red; ya no se ven textos internos de excepciones ni "código 500".
- Copia de seguridad desactivada (`android:allowBackup="false"`) y reglas que excluyen todos los datos de la copia en la nube y de la transferencia entre dispositivos.
- El log de peticiones del build de debug ya no escribe los cuerpos (con contraseñas) ni el token de `Authorization`; el release sigue sin log.
- Espresso sale del APK de release (solo se usa en las pruebas instrumentadas).
- Registro y Editar datos validan el formato del correo antes de enviarlo (algo@algo.algo, de 5 a 254 caracteres); el inicio de sesión solo pide que no esté vacío.

## [1.0.1] - 2026-11-29

### Added

- Catálogo de ejercicios con búsqueda y filtros por músculo y equipo, y detalle con instrucciones.
- Rutinas: plantillas del sistema y rutinas propias (crear, ver y eliminar).
- Accesos a Ejercicios y Rutinas en el Home.
- Plan semanal: asignar una rutina a cada día.
- Calendario del mes con estados (cumplido 🔥, pendiente, incumplido, descanso), racha y botón para marcar la rutina de hoy.
- Tarjeta "Hoy toca" en el Home con la rutina del día, la racha y el botón de marcar.
- Pantalla "Mi perfil físico": fecha de nacimiento, sexo (opcional), peso, estatura y nivel, con validación local (edad de 14 a 100 años, peso de 30 a 300 kg, estatura de 100 a 250 cm) y opción de borrar los datos.
- Acceso a "Mi perfil físico" en el Home, junto a Ejercicios y Rutinas.
- Catálogo ampliado de ejercicios (Fase 1): fotos con Coil, filtros por lugar (Gimnasio / Casa / Calistenia), músculo, equipo y nivel, y paginación de 20 en 20 al llegar al final.
- Detalle del ejercicio con fotos de inicio y final, pasos numerados, respiración, errores comunes, variantes fácil y difícil, y la recomendación personalizada (series, repeticiones o tiempo, descanso, reserva y peso aproximado).
- Pantalla de créditos de las fotos del catálogo (fuentes y licencias).
- Ejercicios en el plan semanal: cada día muestra sus ejercicios (miniatura, nombre y "3 × 10 · 40 kg", "3 × 40 s" o "35 min") y abre su detalle, donde se editan series, repeticiones o duración, peso y descanso (con la recomendación como guía), se quitan con confirmación y se agregan desde el catálogo.
- "Agregar a mi plan" en el detalle del ejercicio: hoja "¿Qué día?" con los 7 días, si ya tienen rutina y los avisos de 48 h; un día con aviso pide "Agregar igual". Confirmación con "Ver día".
- Al crear una rutina, hoja "¿Quieres ponerla en tu plan?" para elegir uno o varios días, con avisos de 48 h y un resumen al terminar.
- Documentación de la aplicación en docs/README.md.
- Plan del día: tocar toda la tarjeta de un ejercicio abre su edición (se quita el lápiz; la papelera sigue aparte) y una línea indica "Toca un ejercicio para editarlo".
- Plan del día: tocar la foto de un ejercicio abre una ventana con sus fotos ("Posición inicial" / "Posición final", deslizables con puntos), "Este ejercicio todavía no tiene fotos" si no tiene, "Reintentar" si falla y "Ver cómo se hace", que abre el detalle completo.
- APK de release firmado (versión 1.0.0, código 1) que apunta al backend en producción (https://santiago98.pythonanywhere.com, o `pulseup.baseUrl.release` de local.properties); la firma se lee de `keystore.properties` (fuera de git) y sin ese archivo el release se detiene con un mensaje claro.
- `./gradlew assembleRelease` deja el APK como `app/build/outputs/pulseup/PulseUp-v1.0.0.apk`.
- README: secciones "Instalación en Android" (para usuarios) y "Generar el APK" (para desarrolladores).
- El nombre visible de la app pasa a "PulseUp"; el tráfico http solo se permite en debug y el log detallado de las peticiones solo se escribe en debug.
- Ícono de PulseUp (anillo blanco abierto con una línea de pulso sobre morado #6650A4) en lugar del robot de Android Studio: ícono adaptativo con capa monocromo para los íconos temáticos de Android 13 y PNG de respaldo (cuadrado y redondo) para Android 7.0 y 7.1.
- Catálogo de ejercicios: cada tarjeta muestra la recomendación breve ("Para ti: 4 × 18 · descanso 1 min"), las calorías aproximadas ("≈ 30 kcal") y la precaución de los ejercicios avanzados, leídas de `recomendacion_resumen`. Sin perfil físico o sin datos para estimar se muestra un texto que lo explica (nunca "0 kcal"), y arriba de la lista el motivo o la nota de que las calorías son aproximadas.
- Catálogo de ejercicios: los grupos musculares se muestran con tilde (Bíceps, Tríceps, Glúteos, Cuádriceps) sin cambiar el valor que se envía al filtrar.
- Plan del día: cada ejercicio muestra sus calorías aproximadas en el plan ("≈ 35 kcal", con la llama de la lista) y, junto a los chips de grupo muscular, una insignia "Total del día" con `calorias_dia_aprox` (o la suma de los ejercicios con estimación). Si falta alguno se marca "(parcial)"; sin perfil físico se muestra "Completa tu perfil para ver tus calorías"; nunca "0 kcal". El total se vuelve a leer del backend tras agregar, quitar o editar.
- Plan semanal: cada día muestra su total de calorías; Calendario: el día cumplido seleccionado muestra las calorías guardadas al marcarlo.

### Changed

- Nueva estructura por capas (`data`, `domain`, `presentation`) para las funciones nuevas.
- Home rehecho en `presentation/home` y alimentado solo por el plan semanal y el calendario: saludo, frase motivadora, tira de la semana (L a D) con el estado de cada día, "Hoy toca", progreso de la semana ("X de Y rutinas") y accesos a Ejercicios, Rutinas y Mi perfil físico. Se actualiza al volver al Home y al marcar la rutina de hoy.
- Barra inferior del Home con Inicio, Calendario, Ejercicios y Perfil (sin botón central).
- Los colores `Pu*` se definen todos en `ui/theme/Color.kt` (mismos valores); se borra `PerfilScreen.kt` con la tarjeta `TarjetaPerfil`, que no se usaba.
- La regla de descanso de 48 h solo avisa: al asignar una rutina se muestran antes los avisos (previsualizar) y se confirma con "Asignar igual"; el backend ya no responde 409.
- El catálogo ya no marca el nivel por defecto: solo se filtra por nivel si el usuario toca el chip (el nivel sigue visible en cada ejercicio y en la recomendación).
- `PuRojo` pasa a `ui/theme/Color.kt` y se agrega `PuAdvertencia` para los avisos que no bloquean.
- Home: el saludo se elige por la hora del teléfono ("Buenos días" de 05:00 a 11:59 y "Buenas tardes" de 12:00 a 18:59, con sol; "Buenas noches" de 19:00 a 04:59, con luna) y el icono va al lado del nombre.
- Home: la tarjeta "Hoy toca" deja un solo botón, "Plan de entrenamiento" (se quita "Calendario"), y con el día cumplido la segunda línea muestra el nombre de la rutina en vez de repetir el título.
- Home: se quita el acceso a Ejercicios (sigue en la barra inferior); Rutinas y Mi perfil físico quedan en una sola fila con dos tarjetas de igual tamaño.
- Registro y cambio de contraseña siguen la política de contraseñas seguras del backend (8 a 64 caracteres, mayúscula, minúscula, número, carácter especial, sin espacios y sin la parte del correo antes de la @): la lista de requisitos se marca mientras se escribe (ícono y texto), hay botón para mostrar u ocultar la contraseña y el botón de enviar solo se habilita si se cumplen todas.
- Registro y cambio de contraseña muestran el mensaje del servidor (y marcan las reglas de `reglas_incumplidas`) en lugar de códigos HTTP o textos técnicos; "La contraseña actual es incorrecta" ya no se muestra para cualquier error 400. El inicio de sesión no cambia.
- Inicio: la frase motivadora pasa a ser una frase de escritores y poetas (10 frases con su autor, guardadas en la app), una por día en orden y la misma todo el día. Se muestra en Lora cursiva (incluida en `res/font`, licencia OFL en `assets/licencias`) de color `PuFrase`, con el autor debajo en `PuFraseAutor`.
- Inicio: más espacio entre el saludo, la frase, la semana y las tarjetas (28, 32 y 20 dp), y la pantalla se puede desplazar para que nada se corte con letra grande.

### Removed

- Hábitos en la app: lista, creación y detalle de hábitos, tarjetas de Ejercicio, Alimentación y Sueño, calendario de hábitos y "Progreso de hoy" basado en hábitos.
- Botones sin función del Home: Configuración, Progreso y Avisos.
- Endpoints y modelos de hábitos y de resumen en `ApiService` y `Models`.

### Fixed

- Campos de texto, diálogos y selector de fecha con texto oscuro sobre el fondo oscuro (login, registro, cambio de contraseña, editar datos y otros): el tema de la app ahora es siempre oscuro y usa la paleta Pu, así el texto escrito, las etiquetas, los íconos y los bordes se ven claros y el estado enfocado sigue en el morado de la app.
- Administración de usuarios: si falla la carga se muestra el error con un botón Reintentar, y los errores al cambiar un rol o eliminar un usuario muestran el mensaje del servidor o de conexión (antes se ocultaban).

## [1.0.0] - 2026-10-26

### Added

- Inicio de sesión y registro de usuarios.
- Roles: Usuario, Administrador y SuperAdministrador.
- Registro, listado y detalle de hábitos.
- Edición de perfil y cambio de contraseña.
- Administración de usuarios para los roles con permisos.
- Propiedad `primerNombre` en `Session` para mostrar saludos con el primer nombre del usuario.
- README, LICENSE (MIT) y CHANGELOG del repositorio.

### Changed

- La URL del backend se lee desde `local.properties` (`pulseup.baseUrl`) y se expone como `BuildConfig.BASE_URL`, en lugar de estar escrita en el código.
- Los tiempos de espera de red pasan de 90 a 30 segundos.
- La carpeta `.idea/` deja de versionarse y se completan las reglas de `.gitignore`.