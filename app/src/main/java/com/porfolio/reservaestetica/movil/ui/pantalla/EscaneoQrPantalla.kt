package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.porfolio.reservaestetica.movil.ui.componente.BotonSalida
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.ui.componente.LectorQr

// Mostrar el lector del QR del centro, que lleva al registro con el código cargado (RFM-02)
@Composable
fun EscaneoQrPantalla(
    // Acción que recibe el código leído y pasa al formulario de registro
    alLeerCodigo: (String) -> Unit,
    // Acción para volver a la pantalla de acceso
    alVolver: () -> Unit
) {
    // Volver a la pantalla de acceso con el botón atrás del celular
    BackHandler(onBack = alVolver)

    // Armar la estructura de la pantalla respetando las barras del sistema
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) { margenes ->
        // Ubicar el título, la indicación, la cámara y el botón de volver
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.escaneo_qr_titulo),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(text = stringResource(R.string.escaneo_qr_indicacion))
            LectorQr(
                alLeerCodigo = alLeerCodigo,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            BotonSalida(
                texto = stringResource(R.string.volver),
                alPulsar = alVolver,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
