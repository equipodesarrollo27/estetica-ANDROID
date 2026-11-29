# ReservaEstetica Móvil

App Android en **Kotlin** para los **clientes** de ReservaEstetica: reservar turnos únicos o planes recurrentes en peluquerías y centros de estética, pagarlos, reprogramarlos y cancelarlos.

Es el **front de clientes** del sistema. Consume la API REST del backend:

- Backend: `D:\Documentos\Porfolio\ReservaEstetica` (Java 17, Spring Boot 3, MySQL)
- Requerimientos generales del sistema: `D:\Documentos\Porfolio\ReservaEstetica\docs\02-requerimientos.md` (v1.0)

## Documentación

| Documento | Contenido |
|---|---|
| [01 — Requerimientos](docs/01-requerimientos.md) | Requerimientos funcionales y no funcionales de la app, enlazados a los del back y a sus endpoints |
| [02 — Contrato con la API](docs/02-contrato-api.md) | Endpoints, datos que se envían y reciben, errores y formatos |
| [03 — Preguntas abiertas](docs/03-preguntas-abiertas.md) | Decisiones tomadas y definiciones pendientes |

## Stack

Kotlin · Android (minSdk 26) · Jetpack Compose + Material 3 · MVVM · Retrofit + OkHttp + kotlinx.serialization · DataStore · CameraX + ML Kit · Coil · Android Studio

## Probar con el celular por USB

1. Activar las **Opciones de desarrollador** y la **Depuración por USB** en el celular, y conectarlo a la PC.
2. Levantar el backend en la PC (puerto 8080).
3. Redirigir el puerto para que el celular vea el back como `localhost`. Hay que repetirlo cada vez que se reconecta el celular:
   ```
   adb reverse tcp:8080 tcp:8080
   ```
4. Ejecutar la app desde Android Studio eligiendo el celular como dispositivo.

## Abrir en Android Studio

**File → Open** y elegir la carpeta `D:\Documentos\Porfolio\ReservaEsteticaMovil`. Android Studio sincroniza Gradle solo.

Desde la terminal:

```
gradlew.bat assembleDebug
gradlew.bat installDebug
```

## Estado y próximos pasos

Actualizado: 29/11/2026.

**Hecho**
- Requerimientos de la app (RFM / RNFM), contrato con la API y preguntas QM1–QM8 respondidas (`docs/`).
- Proyecto Android base: Gradle 9.4.1, AGP 9.1.1, Kotlin 2.4.21, `compileSdk` 37 (API 37 instalada), `minSdk` 26, librerías aprobadas. `gradlew.bat assembleDebug` compila y genera `app-debug.apk`.
- `ActividadPrincipal` → `ReservaEsteticaMovilTema` → `BienvenidaPantalla` (pantalla provisoria con el nombre de la app).
- Git local (`main`), **sin commits**.

**Pendiente**
1. Prueba P6: abrir en Android Studio (**Open** → esta carpeta), conectar el celular por USB, `adb reverse tcp:8080 tcp:8080` y ejecutar. Debe verse "ReservaEstética".
2. Primera funcionalidad: **registro con lectura del QR** (RFM-01, RFM-02) e **inicio de sesión** (RFM-03 a RFM-06). Proponer la lista de nombres (modelos, repositorio, ViewModel, pantallas) para aprobación antes de crear código.
3. Antes de las pantallas RFM-12, RFM-13 y RFM-36, agregar en el back las funciones B1–B3 (ver `docs/01-requerimientos.md`, sección 4).
