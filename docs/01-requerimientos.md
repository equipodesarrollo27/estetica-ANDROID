# ReservaEstetica Móvil — Requerimientos de la app Android

> Estado: **v0.2** (29/11/2026). Incorpora las respuestas a QM1 a QM8.
> Esta app es el **front de clientes** del sistema ReservaEstetica. Los requerimientos de origen están en el backend:
> `D:\Documentos\Porfolio\ReservaEstetica\docs\02-requerimientos.md` (v1.0). Acá se detalla qué hace la app y con qué endpoint del back se enlaza.
>
> **Origen:** **R** = sale de los requerimientos v1.0 · **P** = propuesto para la app, a confirmar.
> **Back:** ✅ el endpoint ya existe · ⚠️ existe en forma parcial · ❌ falta en el backend.

## 1. Lugar de la app en el sistema

| Componente | Proyecto | Usuarios |
|---|---|---|
| Backend (API REST, Java 17 + Spring Boot 3) | `D:\Documentos\Porfolio\ReservaEstetica` | — |
| **App móvil de clientes (Android, Kotlin)** | `D:\Documentos\Porfolio\ReservaEsteticaMovil` | Clientes |
| Web de clientes (React, para iOS y otros dispositivos) | A crear | Clientes |
| Front de administración (React) | A crear | Administrador del establecimiento |

La app solo la usan los **clientes** (rol `CLIENTE`). La administración del centro y de la plataforma van en el front web.

## 2. Requerimientos funcionales

### 2.1 Cuenta y acceso

| ID | Requerimiento | Req. del back | Endpoint | Back | Origen |
|---|---|---|---|---|---|
| RFM-01 | Registrarse con email, contraseña, nombre, apellido, teléfono (el teléfono se usa para los recordatorios por WhatsApp) y **provincia y localidad** (obligatoria desde el 30/11/2026; la localidad se busca escribiendo y muestra el partido cuando el nombre se repite). | RF-24, RF-32, RF-34 | `POST /api/autenticacion/registro`, `GET /api/ubicacion/**` | ✅ | R |
| RFM-02 | **Escanear el QR** del centro con la cámara antes de registrarse; la app envía el código leído en `codigoQr` y el cliente queda asociado a ese centro. | RF-22, RF-22b | `POST /api/autenticacion/registro` (campo `codigoQr`) | ✅ | R |
| RFM-03 | Iniciar sesión con email y contraseña. | RF-24 | `POST /api/autenticacion/inicio-sesion` | ✅ | R |
| RFM-04 | Rechazar el ingreso si el usuario no tiene rol `CLIENTE` e indicarle que use el front web. | RNF-05 | — (se lee `rol` de la respuesta) | ✅ | P |
| RFM-05 | Guardar el token y enviarlo en cada petición. Si el back responde **401** (token vencido, a los 60 min por defecto), volver a la pantalla de inicio de sesión. | RNF-05 | Encabezado `Authorization: Bearer <token>` | ✅ | P |
| RFM-06 | Cerrar sesión borrando el token guardado. | RNF-05 | — | ✅ | P |

### 2.2 Centros

| ID | Requerimiento | Req. del back | Endpoint | Back | Origen |
|---|---|---|---|---|---|
| RFM-10 | Listar los centros a los que está asociado el cliente, con el **principal** destacado primero. | RF-21, RN-13 | `GET /api/centros` | ✅ | R |
| RFM-11 | Ver el centro: **nombre**, **categoría** (damas, caballeros o unisex), dirección, localidad, teléfono, **imágenes** (hasta 10), **servicios** con precio y duración, y horarios de atención. | RF-23, RF-02, RF-04 | `GET /api/centros/{id}` e imágenes en `/imagenes/**` | ✅ | R |
| RFM-12 | Asociarse a **otro centro** escaneando su QR, con la sesión ya iniciada. | RF-22d | — | ❌ | R |
| RFM-13 | Marcar un centro como **principal**. | RF-22d, RN-13 | — | ❌ | R |
| RFM-14 | Buscar o filtrar centros por cercanía, nombre o categoría. **Hecho el 30/11/2026 por localidad y categoría** (la cercanía es por localidad, RF-34; el nombre queda pendiente): arranca con la localidad del cliente, se puede elegir otra (viajes), y desde el detalle se agrega el centro a "Mis centros" sin QR (el primero queda como principal). | RF-33, RF-34, RF-22d | `GET /api/centros/busqueda`, `GET /api/ubicacion/mi-localidad`, `POST /api/centros/{id}/asociacion` | ✅ (parcial: sin búsqueda por nombre) | P (es P también en el back) |

### 2.3 Reservas y pago

| ID | Requerimiento | Req. del back | Endpoint | Back | Origen |
|---|---|---|---|---|---|
| RFM-20 | Armar la reserva: elegir **turno único** o **plan**; para el plan, la **frecuencia** (semanal, quincenal o mensual) y el **período** (1 a 6 meses); la **fecha de inicio**, la **hora** y **uno o varios servicios**. No se elige profesional. | RF-25, RF-26, RF-30 | — (formulario) | ✅ | R |
| RFM-21 | Antes de confirmar, mostrar la **cotización**: fechas de cada sesión, importe sin descuento, porcentaje y monto del descuento e importe final. | RF-27 | `POST /api/reservas/cotizacion` | ✅ | R |
| RFM-22 | Confirmar la reserva; queda **pendiente de pago** y el horario se reserva por un tiempo limitado (10 min por defecto). La app muestra cuánto tiempo queda para pagar. | RF-28, RN-15 | `POST /api/reservas` | ✅ | R / P (cuenta regresiva) |
| RFM-23 | **Pagar** la reserva. Hoy se usa el pago simulado; cuando el back conecte Mercado Pago, la app abre el checkout de Mercado Pago. La reserva solo vale una vez pagada. | RF-28, RF-40, RF-41, RN-15 | `POST /api/reservas/{id}/pago-simulado` | ⚠️ (solo simulado) | R |
| RFM-24 | Ver **mis reservas** con estado, sesiones restantes y próxima sesión; y el detalle con los servicios y la lista de sesiones. | RF-29 | `GET /api/reservas`, `GET /api/reservas/{id}`, `GET /api/reservas/{id}/sesiones` | ✅ | R |

### 2.4 Reprogramación, cancelación y reintegros

| ID | Requerimiento | Req. del back | Endpoint | Back | Origen |
|---|---|---|---|---|---|
| RFM-30 | **Reprogramar** una sesión: mostrar los horarios libres (del día anterior hasta 2 días después) y moverla al elegido. | RF-31, RN-08 | `GET /api/reservas/{reservaId}/sesiones/{sesionId}/horarios-libres` y `POST …/{sesionId}/reprogramacion` | ✅ | R |
| RFM-31 | Si la sesión es **dentro de las 48 h**, avisar **antes de confirmar** que se cobra una penalidad del 10 % como pago aparte, y mostrar el importe cobrado (`montoPenalidad`). | RF-31e, RN-10 | `POST …/{sesionId}/reprogramacion` | ✅ (cobro simulado) | R / P (aviso previo) |
| RFM-32 | **Pasar al final del plan** una o varias sesiones, con 7 días o más de anticipación. | RF-31c | `POST /api/reservas/{reservaId}/sesiones/pasar-al-final` | ✅ | R |
| RFM-33 | **Cancelar la reserva completa** antes de que empiece y ver el reintegro calculado. | RF-31b, RN-09 | `POST /api/reservas/{reservaId}/cancelacion` | ✅ | R |
| RFM-34 | **Cancelar una o varias fechas** y ver el reintegro de cada una. | RF-31b, RN-09, RN-09b | `POST /api/reservas/{reservaId}/sesiones/cancelacion` | ✅ | R |
| RFM-35 | Antes de cancelar, mostrar la penalización que corresponde (5 % o 10 %) y el importe a devolver; después, el detalle del reintegro (base, penalización, importe devuelto). | RN-10, RN-16 | `GET /api/reservas/{reservaId}/reintegros` | ✅ | R / P (aviso previo) |
| RFM-36 | **Recuperar** una sesión a la que no asistió, pagando el 50 % por una nueva al final del plan. | RF-31d, RN-11 | — | ❌ | R |

### 2.5 Recordatorios

| ID | Requerimiento | Req. del back | Endpoint | Back | Origen |
|---|---|---|---|---|---|
| RFM-40 | Los recordatorios los envía el **backend** por correo y WhatsApp; la app no necesita notificaciones push. Solo debe pedir un teléfono válido en el registro. | RF-32 | — | ✅ (definido en el back) | R |

## 3. Requerimientos no funcionales

| ID | Categoría | Requerimiento | Req. del back | Origen |
|---|---|---|---|---|
| RNFM-01 | Plataforma | App **nativa para Android** en **Kotlin**, publicada en **Google Play Store**. | RNF-02, RF-20 | R |
| RNFM-02 | Versiones de Android | `minSdk` 26 (Android 8.0) y `targetSdk` el que exija Google Play al publicar. | — | R (QM6) |
| RNFM-03 | Interfaz | Jetpack Compose con Material 3, en **español**. | RNF-15 | R (QM5) |
| RNFM-04 | Arquitectura | MVVM: pantallas (Compose) → ViewModel → repositorio → cliente HTTP. | — | R (QM5) |
| RNFM-05 | Comunicación con el back | Retrofit + OkHttp con corrutinas de Kotlin; JSON con kotlinx.serialization. | RNF-01 | R (QM5) |
| RNFM-06 | URL del backend | Configurable por variante de compilación. En desarrollo se prueba en un **celular físico por USB** con `adb reverse tcp:8080 tcp:8080`, así la app usa `http://localhost:8080` sin depender de la IP de la PC ni del firewall. En producción, la URL HTTPS que se defina. | RNF-06, RNF-20 | R (QM8) / P (adb reverse) |
| RNFM-07 | Seguridad de red | HTTP sin cifrar permitido **solo en la variante de desarrollo** (configuración de seguridad de red de Android); en producción, solo HTTPS. | RNF-06 | P |
| RNFM-08 | Token | Guardado en DataStore cifrado; nunca en registros (logs). La app no guarda contraseñas ni claves de Mercado Pago. | RNF-05, RNF-07 | R (QM5) |
| RNFM-09 | Lectura del QR | Cámara con CameraX + ML Kit (lector de códigos de barras), pidiendo el permiso de cámara solo al escanear. | RF-22 | R (QM5) |
| RNFM-10 | Imágenes | Carga y caché de las imágenes de los centros con Coil, optimizadas para móvil. | RNF-13 | R (QM5) |
| RNFM-17 | Herramientas | Proyecto creado y desarrollado con **Android Studio**; build con Gradle (Kotlin DSL). | — | R (QM1) / P (Kotlin DSL) |
| RNFM-18 | Nombres | Código en **español** (igual que el back); paquete e identificador de la app: `com.porfolio.reservaestetica.movil`. | — | R (QM3, QM4) |
| RNFM-11 | Importes | Los importes se manejan como `BigDecimal` (o texto), **nunca** como `Double`, y se muestran en pesos argentinos con formato `es-AR` (ej.: `$ 10.500,00`). | RNF-14 | R (ARS) / P (formato) |
| RNFM-12 | Fechas y horas | Formato ISO-8601 en la API (`2026-12-01`, `10:30:00`, `2026-12-01T10:30:00`) y hora de Argentina en pantalla. | RNF-14 | R |
| RNFM-13 | Errores | Mostrar el `mensaje` que devuelve el back y, en los formularios, el error de cada campo (`errores`). | — | P |
| RNFM-14 | Accesibilidad | Textos escalables, buen contraste y descripciones para lectores de pantalla (incluidas las imágenes). | RNF-15 | R |
| RNFM-15 | Privacidad | Cumplir la Ley 25.326: pedir solo los datos necesarios y mostrar la política de privacidad en el registro. | RNF-09 | R / P (pantalla) |
| RNFM-16 | Rendimiento | Las pantallas deben mostrar un indicador de carga y responder en menos de 2 s con el back en local. | RNF-10 | P |

## 4. Funciones que faltan en el backend

Para cumplir todos los requerimientos de la app, el back necesita lo siguiente. Se agregan al back **justo antes** de desarrollar la pantalla que las usa (QM7):

| # | Función | Para | Requerimiento |
|---|---|---|---|
| B1 | Asociar un cliente ya registrado a otro centro con su código QR | RFM-12 | RF-22d |
| B2 | Marcar un centro como principal | RFM-13 | RF-22d, RN-13 |
| B3 | Recuperar una sesión ausente pagando el 50 % | RFM-36 | RF-31d, RN-11 |
| B4 | Pago real con Mercado Pago (hoy solo simulado) | RFM-23 | RF-41 |
| B5 | Búsqueda de centros por cercanía (opcional) | RFM-14 | RF-33 |
