package com.porfolio.reservaestetica.movil.ui.componente

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.porfolio.reservaestetica.movil.ui.tema.ANCHO_BORDE_BOTON
import com.porfolio.reservaestetica.movil.ui.tema.AZUL_BORDE_BOTON
import com.porfolio.reservaestetica.movil.ui.tema.ROJO_BOTON

// Mostrar un botón de acción común: color principal del tema con borde azul
@Composable
fun BotonAccion(
    // Texto que muestra el botón
    texto: String,
    // Acción al tocar el botón
    alPulsar: () -> Unit,
    // Tamaño o posición del botón
    modifier: Modifier = Modifier,
    // Indicar si el botón se puede tocar
    estaHabilitado: Boolean = true
) {
    Button(
        onClick = alPulsar,
        modifier = modifier,
        enabled = estaHabilitado,
        border = BorderStroke(ANCHO_BORDE_BOTON, AZUL_BORDE_BOTON)
    ) {
        Text(text = texto)
    }
}

// Mostrar un botón para volver o salir: fondo rojo y letras blancas
@Composable
fun BotonSalida(
    // Texto que muestra el botón
    texto: String,
    // Acción al tocar el botón
    alPulsar: () -> Unit,
    // Tamaño o posición del botón
    modifier: Modifier = Modifier,
    // Indicar si el botón se puede tocar
    estaHabilitado: Boolean = true
) {
    Button(
        onClick = alPulsar,
        modifier = modifier,
        enabled = estaHabilitado,
        colors = ButtonDefaults.buttonColors(containerColor = ROJO_BOTON, contentColor = Color.White)
    ) {
        Text(text = texto)
    }
}

// Mostrar un botón para confirmar o guardar: fondo blanco y letras rojas
@Composable
fun BotonConfirmacion(
    // Texto que muestra el botón
    texto: String,
    // Acción al tocar el botón
    alPulsar: () -> Unit,
    // Tamaño o posición del botón
    modifier: Modifier = Modifier,
    // Indicar si el botón se puede tocar
    estaHabilitado: Boolean = true
) {
    Button(
        onClick = alPulsar,
        modifier = modifier,
        enabled = estaHabilitado,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ROJO_BOTON)
    ) {
        Text(text = texto)
    }
}
