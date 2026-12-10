package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.porfolio.reservaestetica.movil.ui.componente.BotonAccion
import com.porfolio.reservaestetica.movil.ui.componente.BotonConfirmacion
import com.porfolio.reservaestetica.movil.ui.componente.BotonSalida
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.ui.formato.armarUrlImagen
import com.porfolio.reservaestetica.movil.ui.formato.formatearHora
import com.porfolio.reservaestetica.movil.ui.formato.formatearImporte

// Mostrar el detalle de un centro: datos, imágenes, servicios con precio y duración, y horarios (RFM-11)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CentroPantalla(
    // Identificador del centro que se muestra
    centroId: Long,
    // Acción para volver a la lista de centros
    alVolver: () -> Unit,
    // ViewModel que trae el centro
    centroViewModel: CentroViewModel = viewModel(factory = CentroViewModel.fabrica)
) {
    // Estado actual del detalle
    val estado by centroViewModel.estado.collectAsState()
    // Nombres de los días de la semana, de lunes (1) a domingo (7)
    val diasSemana = stringArrayResource(R.array.dias_semana)

    // Pedir el centro al abrir la pantalla o si cambia el centro elegido
    LaunchedEffect(centroId) {
        centroViewModel.cargarCentro(centroId)
    }

    // Volver a la lista con el botón atrás del celular
    BackHandler(onBack = alVolver)

    // Armar la pantalla con la barra superior, el nombre del centro y el botón de volver
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = estado.centro?.nombre.orEmpty(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    BotonSalida(
                        texto = stringResource(R.string.volver),
                        alPulsar = alVolver
                    )
                }
            )
        }
    ) { margenes ->
        // Centro ya cargado, para usarlo sin repetir la comprobación de null
        val centro = estado.centro
        // Mostrar la carga, el error o el detalle del centro
        when {
            // Esperar la respuesta del back
            estado.estaCargando -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(margenes),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            // Mostrar el error con el botón para volver a pedir el centro (RNFM-13)
            estado.mensajeError != null || centro == null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(margenes)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = estado.mensajeError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                BotonAccion(
                    texto = stringResource(R.string.reintentar),
                    alPulsar = { centroViewModel.cargarCentro(centroId) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            // Mostrar el detalle completo con desplazamiento
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = margenes.calculateTopPadding() + 8.dp,
                    bottom = margenes.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mostrar la galería de imágenes con desplazamiento horizontal
                if (centro.imagenes.isNotEmpty()) {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(centro.imagenes, key = { _, imagen -> imagen.id }) { indice, imagen ->
                                AsyncImage(
                                    model = armarUrlImagen(imagen.url),
                                    contentDescription = stringResource(
                                        R.string.centro_imagen_descripcion,
                                        indice + 1,
                                        centro.nombre
                                    ),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 280.dp, height = 180.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                )
                            }
                        }
                    }
                }

                // Mostrar los datos del centro
                item {
                    // Texto de la categoría en español, o el valor del back si es uno desconocido
                    val textoCategoria = when (centro.categoria) {
                        "DAMAS" -> stringResource(R.string.categoria_damas)
                        "CABALLEROS" -> stringResource(R.string.categoria_caballeros)
                        "UNISEX" -> stringResource(R.string.categoria_unisex)
                        else -> centro.categoria
                    }
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = centro.nombre, style = MaterialTheme.typography.headlineSmall)
                        Text(text = textoCategoria, style = MaterialTheme.typography.bodyMedium)
                        Text(text = centro.direccion, style = MaterialTheme.typography.bodyMedium)
                        Text(text = centro.localidad, style = MaterialTheme.typography.bodyMedium)
                        Text(text = centro.telefono, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // Ofrecer agregar el centro a "Mis centros" si llegó desde la búsqueda y no está asociado (RF-22d)
                if (!centro.estaAsociado) {
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Mostrar el indicador mientras se agrega, o el botón
                            if (estado.estaAsociando) {
                                CircularProgressIndicator()
                            } else {
                                BotonConfirmacion(
                                    texto = stringResource(R.string.centro_agregar),
                                    alPulsar = centroViewModel::asociar,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            // Mostrar el error al agregar, si lo hubo
                            estado.mensajeErrorAsociacion?.let { mensaje ->
                                Text(text = mensaje, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                // Mostrar el título de los servicios
                item {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Text(
                        text = stringResource(R.string.centro_servicios),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
                    )
                }

                // Mostrar cada servicio con su duración y su precio, o el aviso si no hay
                if (centro.servicios.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.centro_sin_servicios),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    items(centro.servicios, key = { servicio -> servicio.id }) { servicio ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = servicio.nombre, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = stringResource(R.string.centro_duracion_minutos, servicio.duracionMinutos),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = formatearImporte(servicio.precio),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                // Mostrar el título de los horarios
                item {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Text(
                        text = stringResource(R.string.centro_horarios),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
                    )
                }

                // Mostrar las franjas agrupadas por día (el back ya las manda ordenadas), o el aviso si no hay
                if (centro.horarios.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.centro_sin_horarios),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    // Franjas de atención agrupadas por número de día
                    val horariosPorDia = centro.horarios.groupBy { horario -> horario.diaSemana }
                    items(horariosPorDia.entries.toList(), key = { dia -> dia.key }) { dia ->
                        // Franjas del día escritas como "09:00 a 13:00", separadas por coma
                        val franjas = dia.value.map { horario ->
                            stringResource(
                                R.string.centro_horario_franja,
                                formatearHora(horario.horaApertura),
                                formatearHora(horario.horaCierre)
                            )
                        }.joinToString(", ")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = diasSemana.getOrElse(dia.key - 1) { dia.key.toString() },
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Text(text = franjas, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}
