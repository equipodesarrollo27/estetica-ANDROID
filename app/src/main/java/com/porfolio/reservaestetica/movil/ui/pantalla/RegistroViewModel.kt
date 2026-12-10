package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.porfolio.reservaestetica.movil.AplicacionReservaEstetica
import com.porfolio.reservaestetica.movil.datos.repositorio.AutenticacionRepositorio
import com.porfolio.reservaestetica.movil.datos.repositorio.Resultado
import com.porfolio.reservaestetica.movil.datos.repositorio.UbicacionRepositorio
import com.porfolio.reservaestetica.movil.modelo.LocalidadDto
import com.porfolio.reservaestetica.movil.modelo.ProvinciaDto
import com.porfolio.reservaestetica.movil.modelo.RegistroDto
import com.porfolio.reservaestetica.movil.ui.formato.formatearLocalidad
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Manejar el formulario de registro con el código del QR y la localidad (RFM-01, RFM-02, RF-34)
class RegistroViewModel(
    // Repositorio que registra al cliente y guarda el token
    private val autenticacionRepositorio: AutenticacionRepositorio,
    // Repositorio de países, provincias y localidades
    private val ubicacionRepositorio: UbicacionRepositorio
) : ViewModel() {

    // Estado modificable de la pantalla, solo dentro del ViewModel
    private val _estado = MutableStateFlow(RegistroEstado())

    // Estado de la pantalla que observa la interfaz
    val estado: StateFlow<RegistroEstado> = _estado.asStateFlow()

    // Cargar las provincias apenas se abre la pantalla
    init {
        cargarProvincias()
    }

    // Traer las provincias del país (hoy hay uno solo, Argentina, y se toma sin preguntar)
    fun cargarProvincias() {
        viewModelScope.launch {
            // Respuesta del back con los países
            val resultadoPaises = ubicacionRepositorio.listarPaises()
            // Mostrar el error si no se pudieron traer los países
            if (resultadoPaises is Resultado.Error) {
                _estado.update { estadoActual -> estadoActual.copy(mensajeError = resultadoPaises.mensaje) }
                return@launch
            }
            // Primer país de la lista, o null si el back no tiene ninguno
            val pais = (resultadoPaises as Resultado.Exito).dato.firstOrNull() ?: return@launch
            // Guardar las provincias del país o mostrar el error
            when (val resultadoProvincias = ubicacionRepositorio.listarProvincias(pais.id)) {
                is Resultado.Exito -> _estado.update { estadoActual ->
                    estadoActual.copy(provincias = resultadoProvincias.dato)
                }
                is Resultado.Error -> _estado.update { estadoActual ->
                    estadoActual.copy(mensajeError = resultadoProvincias.mensaje)
                }
            }
        }
    }

    // Guardar la provincia elegida, borrar la localidad anterior y traer las localidades de la provincia
    fun seleccionarProvincia(provincia: ProvinciaDto) {
        _estado.update { estadoActual ->
            estadoActual.copy(
                provinciaSeleccionada = provincia,
                localidades = emptyList(),
                localidadSeleccionada = null,
                textoLocalidad = ""
            )
        }
        viewModelScope.launch {
            // Guardar las localidades solo si el cliente no cambió de provincia mientras se cargaban
            when (val resultado = ubicacionRepositorio.listarLocalidades(provincia.id)) {
                is Resultado.Exito -> _estado.update { estadoActual ->
                    if (estadoActual.provinciaSeleccionada == provincia) {
                        estadoActual.copy(localidades = resultado.dato)
                    } else {
                        estadoActual
                    }
                }
                is Resultado.Error -> _estado.update { estadoActual ->
                    estadoActual.copy(mensajeError = resultado.mensaje)
                }
            }
        }
    }

    // Actualizar el texto que filtra las localidades; al escribir se descarta la localidad elegida
    fun cambiarTextoLocalidad(texto: String) {
        _estado.update { estadoActual ->
            estadoActual.copy(textoLocalidad = texto, localidadSeleccionada = null)
        }
    }

    // Guardar la localidad elegida y mostrarla en el campo, con el partido si su nombre se repite
    fun seleccionarLocalidad(localidad: LocalidadDto) {
        _estado.update { estadoActual ->
            estadoActual.copy(
                localidadSeleccionada = localidad,
                textoLocalidad = formatearLocalidad(
                    localidad,
                    estadoActual.localidades.count { otra -> otra.nombre == localidad.nombre } > 1
                )
            )
        }
    }

    // Guardar el código leído del QR del centro
    fun asignarCodigoQr(codigoQr: String) {
        _estado.update { estadoActual -> estadoActual.copy(codigoQr = codigoQr) }
    }

    // Actualizar el email escrito
    fun cambiarEmail(email: String) {
        _estado.update { estadoActual -> estadoActual.copy(email = email) }
    }

    // Actualizar la contraseña escrita
    fun cambiarContrasena(contrasena: String) {
        _estado.update { estadoActual -> estadoActual.copy(contrasena = contrasena) }
    }

    // Actualizar el nombre escrito
    fun cambiarNombre(nombre: String) {
        _estado.update { estadoActual -> estadoActual.copy(nombre = nombre) }
    }

    // Actualizar el apellido escrito
    fun cambiarApellido(apellido: String) {
        _estado.update { estadoActual -> estadoActual.copy(apellido = apellido) }
    }

    // Actualizar el teléfono escrito
    fun cambiarTelefono(telefono: String) {
        _estado.update { estadoActual -> estadoActual.copy(telefono = telefono) }
    }

    // Enviar los datos del registro al back y mostrar los errores si los hay
    fun registrar() {
        // Evitar enviar dos veces mientras se espera la respuesta
        if (_estado.value.estaCargando) return
        _estado.update { estadoActual ->
            estadoActual.copy(estaCargando = true, mensajeError = null, erroresCampos = emptyMap())
        }
        viewModelScope.launch {
            // Datos del formulario en el momento de enviar
            val estadoActual = _estado.value
            // Respuesta del repositorio al registro
            val resultado = autenticacionRepositorio.registrar(
                RegistroDto(
                    email = estadoActual.email.trim(),
                    contrasena = estadoActual.contrasena,
                    nombre = estadoActual.nombre.trim(),
                    apellido = estadoActual.apellido.trim(),
                    telefono = estadoActual.telefono.trim(),
                    localidadId = estadoActual.localidadSeleccionada?.id,
                    // Enviar null si el cliente se registra sin escanear un QR
                    codigoQr = estadoActual.codigoQr.ifBlank { null }
                )
            )
            // Limpiar el formulario si se registró (la app pasa sola a la pantalla siguiente) o mostrar el error
            when (resultado) {
                is Resultado.Exito -> _estado.value = RegistroEstado(provincias = estadoActual.provincias)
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
        // Fábrica que usa viewModel(factory = RegistroViewModel.fabrica)
        val fabrica = viewModelFactory {
            initializer {
                // Aplicación que tiene los repositorios compartidos
                val aplicacion = this[APPLICATION_KEY] as AplicacionReservaEstetica
                RegistroViewModel(aplicacion.autenticacionRepositorio, aplicacion.ubicacionRepositorio)
            }
        }
    }
}
