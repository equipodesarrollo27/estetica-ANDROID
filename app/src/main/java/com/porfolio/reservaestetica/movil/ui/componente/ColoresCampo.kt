package com.porfolio.reservaestetica.movil.ui.componente

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.porfolio.reservaestetica.movil.ui.tema.AZUL_BORDE_BOTON
import com.porfolio.reservaestetica.movil.ui.tema.GRIS_TEXTO_CAMPO

// Devolver los colores de los campos de texto: fondo blanco, texto negro y detalles en gris y azul
@Composable
fun obtenerColoresCampo(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    // Fondo blanco para que el campo se distinga sobre la imagen
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    errorContainerColor = Color.White,
    // Texto escrito en negro
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    errorTextColor = Color.Black,
    // Cursor en el azul de los botones
    cursorColor = AZUL_BORDE_BOTON,
    // Borde gris en reposo y azul al escribir
    focusedBorderColor = AZUL_BORDE_BOTON,
    unfocusedBorderColor = GRIS_TEXTO_CAMPO,
    // Etiqueta gris en reposo y azul al escribir
    focusedLabelColor = AZUL_BORDE_BOTON,
    unfocusedLabelColor = GRIS_TEXTO_CAMPO,
    // Ícono del ojo de la contraseña en gris
    focusedTrailingIconColor = GRIS_TEXTO_CAMPO,
    unfocusedTrailingIconColor = GRIS_TEXTO_CAMPO,
    errorTrailingIconColor = GRIS_TEXTO_CAMPO
)
