# ReservaEstetica Móvil — Contrato con la API del backend

> Relevado del código del backend (`D:\Documentos\Porfolio\ReservaEstetica`) el 29/11/2026.
> Si el back cambia un endpoint o un DTO, hay que actualizar este documento.

## 1. Datos generales

| Tema | Valor |
|---|---|
| URL base en local | `http://localhost:8080` en la PC · `http://10.0.2.2:8080` desde el emulador de Android |
| Formato | JSON (`Content-Type: application/json`) |
| Autenticación | `Authorization: Bearer <token>` en todas las rutas, salvo `/api/autenticacion/**` e `/imagenes/**` |
| Rol requerido | `CLIENTE` en `/api/centros/**` y `/api/reservas/**` |
| Vencimiento del token | 60 minutos por defecto (variable `JWT_EXPIRACION_MINUTOS` del back) |
| Espera para pagar | 10 minutos por defecto (variable `MINUTOS_ESPERA_PAGO` del back) |
| Fechas | `LocalDate` → `"2026-12-01"` · `LocalTime` → `"10:30:00"` · `LocalDateTime` → `"2026-12-01T10:30:00"` |
| Importes | Números decimales (`BigDecimal` en el back), en pesos argentinos |

### Respuesta de error (todas las rutas)

```json
{
  "estado": 400,
  "mensaje": "Los datos enviados no son válidos",
  "errores": { "email": "El email no tiene un formato válido" }
}
```

`errores` solo aparece en los errores de validación (400). Otros códigos: **401** credenciales o token inválido, **404** no existe o no es del cliente, **409** dato repetido (ej.: email ya registrado), **413** archivo muy grande.

## 2. Autenticación (pública)

| Método y ruta | Cuerpo | Respuesta |
|---|---|---|
| `POST /api/autenticacion/registro` | `RegistroDto` | **201** `TokenDto` |
| `POST /api/autenticacion/inicio-sesion` | `InicioSesionDto` | **200** `TokenDto` |

- **RegistroDto:** `email` (obligatorio, hasta 150), `contrasena` (obligatoria), `nombre` (hasta 80), `apellido` (hasta 80), `telefono` (hasta 30), `codigoQr` (opcional, hasta 100: el texto leído del QR del centro).
- **InicioSesionDto:** `email`, `contrasena`.
- **TokenDto:** `token`, `rol`.

## 3. Centros (rol CLIENTE)

| Método y ruta | Respuesta |
|---|---|
| `GET /api/centros` | Lista de `CentroDto` |
| `GET /api/centros/{id}` | `CentroDto` |
| `GET /imagenes/...` (pública) | Archivo de imagen; la ruta viene en `imagenes[].url` |

- **CentroDto:** `id`, `nombre`, `categoria` (`DAMAS` · `CABALLEROS` · `UNISEX`), `direccion`, `localidad`, `telefono`, `esPrincipal`, `imagenes` (`id`, `url`, `orden`), `servicios` (`id`, `nombre`, `precio`, `duracionMinutos`, `activo`), `horarios` (`HorarioAtencionDto`).

## 4. Reservas y pago (rol CLIENTE)

| Método y ruta | Cuerpo | Respuesta |
|---|---|---|
| `POST /api/reservas/cotizacion` | `ReservaSolicitudDto` | **200** `ReservaCotizacionDto` |
| `POST /api/reservas` | `ReservaSolicitudDto` | **201** `ReservaDto` (estado `PENDIENTE_PAGO`) |
| `GET /api/reservas` | — | Lista de `ReservaDto` |
| `GET /api/reservas/{id}` | — | `ReservaDto` |
| `GET /api/reservas/{id}/sesiones` | — | Lista de `SesionDto` |
| `POST /api/reservas/{id}/pago-simulado` | — | `ReservaDto` (estado `CONFIRMADA`) — temporal, hasta Mercado Pago |

- **ReservaSolicitudDto:** `establecimientoId`, `tipo` (`UNICA` · `PLAN`), `frecuencia` (`SEMANAL` · `QUINCENAL` · `MENSUAL`, solo para `PLAN`), `fechaInicio`, `hora`, `meses` (1 a 6, solo para `PLAN`), `servicioIds` (al menos uno).
- **ReservaCotizacionDto:** `cantidadSesiones`, `fechas`, `montoLista`, `porcentajeDescuento`, `montoDescuento`, `montoTotal`.
- **ReservaDto:** `id`, `establecimientoId`, `establecimientoNombre`, `tipo`, `frecuencia`, `diaSemana` (1 = lunes … 7 = domingo), `hora`, `fechaInicio`, `fechaFin`, `cantidadSesiones`, `montoLista`, `porcentajeDescuento`, `montoTotal`, `estado` (`PENDIENTE_PAGO` · `CONFIRMADA` · `CANCELADA` · `FINALIZADA`), `fechaCreacion`, `servicios` (`servicioId`, `nombre`, `precio`), `sesionesRestantes`, `proximaSesion`.
- **SesionDto:** `id`, `fechaHora`, `fechaHoraOriginal`, `estado` (`PROGRAMADA` · `REPROGRAMADA` · `ATENDIDA` · `AUSENTE` · `CANCELADA`), `valor`, `esRecupero`.

## 5. Reprogramación (rol CLIENTE)

| Método y ruta | Cuerpo | Respuesta |
|---|---|---|
| `GET /api/reservas/{reservaId}/sesiones/{sesionId}/horarios-libres` | — | Horarios con cupo a los que se puede mover la sesión |
| `POST /api/reservas/{reservaId}/sesiones/{sesionId}/reprogramacion` | `ReprogramacionDto` | `ReprogramacionResultadoDto` |
| `POST /api/reservas/{reservaId}/sesiones/pasar-al-final` | `SesionSeleccionDto` | Sesiones movidas |

- **ReprogramacionDto:** `fechaHora`.
- **ReprogramacionResultadoDto:** `sesion` (`SesionDto`), `montoPenalidad` (mayor a 0 si se reprogramó dentro de las 48 h).
- **SesionSeleccionDto:** `sesionIds` (al menos una).

## 6. Cancelación y reintegros (rol CLIENTE)

| Método y ruta | Cuerpo | Respuesta |
|---|---|---|
| `POST /api/reservas/{reservaId}/cancelacion` | — | **201** `ReintegroDto` |
| `POST /api/reservas/{reservaId}/sesiones/cancelacion` | `SesionSeleccionDto` | **201** reintegros |
| `GET /api/reservas/{reservaId}/reintegros` | — | Lista de `ReintegroDto` |

- **ReintegroDto:** `id`, `montoBase`, `porcentajePenalizacion`, `montoPenalizacion`, `comisionRetenida`, `montoDevuelto`, `estado`, `fecha`.
