package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Recibir una franja de atención del centro; igual al HorarioAtencionDto del back
@Serializable
data class HorarioAtencionDto(
    // Identificador de la franja
    val id: Long,
    // Día de la semana: 1 = lunes … 7 = domingo
    val diaSemana: Int,
    // Hora de apertura en formato ISO-8601 (ej.: "09:00:00")
    val horaApertura: String,
    // Hora de cierre en formato ISO-8601 (ej.: "18:00:00")
    val horaCierre: String,
    // Cantidad de turnos que se atienden a la vez en la franja
    val capacidad: Int
)
