# Proyecto: ReservaEstetica Móvil

## Descripción
- App Android de los **clientes** de ReservaEstetica: escanear el QR del centro, registrarse, ver los centros, reservar turnos únicos o planes, pagar, reprogramar, cancelar y ver reintegros.
- Es el front de clientes del backend `D:\Documentos\Porfolio\ReservaEstetica` (API REST en Java 17 + Spring Boot 3).
- Cliente / área: proyecto de porfolio (se evalúa pasarlo a producción).

## Idioma de los nombres
- **Español** (clases, funciones, propiedades y variables; los comentarios siempre en español), igual que el backend.

## Stack
- Lenguaje: Kotlin
- Plataforma: Android nativo, `minSdk` 26 (Android 8.0); `targetSdk` el que exija Google Play
- Interfaz: Jetpack Compose + Material 3
- Arquitectura: MVVM (pantalla → ViewModel → repositorio → API)
- API: Retrofit + OkHttp + kotlinx.serialization, con corrutinas
- Datos locales: DataStore (token)
- QR: CameraX + ML Kit
- Imágenes: Coil
- Build: Gradle 9.4.1 (wrapper) con Kotlin DSL y catálogo de versiones en `gradle/libs.versions.toml`
- Versiones: AGP 9.1.1 (con Kotlin integrado), Kotlin 2.4.21, `compileSdk` 37 (lo exigen las librerías actuales), `targetSdk` 36
- IDE: Android Studio

## Comandos
- Compilar (debug): `gradlew.bat assembleDebug`
- Instalar en el celular conectado: `gradlew.bat installDebug`
- Tests: `gradlew.bat test`
- Conectar el celular por USB con el back local: `adb reverse tcp:8080 tcp:8080`

## Estructura del proyecto
- Paquete base e identificador de la app: `com.porfolio.reservaestetica.movil`
- Módulo: `app`. Actividad de entrada: `ActividadPrincipal`. Tema de Compose: `ReservaEsteticaMovilTema`.
- URL del back en `BuildConfig.URL_BASE_API` (debug: `http://localhost:8080/` con `adb reverse`; release: a definir al desplegar).
- HTTP sin cifrar solo en debug, con `app/src/debug/res/xml/seguridad_red_desarrollo.xml`.
- Paquetes y responsabilidades (cada uno se crea cuando tiene su primer archivo):
  - `ui.pantalla`: pantallas de Compose y sus ViewModel; sin llamadas directas a la API.
  - `ui.componente`: componentes de Compose reutilizables.
  - `ui.tema`: colores, tipografía y tema de Material 3.
  - `ui.formato`: funciones para mostrar datos en pantalla (importes `es-AR`, horas, URL de imágenes); sin Compose.
  - `datos.remoto`: interfaz de Retrofit y configuración de OkHttp (URL base, token).
  - `datos.local`: DataStore (token y datos de la sesión).
  - `datos.repositorio`: repositorios que usan los ViewModel; unen lo remoto y lo local.
  - `modelo`: clases de datos que se envían y reciben de la API.
- Carpetas que no se deben modificar: `build/`, `.gradle/` (las genera Gradle).

## Estado del proyecto
- Al empezar una sesión, leer la sección **"Estado y próximos pasos"** del `README.md` para saber qué está hecho y qué sigue; actualizarla al terminar cada tarea.

## Documentación de análisis
- Los requerimientos de la app están en `docs/01-requerimientos.md` y el contrato con la API en `docs/02-contrato-api.md`.
- Los requerimientos generales del sistema están en `D:\Documentos\Porfolio\ReservaEstetica\docs\02-requerimientos.md` (v1.0).
- Leerlos antes de cualquier desarrollo y ceñirse a ellos (ver regla global).

## Modelos de la API ↔ DTO del backend
- Los modelos de la app provienen de los DTO del backend: cada `data class` lleva **el mismo nombre del DTO** y **los mismos campos** (`CentroDto`, `ReservaSolicitudDto`, `fechaInicio`, etc.). No traducir, no abreviar ni agregar campos que el DTO no tenga.
- Si el back cambia un DTO, actualizar primero `docs/02-contrato-api.md` y después el modelo.
- Clases derivadas: mismo nombre base + sufijo (`ReservaRepositorio`, `ReservaPantalla`, `ReservaViewModel`).
- Importes como `BigDecimal` (o `String` en el JSON), nunca `Double`.
- Los nombres derivados igual se presentan en lista para aprobación (regla global de nombres).

## Tests
- Framework: JUnit 4
- Generar tests: solo cuando se pidan
- Nombre de la clase de test: `[ClaseOriginal]Test`.

## Dependencias
- No agregar dependencias nuevas (`build.gradle.kts` / `libs.versions.toml`) sin consultar.

## Git
- Repositorio local (rama `main`), sin remoto. No hacer commits sin preguntar ni conectarse a remotos (ver reglas globales).

## Prohibiciones específicas
- No escribir credenciales, tokens ni claves de Mercado Pago en el código ni en archivos del proyecto.
- No permitir HTTP sin cifrar en la variante de producción (release).
- No llamar a la API desde las pantallas: siempre a través del ViewModel y el repositorio.
