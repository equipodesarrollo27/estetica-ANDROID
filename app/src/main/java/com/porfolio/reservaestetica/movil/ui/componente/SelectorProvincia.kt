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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.modelo.ProvinciaDto

// Mostrar un desplegable para elegir la provincia (RF-34)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorProvincia(
    // Provincias que se pueden elegir
    provincias: List<ProvinciaDto>,
    // Provincia elegida, o null si todavía no eligió
    provinciaSeleccionada: ProvinciaDto?,
    // Acción al elegir una provincia
    alSeleccionar: (ProvinciaDto) -> Unit,
    // Modificador para ubicar el campo en la pantalla
    modifier: Modifier = Modifier
) {
    // Indicar si la lista de provincias está desplegada
    var estaMenuAbierto by rememberSaveable { mutableStateOf(false) }

    // Abrir o cerrar la lista al tocar el campo
    ExposedDropdownMenuBox(
        expanded = estaMenuAbierto,
        onExpandedChange = { estaMenuAbierto = it },
        modifier = modifier
    ) {
        // Campo de solo lectura que muestra la provincia elegida
        OutlinedTextField(
            value = provinciaSeleccionada?.nombre.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.campo_provincia)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = estaMenuAbierto) },
            singleLine = true,
            colors = obtenerColoresCampo(),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )

        // Lista de provincias
        ExposedDropdownMenu(expanded = estaMenuAbierto, onDismissRequest = { estaMenuAbierto = false }) {
            // Agregar una opción por provincia
            provincias.forEach { provincia ->
                DropdownMenuItem(
                    text = { Text(provincia.nombre) },
                    onClick = {
                        alSeleccionar(provincia)
                        estaMenuAbierto = false
                    }
                )
            }
        }
    }
}
