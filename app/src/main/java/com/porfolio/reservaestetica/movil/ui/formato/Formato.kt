package com.porfolio.reservaestetica.movil.ui.formato

import com.porfolio.reservaestetica.movil.BuildConfig
import com.porfolio.reservaestetica.movil.modelo.LocalidadDto
import java.math.BigDecimal
import java.text.Normalizer
import java.text.NumberFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// Mostrar un importe en pesos argentinos con formato es-AR, por ejemplo "$ 10.500,00" (RNFM-11)
fun formatearImporte(importe: BigDecimal): String {
    // Formateador de moneda de Argentina (separador de miles "." y decimales ",")
    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR"))
    return formatoMoneda.format(importe)
}

// Mostrar una hora ISO-8601 de la API ("09:00:00") como "09:00" (RNFM-12)
fun formatearHora(hora: String): String =
    runCatching { LocalTime.parse(hora).format(DateTimeFormatter.ofPattern("HH:mm")) }
        .getOrDefault(hora)

// Mostrar una localidad con su partido solo cuando otra de la provincia se llama igual,
// por ejemplo "San José — Coronel Suárez" (RF-34)
fun formatearLocalidad(localidad: LocalidadDto, esNombreRepetido: Boolean): String =
    if (esNombreRepetido) "${localidad.nombre} — ${localidad.departamento}" else localidad.nombre

// Quitar las tildes y diéresis de un texto para comparar sin acentos, por ejemplo "José" → "Jose" (RF-34)
fun quitarAcentos(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

// Armar la dirección completa de una imagen del back a partir de su ruta ("/imagenes/foto.jpg")
fun armarUrlImagen(url: String): String =
    if (url.startsWith("http://") || url.startsWith("https://")) {
        url
    } else {
        BuildConfig.URL_BASE_API.trimEnd('/') + "/" + url.trimStart('/')
    }
