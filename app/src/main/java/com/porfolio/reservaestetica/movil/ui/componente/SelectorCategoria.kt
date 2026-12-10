package com.porfolio.reservaestetica.movil.ui.componente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.ui.tema.AZUL_BORDE_BOTON

// Mostrar fichas para filtrar por categoría: Todas, Damas, Caballeros o Unisex (RFM-14)
@Composable
fun SelectorCategoria(
    // Categoría elegida (DAMAS, CABALLEROS o UNISEX), o null para todas
    categoriaSeleccionada: String?,
    // Acción al elegir una categoría (null = todas)
    alSeleccionar: (String?) -> Unit,
    // Modificador para ubicar las fichas en la pantalla
    modifier: Modifier = Modifier
) {
    // Ubicar las fichas una al lado de la otra
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Agregar una ficha por opción, con el valor que se manda al back y su texto
        listOf(
            null to R.string.categoria_todas,
            "DAMAS" to R.string.categoria_damas,
            "CABALLEROS" to R.string.categoria_caballeros,
            "UNISEX" to R.string.categoria_unisex
        ).forEach { (categoria, idTexto) ->
            FilterChip(
                selected = categoriaSeleccionada == categoria,
                onClick = { alSeleccionar(categoria) },
                label = { Text(stringResource(idTexto)) },
                // Fondo blanco para que se lea sobre la imagen; la elegida en el azul de los botones
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    labelColor = Color.Black,
                    selectedContainerColor = AZUL_BORDE_BOTON,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}
