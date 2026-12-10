package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.porfolio.reservaestetica.movil.AplicacionReservaEstetica
import com.porfolio.reservaestetica.movil.datos.repositorio.AutenticacionRepositorio
import com.porfolio.reservaestetica.movil.datos.repositorio.Resultado
import com.porfolio.reservaestetica.movil.modelo.InicioSesionDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Manejar el formulario de inicio de sesión (RFM-03, RFM-04)
class InicioSesionViewModel(
    // Repositorio que inicia la sesión y guarda el token
    private val autenticacionRepositorio: AutenticacionRepositorio
) : ViewModel() {

    // Estado modificable de la pantalla, solo dentro del ViewModel
    private val _estado = MutableStateFlow(InicioSesionEstado())

    // Estado de la pantalla que observa la interfaz
    val estado: StateFlow<InicioSesionEstado> = _estado.asStateFlow()

    // Actualizar el email escrito
    fun cambiarEmail(email: String) {
        _estado.update { estadoActual -> estadoActual.copy(email = email) }
    }

    // Actualizar la contraseña escrita
    fun cambiarContrasena(contrasena: String) {
        _estado.update { estadoActual -> estadoActual.copy(contrasena = contrasena) }
    }

    // Enviar el email y la contraseña al back y mostrar el error si lo hay
    fun iniciarSesion() {
        // Evitar enviar dos veces mientras se espera la respuesta
        if (_estado.value.estaCargando) return
        _estado.update { estadoActual ->
            estadoActual.copy(estaCargando = true, mensajeError = null, erroresCampos = emptyMap())
        }
        viewModelScope.launch {
            // Datos del formulario en el momento de enviar
            val estadoActual = _estado.value
            // Respuesta del repositorio al inicio de sesión
            val resultado = autenticacionRepositorio.iniciarSesion(
                InicioSesionDto(email = estadoActual.email.trim(), contrasena = estadoActual.contrasena)
            )
            // Limpiar el formulario si entró (la app pasa sola a la pantalla siguiente) o mostrar el error
            when (resultado) {
                is Resultado.Exito -> _estado.value = InicioSesionEstado()
                is Resultado.Error -> _estado.update { estadoError ->
                    estadoError.copy(
                        estaCargando = false,
                        mensajeError = resultado.mensaje,
                        erroresCampos = resultado.errores
                    )
                }
            }
        }
    }

    // Crear el ViewModel con el repositorio de la aplicación
    companion object {
        // Fábrica que usa viewModel(factory = InicioSesionViewModel.fabrica)
        val fabrica = viewModelFactory {
            initializer {
                InicioSesionViewModel((this[APPLICATION_KEY] as AplicacionReservaEstetica).autenticacionRepositorio)
            }
        }
    }
}
