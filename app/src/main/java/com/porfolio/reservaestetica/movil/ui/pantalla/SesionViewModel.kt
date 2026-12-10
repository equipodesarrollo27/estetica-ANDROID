package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.porfolio.reservaestetica.movil.AplicacionReservaEstetica
import com.porfolio.reservaestetica.movil.datos.repositorio.AutenticacionRepositorio
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Saber si hay una sesión iniciada y cerrarla (RFM-05, RFM-06)
class SesionViewModel(
    // Repositorio que guarda y borra el token
    private val autenticacionRepositorio: AutenticacionRepositorio
) : ViewModel() {

    // Sesión iniciada (true), sin sesión (false) o todavía leyendo el token (null)
    val estado: StateFlow<Boolean?> = autenticacionRepositorio.estaSesionIniciada()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Cerrar la sesión borrando el token; la app vuelve sola al inicio de sesión
    fun cerrarSesion() {
        viewModelScope.launch { autenticacionRepositorio.cerrarSesion() }
    }

    // Crear el ViewModel con el repositorio de la aplicación
    companion object {
        // Fábrica que usa viewModel(factory = SesionViewModel.fabrica)
        val fabrica = viewModelFactory {
            initializer {
                SesionViewModel((this[APPLICATION_KEY] as AplicacionReservaEstetica).autenticacionRepositorio)
            }
        }
    }
}
