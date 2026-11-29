package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.porfolio.reservaestetica.movil.R

// Mostrar la pantalla inicial provisoria con el nombre de la app, hasta tener el inicio de sesión
@Composable
fun BienvenidaPantalla() {
    // Armar la estructura de la pantalla respetando las barras del sistema
    Scaffold(modifier = Modifier.fillMaxSize()) { margenes ->
        // Centrar el nombre de la app en el espacio disponible
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}
