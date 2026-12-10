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

Actualizado: 30/11/2026.

**Hecho**
- Requerimientos de la app (RFM / RNFM), contrato con la API y preguntas QM1–QM8 respondidas (`docs/`).
- Proyecto Android base: Gradle 9.4.1, AGP 9.1.1, Kotlin 2.4.21, `compileSdk` 37 (API 37 instalada), `minSdk` 26, librerías aprobadas. `gradlew.bat assembleDebug` compila y genera `app-debug.apk`.
- **Registro e inicio de sesión (RFM-01 a RFM-06)**: `AccesoPantalla` con **Acceder** (inicio de sesión), **Registrarse** (formulario sin QR) y **Cargar QR** (escáner CameraX + ML Kit → registro con el código; se retoma más adelante, QM9) → lista de centros. Token cifrado con Android Keystore (AES/GCM) en DataStore; un 401 con token borra la sesión y vuelve al inicio de sesión; se rechaza a quien no tenga rol `CLIENTE`. Navegación manual (sin `navigation-compose`). Compila (`assembleDebug`); **falta probarlo en el celular con el back** (ver pendientes 1 a 4).
- **Lista de centros (RFM-10)**: `CentroListaPantalla` ("Mis centros") con tarjetas de nombre, categoría, dirección y marca "Principal" (el back ya manda el principal primero); carga, error con Reintentar, aviso de lista vacía y "Cerrar sesión" en la barra superior. Compila; falta probarla en el celular.
- **Detalle del centro (RFM-11)**: `CentroPantalla` al tocar una tarjeta (`GET /api/centros/{id}`): galería de imágenes con Coil, nombre, categoría, dirección, localidad, teléfono, servicios con precio `es-AR` y duración, y horarios agrupados por día. Formatos en `ui.formato`. Compila; falta probarlo en el celular.
- **Mostrar contraseña**: botón con ícono de ojo (`ic_mostrar_contrasena` / `ic_ocultar_contrasena`, vectores propios sin dependencias) en el campo de contraseña de inicio de sesión y registro; estado `estaContrasenaVisible` con `rememberSaveable`. Probado en el celular (30/11/2026).
- **Imagen de fondo** en todas las pantallas: `res/drawable-nodpi/fondo.jpg` (de `imagen/fondo.jpg`, achicada a 1080×1935) con el componente `FondoApp` (imagen recortada + capa oscura `OPACIDAD_CAPA_OSCURA` = 0,6) en `ActividadPrincipal`; los `Scaffold` con fondo transparente y texto `onBackground`. Probado en el celular (30/11/2026); falta ajustar la opacidad si hace falta. En `AccesoPantalla` el título y los botones van en el tercio superior.
- **Estilos de botones** (`ui/componente/Botones.kt`, colores en `ui/tema/Colores.kt`): `BotonAccion` (color del tema + borde azul `#1565C0` de 2 dp) para acciones comunes; `BotonSalida` (fondo rojo `#C62828`, letras blancas) para Volver y Cerrar sesión; `BotonConfirmacion` (fondo blanco, letras rojas) para Ingresar, Registrarme y futuros Confirmar / Guardar. Todos a todo el ancho, salvo los de la barra superior. Probado en el celular en acceso e inicio de sesión (30/11/2026). Nota: el color de `BotonAccion` sale del color dinámico de Android 12+ (puede variar según el celular).
- **Campos de texto con fondo blanco** (`ui/componente/ColoresCampo.kt`, `obtenerColoresCampo()`): texto negro, borde y etiqueta azules al escribir, grises (`GRIS_TEXTO_CAMPO`) en reposo; en los 7 campos de inicio de sesión y registro. Probado en el celular (30/11/2026). La etiqueta que sube al borde queda sobre la imagen: se dejó así (aprobado el 30/11/2026).
- **Provincia y localidad en el registro (RF-34)**: `SelectorProvincia` (desplegable) y `SelectorLocalidad` (se escribe para filtrar, hasta 50 resultados; muestra el partido cuando el nombre se repite, con `formatearLocalidad`). Datos de `GET /api/ubicacion/**` con `UbicacionApi` y `UbicacionRepositorio`; `RegistroDto.localidadId` obligatorio en el back. Probado en el celular el 30/11/2026 (registro con San José — Coronel Suárez). Al elegir la localidad se cierra el teclado (`administradorFoco.clearFocus()`) y el filtro ignora acentos (`quitarAcentos` en `ui.formato`): "cordoba" encuentra "Córdoba".
- **Búsqueda de centros (RFM-14, RF-33)**: botón "Buscar centros" abajo en "Mis centros" → `CentroBusquedaPantalla` con provincia, localidad y `SelectorCategoria` (Todas / Damas / Caballeros / Unisex); arranca con la localidad del cliente (`GET /api/ubicacion/mi-localidad`) y busca sola al cambiar un filtro (`GET /api/centros/busqueda`). El detalle muestra cualquier centro activo y, si no está asociado, "Agregar a mis centros" (`POST /api/centros/{id}/asociacion`; el primero queda como principal). Al volver del detalle se mantiene la búsqueda. Probado en el celular el 30/11/2026. Falta el filtro por nombre.
- Git local (`main`) con el commit `0e698bd` (versión inicial); lo posterior (registro, centros, fondo, ubicación, búsqueda) está sin commitear.

**Pendiente**

*Pruebas en el celular* (back levantado, celular por USB y `adb reverse tcp:8080 tcp:8080`; al 30/11/2026 se probaron en el celular: registro sin QR (lo hizo el usuario) e inicio de sesión correcto con `prueba.cliente@ejemplo.com`; contraseña errónea muestra "Email o contraseña incorrectas"; cerrar sesión vuelve al acceso; lista con centros (principal primero y marcado) y sin centros (aviso). Datos de prueba agregados en la base local: `prueba.res1` y `seralar@correo.com` asociados a Centro B (principal) y Centro de Prueba. El resto sigue pendiente. **Al retomar:** seguir por la prueba 6 (detalle de Centro B con `seralar@correo.com`) y revisar los estilos nuevos en Registro, Escaneo QR, Mis centros y Detalle; el back se estaba modificando el 30/11/2026, verificar que siga respondiendo y con los mismos datos de prueba):
1. Arranque: la app abre en la pantalla de acceso (Acceder, Registrarse, Cargar QR) y "Volver" / botón atrás regresan a ella.
2. Inicio de sesión: correcto, contraseña errónea (401), usuario no `CLIENTE` ("Esta app es solo para clientes…"), errores por campo.
3. Registro: sin QR, con QR válido e inválido (Cargar QR), email repetido (409), errores por campo, permiso de cámara rechazado.
4. Sesión: cerrar sesión vuelve al acceso; reabrir la app con sesión entra directo; sesión vencida (401) vuelve al acceso; otro usuario no ve los centros del anterior.
5. Lista de centros: con centros (principal primero y marcado), sin centros (aviso), back apagado (Reintentar).
6. Detalle del centro: imágenes, precio `$ 10.500,00`, duración, horarios por día, centro sin servicios u horarios, error con Reintentar, Volver.

*Decisiones a confirmar:*
7. `InterceptorToken`: volver a llamar `chain` al parámetro (hoy `cadena`) para quitar la advertencia del compilador.
8. `PasswordVisualTransformation` está obsoleto: dejarlo o pasar a `OutlinedSecureTextField` (requiere cambiar los ViewModel a `TextFieldState`).
9. `ConexionApi.formatoJson` quedó pública (se había aprobado privada) porque `convertirError` la usa: confirmar o cambiar.
10. Revisar los nombres de variables locales listados en cada entrega (registro, lista y detalle de centros).
11. Tests JUnit de `formatearHora`, `armarUrlImagen` y `BigDecimalSerializador`: se ofrecieron; hacerlos solo si se piden.
12. Commit de lo hecho después de `0e698bd` (registro, centros, fondo, ubicación): hacerlo cuando se indique.

*Información que falta:*
13. Política de privacidad en el registro (RNFM-15, QM12): falta el texto o la URL.
14. URL de producción (`URL_BASE_API` en release) vacía: la app en release falla al abrir hasta que se defina.

*Funcionalidades siguientes:*
15. Lectura del QR (QM9): retomar más adelante; hoy el registro sin QR deja al cliente sin centro (puede agregarlos desde "Buscar centros").
15b. `CentroBusquedaViewModel` vive mientras la app está abierta: si se cierra sesión y entra otro cliente sin cerrar la app, la búsqueda conserva la localidad elegida por el anterior (no sus datos privados). Corregir reiniciando el ViewModel al cerrar sesión.
16. Armar la reserva (RFM-20) y la cotización (RFM-21); después confirmar, pagar (RFM-22, RFM-23) y mis reservas (RFM-24).
17. Antes de las pantallas RFM-12, RFM-13 y RFM-36, agregar en el back las funciones B1–B3 (ver `docs/01-requerimientos.md`, sección 4).
