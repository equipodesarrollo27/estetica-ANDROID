package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.ui.componente.BotonSalida
import com.porfolio.reservaestetica.movil.ui.componente.CentroTarjeta
import com.porfolio.reservaestetica.movil.ui.componente.SelectorCategoria
import com.porfolio.reservaestetica.movil.ui.componente.SelectorLocalidad
import com.porfolio.reservaestetica.movil.ui.componente.SelectorProvincia

// Buscar centros por provincia, localidad y categoría; arranca con la localidad del cliente (RFM-14, RF-33, RF-34)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CentroBusquedaPantalla(
    // Acción para volver a la lista de centros del cliente
    alVolver: () -> Unit,
    // Acción que recibe el id del centro tocado y abre su detalle
    alSeleccionarCentro: (Long) -> Unit,
    // ViewModel que maneja la búsqueda
    centroBusquedaViewModel: CentroBusquedaViewModel = viewModel(factory = CentroBusquedaViewModel.fabrica)
) {
    // Estado actual de la búsqueda
    val estado by centroBusquedaViewModel.estado.collectAsState()

    // Preparar la búsqueda cada vez que se abre la pantalla
    LaunchedEffect(Unit) {
        centroBusquedaViewModel.cargarUbicacionInicial()
    }

    // Volver a la lista con el botón atrás del celular
    BackHandler(onBack = alVolver)

    // Armar la pantalla con la barra superior y el botón de volver
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.buscar_centros)) },
                navigationIcon = {
                    BotonSalida(texto = stringResource(R.string.volver), alPulsar = alVolver)
                }
            )
        }
    ) { margenes ->
        // Mostrar los filtros arriba y debajo los resultados, todo con desplazamiento
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = margenes.calculateTopPadding() + 8.dp,
                bottom = margenes.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Elegir la provincia
            item {
                SelectorProvincia(
                    provincias = estado.provincias,
                    provinciaSeleccionada = estado.provinciaSeleccionada,
                    alSeleccionar = { provincia -> centroBusquedaViewModel.seleccionarProvincia(provincia) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Elegir la localidad escribiendo para filtrar
            item {
                SelectorLocalidad(
                    localidades = estado.localidades,
                    textoLocalidad = estado.textoLocalidad,
                    alCambiarTexto = centroBusquedaViewModel::cambiarTextoLocalidad,
                    alSeleccionar = centroBusquedaViewModel::seleccionarLocalidad,
                    estaHabilitado = estado.provinciaSeleccionada != null,
                    error = null,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Filtrar por categoría
            item {
                SelectorCategoria(
                    categoriaSeleccionada = estado.categoriaSeleccionada,
                    alSeleccionar = centroBusquedaViewModel::seleccionarCategoria,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Mostrar la carga, el error, los avisos o los centros encontrados
            when {
                // Esperar la respuesta del back
                estado.estaCargando -> item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                // Mostrar el error (RNFM-13)
                estado.mensajeError != null -> item {
                    Text(
                        text = estado.mensajeError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                // Pedir que elija una localidad antes de buscar
                !estado.haBuscado -> item {
                    Text(
                        text = stringResource(R.string.busqueda_elegir_localidad),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                // Avisar que no hay centros con esos filtros
                estado.centros.isEmpty() -> item {
                    Text(
                        text = stringResource(R.string.busqueda_sin_resultados),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                // Mostrar los centros encontrados
                else -> items(estado.centros, key = { centroDto -> centroDto.id }) { centroDto ->
                    CentroTarjeta(centroDto = centroDto, alPulsar = { alSeleccionarCentro(centroDto.id) })
                }
            }
        }
    }
}
