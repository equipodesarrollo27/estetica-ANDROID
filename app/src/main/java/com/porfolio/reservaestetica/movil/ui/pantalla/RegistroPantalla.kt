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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.porfolio.reservaestetica.movil.ui.componente.BotonSalida
import com.porfolio.reservaestetica.movil.ui.componente.BotonConfirmacion
import com.porfolio.reservaestetica.movil.ui.componente.SelectorLocalidad
import com.porfolio.reservaestetica.movil.ui.componente.SelectorProvincia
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

// Mostrar el formulario de registro del cliente, con el código del QR si se escaneó (RFM-01, RFM-02)
@Composable
fun RegistroPantalla(
    // Código leído del QR del centro, o vacío si el cliente se registra sin QR
    codigoQr: String,
    // Acción para volver a la pantalla de acceso
    alVolver: () -> Unit,
    // ViewModel que maneja el formulario
    registroViewModel: RegistroViewModel = viewModel(factory = RegistroViewModel.fabrica)
) {
    // Estado actual del formulario
    val estado by registroViewModel.estado.collectAsState()

    // Indicar si la contraseña se muestra en texto visible (se conserva al girar el celular)
    var estaContrasenaVisible by rememberSaveable { mutableStateOf(false) }

    // Pasar al ViewModel el código del QR recibido
    LaunchedEffect(codigoQr) {
        registroViewModel.asignarCodigoQr(codigoQr)
    }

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
                text = stringResource(R.string.registro_titulo),
                style = MaterialTheme.typography.headlineSmall
            )

            // Campo del email, con el error del back si lo hay
            OutlinedTextField(
                value = estado.email,
                onValueChange = registroViewModel::cambiarEmail,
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
                onValueChange = registroViewModel::cambiarContrasena,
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

            // Campo del nombre, con el error del back si lo hay
            OutlinedTextField(
                value = estado.nombre,
                onValueChange = registroViewModel::cambiarNombre,
                label = { Text(stringResource(R.string.campo_nombre)) },
                isError = estado.erroresCampos.containsKey("nombre"),
                supportingText = estado.erroresCampos["nombre"]?.let { error -> { Text(error) } },
                singleLine = true,
                colors = obtenerColoresCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            // Campo del apellido, con el error del back si lo hay
            OutlinedTextField(
                value = estado.apellido,
                onValueChange = registroViewModel::cambiarApellido,
                label = { Text(stringResource(R.string.campo_apellido)) },
                isError = estado.erroresCampos.containsKey("apellido"),
                supportingText = estado.erroresCampos["apellido"]?.let { error -> { Text(error) } },
                singleLine = true,
                colors = obtenerColoresCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            // Campo del teléfono para los recordatorios por WhatsApp (RFM-40)
            OutlinedTextField(
                value = estado.telefono,
                onValueChange = registroViewModel::cambiarTelefono,
                label = { Text(stringResource(R.string.campo_telefono)) },
                isError = estado.erroresCampos.containsKey("telefono"),
                supportingText = estado.erroresCampos["telefono"]?.let { error -> { Text(error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = obtenerColoresCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            // Elegir la provincia del cliente (RF-34)
            SelectorProvincia(
                provincias = estado.provincias,
                provinciaSeleccionada = estado.provinciaSeleccionada,
                alSeleccionar = registroViewModel::seleccionarProvincia,
                modifier = Modifier.fillMaxWidth()
            )

            // Elegir la localidad del cliente escribiendo para filtrar, con el error del back si lo hay (RF-34)
            SelectorLocalidad(
                localidades = estado.localidades,
                textoLocalidad = estado.textoLocalidad,
                alCambiarTexto = registroViewModel::cambiarTextoLocalidad,
                alSeleccionar = registroViewModel::seleccionarLocalidad,
                estaHabilitado = estado.provinciaSeleccionada != null,
                error = estado.erroresCampos["localidadId"],
                modifier = Modifier.fillMaxWidth()
            )

            // Mostrar el mensaje general del error y el del código QR (RNFM-13)
            estado.mensajeError?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.error)
            }
            estado.erroresCampos["codigoQr"]?.let { error ->
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }

            // Mostrar el indicador de carga mientras se espera al back, o el botón de registrarse
            if (estado.estaCargando) {
                CircularProgressIndicator()
            } else {
                BotonConfirmacion(
                    texto = stringResource(R.string.registro_boton),
                    alPulsar = registroViewModel::registrar,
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
