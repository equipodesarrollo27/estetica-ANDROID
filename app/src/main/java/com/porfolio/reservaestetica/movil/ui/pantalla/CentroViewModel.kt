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

// Manejar el detalle de un centro del cliente (RFM-11)
class CentroViewModel(
    // Repositorio que trae el centro del back
    private val centroRepositorio: CentroRepositorio
) : ViewModel() {

    // Estado modificable de la pantalla, solo dentro del ViewModel
    private val _estado = MutableStateFlow(CentroEstado())

    // Estado de la pantalla que observa la interfaz
    val estado: StateFlow<CentroEstado> = _estado.asStateFlow()

    // Pedir el centro al back; se llama al abrir la pantalla y desde Reintentar
    fun cargarCentro(id: Long) {
        // Empezar de cero para no mostrar el centro que se abrió antes
        _estado.value = CentroEstado()
        viewModelScope.launch {
            // Respuesta del repositorio con el centro o el error
            val resultado = centroRepositorio.obtener(id)
            // Mostrar el centro o el mensaje del error
            when (resultado) {
                is Resultado.Exito -> _estado.value = CentroEstado(centro = resultado.dato, estaCargando = false)
                is Resultado.Error -> _estado.update { estadoError ->
                    estadoError.copy(estaCargando = false, mensajeError = resultado.mensaje)
                }
            }
        }
    }

    // Agregar el centro que se está viendo a los centros del cliente y mostrarlo ya asociado (RF-22d)
    fun asociar() {
        // Centro que se está viendo; sin él no hay nada que agregar
        val centro = _estado.value.centro ?: return
        // Evitar enviar dos veces mientras se espera la respuesta
        if (_estado.value.estaAsociando) return
        _estado.update { estadoActual -> estadoActual.copy(estaAsociando = true, mensajeErrorAsociacion = null) }
        viewModelScope.launch {
            // Mostrar el centro ya asociado o el mensaje del error
            when (val resultado = centroRepositorio.asociar(centro.id)) {
                is Resultado.Exito -> _estado.update { estadoActual ->
                    estadoActual.copy(centro = resultado.dato, estaAsociando = false)
                }
                is Resultado.Error -> _estado.update { estadoActual ->
                    estadoActual.copy(estaAsociando = false, mensajeErrorAsociacion = resultado.mensaje)
                }
            }
        }
    }

    // Crear el ViewModel con el repositorio de la aplicación
    companion object {
        // Fábrica que usa viewModel(factory = CentroViewModel.fabrica)
        val fabrica = viewModelFactory {
            initializer {
                CentroViewModel((this[APPLICATION_KEY] as AplicacionReservaEstetica).centroRepositorio)
            }
        }
    }
}
