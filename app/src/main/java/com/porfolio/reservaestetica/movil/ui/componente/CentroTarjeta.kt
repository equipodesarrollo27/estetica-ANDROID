package com.porfolio.reservaestetica.movil.ui.componente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.modelo.CentroDto

// Mostrar un centro de la lista: nombre, categoría, dirección y si es el principal (RFM-10)
@Composable
fun CentroTarjeta(
    // Centro que se muestra en la tarjeta
    centroDto: CentroDto,
    // Acción al tocar la tarjeta (abre el detalle del centro)
    alPulsar: () -> Unit,
    // Tamaño y posición de la tarjeta
    modifier: Modifier = Modifier
) {
    // Texto de la categoría en español, o el valor del back si es uno desconocido
    val textoCategoria = when (centroDto.categoria) {
        "DAMAS" -> stringResource(R.string.categoria_damas)
        "CABALLEROS" -> stringResource(R.string.categoria_caballeros)
        "UNISEX" -> stringResource(R.string.categoria_unisex)
        else -> centroDto.categoria
    }

    // Armar la tarjeta, que se puede tocar, con los datos uno debajo del otro
    Card(onClick = alPulsar, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Mostrar el nombre y, a la derecha, la marca de centro principal
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = centroDto.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                if (centroDto.esPrincipal) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = stringResource(R.string.centro_principal),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(text = textoCategoria, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${centroDto.direccion}, ${centroDto.localidad}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
