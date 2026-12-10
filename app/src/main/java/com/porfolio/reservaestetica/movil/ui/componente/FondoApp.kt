package com.porfolio.reservaestetica.movil.ui.componente

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.porfolio.reservaestetica.movil.R

// Guardar cuánto se oscurece la imagen de fondo para que se lean los textos claros del tema
private const val OPACIDAD_CAPA_OSCURA = 0.6f

// Dibujar la imagen de fondo de la app con una capa oscura y la pantalla encima
@Composable
fun FondoApp(
    // Pantalla que se dibuja sobre el fondo
    contenido: @Composable () -> Unit
) {
    // Apilar la imagen, la capa oscura y el contenido
    Box(modifier = Modifier.fillMaxSize()) {
        // Mostrar la imagen a pantalla completa, recortada sin deformarla (es decorativa: sin descripción)
        Image(
            painter = painterResource(R.drawable.fondo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Oscurecer la imagen para dar contraste al contenido
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = OPACIDAD_CAPA_OSCURA))
        )
        // Dibujar la pantalla actual encima del fondo
        contenido()
    }
}
