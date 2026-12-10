package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.porfolio.reservaestetica.movil.ui.componente.BotonSalida
import com.porfolio.reservaestetica.movil.ui.componente.BotonConfirmacion
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.ui.componente.obtenerColoresCampo

// Mostrar el formulario de inicio de sesión con email y contraseña (RFM-03)
@Composable
fun InicioSesionPantalla(
    // Acción para volver a la pantalla de acceso
    alVolver: () -> Unit,
    // ViewModel que maneja el formulario
    inicioSesionViewModel: InicioSesionViewModel = viewModel(factory = InicioSesionViewModel.fabrica)
) {
    // Estado actual del formulario
    val estado by inicioSesionViewModel.estado.collectAsState()

    // Indicar si la contraseña se muestra en texto visible (se conserva al girar el celular)
    var estaContrasenaVisible by rememberSaveable { mutableStateOf(false) }

    // Volver a la pantalla de acceso con el botón atrás del celular
    BackHandler(onBack = alVolver)

    // Armar la estructura de la pantalla respetando las barras del sistema
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) { margenes ->
        // Ubicar los campos y botones uno debajo del otro, con desplazamiento
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = stringResource(R.string.inicio_sesion_titulo),
                style = MaterialTheme.typography.titleMedium
            )

            // Campo del email, con el error del back si lo hay
            OutlinedTextField(
                value = estado.email,
                onValueChange = inicioSesionViewModel::cambiarEmail,
                label = { Text(stringResource(R.string.campo_email)) },
                isError = estado.erroresCampos.containsKey("email"),
                supportingText = estado.erroresCampos["email"]?.let { error -> { Text(error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                colors = obtenerColoresCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            // Campo de la contraseña, oculta o visible según el botón del ojo, con el error del back si lo hay
            OutlinedTextField(
                value = estado.contrasena,
                onValueChange = inicioSesionViewModel::cambiarContrasena,
                label = { Text(stringResource(R.string.campo_contrasena)) },
                isError = estado.erroresCampos.containsKey("contrasena"),
                supportingText = estado.erroresCampos["contrasena"]?.let { error -> { Text(error) } },
                // Mostrar u ocultar la contraseña al tocar el ojo
                trailingIcon = {
                    IconButton(onClick = { estaContrasenaVisible = !estaContrasenaVisible }) {
                        Icon(
                            painter = painterResource(
                                if (estaContrasenaVisible) R.drawable.ic_ocultar_contrasena
                                else R.drawable.ic_mostrar_contrasena
                            ),
                            contentDescription = stringResource(
                                if (estaContrasenaVisible) R.string.ocultar_contrasena
                                else R.string.mostrar_contrasena
                            )
                        )
                    }
                },
                visualTransformation = if (estaContrasenaVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                colors = obtenerColoresCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            // Mostrar el mensaje general del error (RNFM-13)
            estado.mensajeError?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.error)
            }

            // Mostrar el indicador de carga mientras se espera al back, o el botón de ingresar
            if (estado.estaCargando) {
                CircularProgressIndicator()
            } else {
                BotonConfirmacion(
                    texto = stringResource(R.string.inicio_sesion_boton),
                    alPulsar = inicioSesionViewModel::iniciarSesion,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            BotonSalida(
                texto = stringResource(R.string.volver),
                alPulsar = alVolver,
                modifier = Modifier.fillMaxWidth(),
                estaHabilitado = !estado.estaCargando
            )
        }
    }
}
