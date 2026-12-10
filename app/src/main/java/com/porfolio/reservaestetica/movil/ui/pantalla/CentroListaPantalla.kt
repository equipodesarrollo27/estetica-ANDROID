package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.foundation.layout.fillMaxWidth
import com.porfolio.reservaestetica.movil.ui.componente.BotonAccion
import com.porfolio.reservaestetica.movil.ui.componente.BotonSalida
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.porfolio.reservaestetica.movil.R
import com.porfolio.reservaestetica.movil.ui.componente.CentroTarjeta

// Mostrar los centros del cliente, con el principal primero y destacado (RFM-10)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CentroListaPantalla(
    // Acción para cerrar la sesión (RFM-06)
    alCerrarSesion: () -> Unit,
    // Acción que recibe el id del centro tocado y abre su detalle (RFM-11)
    alSeleccionarCentro: (Long) -> Unit,
    // Acción para abrir la búsqueda de centros por localidad (RFM-14)
    alBuscarCentros: () -> Unit,
    // ViewModel que trae los centros
    centroListaViewModel: CentroListaViewModel = viewModel(factory = CentroListaViewModel.fabrica)
) {
    // Estado actual de la lista
    val estado by centroListaViewModel.estado.collectAsState()

    // Pedir los centros cada vez que se abre la pantalla (por si cambió el usuario de la sesión)
    LaunchedEffect(Unit) {
        centroListaViewModel.cargarCentros()
    }

    // Armar la pantalla con la barra superior y el botón de cerrar sesión
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.centros_titulo)) },
                actions = {
                    BotonSalida(
                        texto = stringResource(R.string.cerrar_sesion),
                        alPulsar = alCerrarSesion
                    )
                }
            )
        },
        // Botón fijo abajo para buscar centros por localidad (RFM-14)
        bottomBar = {
            BotonAccion(
                texto = stringResource(R.string.buscar_centros),
                alPulsar = alBuscarCentros,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    ) { margenes ->
        // Mostrar la carga, el error, el aviso de lista vacía o la lista de centros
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
            // Mostrar el error con el botón para volver a pedir los centros (RNFM-13)
            estado.mensajeError != null -> Column(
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
                    alPulsar = centroListaViewModel::cargarCentros,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            // Avisar que el cliente no está asociado a ningún centro
            estado.centros.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(margenes)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = stringResource(R.string.centros_vacio), textAlign = TextAlign.Center)
            }
            // Mostrar los centros en el orden que manda el back (el principal primero)
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = margenes.calculateTopPadding() + 8.dp,
                    bottom = margenes.calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(estado.centros, key = { centroDto -> centroDto.id }) { centroDto ->
                    CentroTarjeta(
                        centroDto = centroDto,
                        alPulsar = { alSeleccionarCentro(centroDto.id) }
                    )
                }
            }
        }
    }
}
