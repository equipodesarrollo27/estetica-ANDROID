package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.porfolio.reservaestetica.movil.AplicacionReservaEstetica
import com.porfolio.reservaestetica.movil.datos.repositorio.CentroRepositorio
import com.porfolio.reservaestetica.movil.datos.repositorio.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Manejar la lista de centros del cliente (RFM-10)
class CentroListaViewModel(
    // Repositorio que trae los centros del back
    private val centroRepositorio: CentroRepositorio
) : ViewModel() {

    // Estado modificable de la pantalla, solo dentro del ViewModel
    private val _estado = MutableStateFlow(CentroListaEstado())

    // Estado de la pantalla que observa la interfaz
    val estado: StateFlow<CentroListaEstado> = _estado.asStateFlow()

    // Pedir los centros al back; se llama al abrir la pantalla y desde Reintentar
    fun cargarCentros() {
        _estado.update { estadoActual -> estadoActual.copy(estaCargando = true, mensajeError = null) }
        viewModelScope.launch {
            // Respuesta del repositorio con los centros o el error
            val resultado = centroRepositorio.listar()
            // Mostrar los centros o el mensaje del error
            when (resultado) {
                is Resultado.Exito -> _estado.value = CentroListaEstado(centros = resultado.dato, estaCargando = false)
                is Resultado.Error -> _estado.update { estadoError ->
                    estadoError.copy(estaCargando = false, mensajeError = resultado.mensaje)
                }
            }
        }
    }

    // Crear el ViewModel con el repositorio de la aplicación
    companion object {
        // Fábrica que usa viewModel(factory = CentroListaViewModel.fabrica)
        val fabrica = viewModelFactory {
            initializer {
                CentroListaViewModel((this[APPLICATION_KEY] as AplicacionReservaEstetica).centroRepositorio)
            }
        }
    }
}
