# ReservaEstetica Móvil — Preguntas abiertas

> Actualizado: 29/11/2026 (v0.2).

## 1. Respondidas

| # | Pregunta | Respuesta | Impacto |
|---|---|---|---|
| QM1 | IDE para crear el proyecto Android | Android Studio. | RNFM-17 |
| QM2 | Nombre de la carpeta | Renombrar a `ReservaEsteticaMovil`. | Rutas y documentación |
| QM3 | Idioma de los nombres | Español, igual que el backend. | RNFM-18, CLAUDE.md |
| QM4 | Paquete / applicationId | `com.porfolio.reservaestetica.movil`. | RNFM-18 |
| QM5 | Librerías | Aprobadas: Compose + Material 3, Retrofit + OkHttp, kotlinx.serialization, DataStore, CameraX + ML Kit, Coil y MVVM. | RNFM-03 a RNFM-10 |
| QM6 | Versión mínima de Android | `minSdk` 26 (Android 8.0). | RNFM-02 |
| QM7 | Funciones que faltan en el back | Se hacen antes de las pantallas que las usan. | B1 a B3 |
| QM8 | Dónde se prueba | Celular físico conectado por USB. | RNFM-06 |
| QM9 | ¿El QR es obligatorio para registrarse en la app? (en el back `codigoQr` es opcional) | ~~Sí~~ → **Opcional por ahora** (29/11): la pantalla de acceso ofrece Acceder, Registrarse (sin QR) y Cargar QR (escáner → registro con el código). El QR se retoma más adelante; sin QR el cliente queda sin centro asociado. | RFM-02 |
| QM10 | Cómo cifrar el token en DataStore | Con el Android Keystore (AES/GCM), sin dependencias nuevas. | RNFM-08 |
| QM11 | Navegación entre pantallas | Manual, con un estado en `ActividadPrincipal` (sin `navigation-compose`). | RNFM-04 |

## 2. Pendientes

| # | Pregunta | Impacto |
|---|---|---|
| QM12 | Texto o URL de la política de privacidad que se muestra en el registro | RNFM-15 |
