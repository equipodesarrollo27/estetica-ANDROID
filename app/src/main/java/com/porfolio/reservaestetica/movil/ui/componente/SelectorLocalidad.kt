package com.porfolio.reservaestetica.movil.ui.componente

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.modelo.LocalidadDto
import com.porfolio.reservaestetica.movil.ui.formato.formatearLocalidad
import com.porfolio.reservaestetica.movil.ui.formato.quitarAcentos

// Cantidad máxima de localidades que se muestran en la lista mientras se escribe
private const val MAXIMO_LOCALIDADES_MOSTRADAS = 50

// Mostrar un campo con búsqueda para elegir la localidad de la provincia elegida (RF-34)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorLocalidad(
    // Localidades de la provincia elegida
    localidades: List<LocalidadDto>,
    // Texto escrito en el campo para filtrar
    textoLocalidad: String,
    // Acción al escribir en el campo
    alCambiarTexto: (String) -> Unit,
    // Acción al elegir una localidad de la lista
    alSeleccionar: (LocalidadDto) -> Unit,
    // Indicar si ya hay una provincia elegida (sin provincia el campo queda deshabilitado)
    estaHabilitado: Boolean,
    // Mensaje de error del back para el campo, o null si no hay
    error: String?,
    // Modificador para ubicar el campo en la pantalla
    modifier: Modifier = Modifier
) {
    // Indicar si la lista de localidades está desplegada
    var estaMenuAbierto by rememberSaveable { mutableStateOf(false) }

    // Administrador del foco, para cerrar el teclado al elegir una localidad
    val administradorFoco = LocalFocusManager.current

    // Nombres que se repiten en la provincia, para mostrar su partido y poder distinguirlos
    val nombresRepetidos = remember(localidades) {
        localidades.groupingBy { localidad -> localidad.nombre }.eachCount()
            .filterValues { cantidad -> cantidad > 1 }.keys
    }

    // Localidades que contienen el texto escrito (sin distinguir mayúsculas ni acentos), hasta el máximo
    val localidadesFiltradas = remember(localidades, textoLocalidad) {
        // Texto escrito sin acentos ni espacios a los costados
        val textoBuscado = quitarAcentos(textoLocalidad.trim())
        localidades.filter { localidad -> quitarAcentos(localidad.nombre).contains(textoBuscado, ignoreCase = true) }
            .take(MAXIMO_LOCALIDADES_MOSTRADAS)
    }

    // Abrir o cerrar la lista al tocar el campo
    ExposedDropdownMenuBox(
        expanded = estaMenuAbierto && estaHabilitado,
        onExpandedChange = { estaMenuAbierto = it },
        modifier = modifier
    ) {
        // Campo donde se escribe para filtrar y se muestra la localidad elegida
        OutlinedTextField(
            value = textoLocalidad,
            onValueChange = { texto ->
                alCambiarTexto(texto)
                estaMenuAbierto = true
            },
            enabled = estaHabilitado,
            label = { Text(stringResource(R.string.campo_localidad)) },
            placeholder = if (estaHabilitado) null else {
                { Text(stringResource(R.string.elegir_provincia_primero)) }
            },
            isError = error != null,
            supportingText = error?.let { mensaje -> { Text(mensaje) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = estaMenuAbierto) },
            singleLine = true,
            colors = obtenerColoresCampo(),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, estaHabilitado)
                .fillMaxWidth()
        )

        // Lista de localidades filtradas
        ExposedDropdownMenu(
            expanded = estaMenuAbierto && estaHabilitado,
            onDismissRequest = { estaMenuAbierto = false }
        ) {
            // Avisar si ninguna localidad coincide con lo escrito
            if (localidadesFiltradas.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.localidad_sin_resultados)) },
                    onClick = { estaMenuAbierto = false },
                    enabled = false
                )
            }
            // Agregar una opción por localidad, con el partido si el nombre se repite
            localidadesFiltradas.forEach { localidad ->
                DropdownMenuItem(
                    text = { Text(formatearLocalidad(localidad, localidad.nombre in nombresRepetidos)) },
                    onClick = {
                        alSeleccionar(localidad)
                        estaMenuAbierto = false
                        // Sacar el foco del campo para cerrar el teclado y no seguir escribiendo en el medio del nombre
                        administradorFoco.clearFocus()
                    }
                )
            }
        }
    }
}
