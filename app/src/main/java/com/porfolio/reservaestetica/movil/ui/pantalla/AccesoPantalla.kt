package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.ui.componente.BotonAccion

// Mostrar la pantalla de entrada sin sesión: acceder, registrarse o cargar el QR del centro
@Composable
fun AccesoPantalla(
    // Acción para ir al inicio de sesión (RFM-03)
    alPulsarAcceder: () -> Unit,
    // Acción para ir al formulario de registro sin QR (RFM-01)
    alPulsarRegistrarse: () -> Unit,
    // Acción para escanear el QR del centro antes del registro (RFM-02)
    alPulsarCargarQr: () -> Unit
) {
    // Armar la estructura de la pantalla respetando las barras del sistema
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) { margenes ->
        // Ubicar el nombre de la app y los botones uno debajo del otro, en el tercio superior
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dejar arriba una parte del espacio libre (1 de 4)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium
            )
            BotonAccion(
                texto = stringResource(R.string.acceso_boton_acceder),
                alPulsar = alPulsarAcceder,
                modifier = Modifier.fillMaxWidth()
            )
            BotonAccion(
                texto = stringResource(R.string.acceso_boton_registrarse),
                alPulsar = alPulsarRegistrarse,
                modifier = Modifier.fillMaxWidth()
            )
            BotonAccion(
                texto = stringResource(R.string.acceso_boton_cargar_qr),
                alPulsar = alPulsarCargarQr,
                modifier = Modifier.fillMaxWidth()
            )
            // Dejar abajo el resto del espacio libre (3 de 4)
            Spacer(modifier = Modifier.weight(3f))
        }
    }
}
