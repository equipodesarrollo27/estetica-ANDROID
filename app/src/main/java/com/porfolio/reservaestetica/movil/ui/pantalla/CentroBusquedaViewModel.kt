package com.porfolio.reservaestetica.movil.ui.pantalla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.porfolio.reservaestetica.movil.AplicacionReservaEstetica
import com.porfolio.reservaestetica.movil.datos.repositorio.CentroRepositorio
import com.porfolio.reservaestetica.movil.datos.repositorio.Resultado
import com.porfolio.reservaestetica.movil.datos.repositorio.UbicacionRepositorio
import com.porfolio.reservaestetica.movil.modelo.LocalidadDto
import com.porfolio.reservaestetica.movil.modelo.ProvinciaDto
import com.porfolio.reservaestetica.movil.ui.formato.formatearLocalidad
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Manejar la búsqueda de centros por localidad y categoría (RFM-14, RF-33, RF-34)
class CentroBusquedaViewModel(
    // Repositorio de países, provincias y localidades
    private val ubicacionRepositorio: UbicacionRepositorio,
    // Repositorio que busca los centros
    private val centroRepositorio: CentroRepositorio
) : ViewModel() {

    // Estado modificable de la pantalla, solo dentro del ViewModel
    private val _estado = MutableStateFlow(CentroBusquedaEstado())

    // Estado de la pantalla que observa la interfaz
    val estado: StateFlow<CentroBusquedaEstado> = _estado.asStateFlow()

    // Preparar la búsqueda al abrir la pantalla: si ya hay una localidad elegida, repetir la búsqueda
    // (por si el cliente agregó un centro desde el detalle); si no, cargar las provincias y precargar
    // la localidad del cliente
    fun cargarUbicacionInicial() {
        // Repetir la búsqueda con la localidad que ya estaba elegida
        if (_estado.value.localidadSeleccionada != null) {
            buscar()
            return
        }
        viewModelScope.launch {
            // Respuesta del back con los países
            val resultadoPaises = ubicacionRepositorio.listarPaises()
            // Mostrar el error si no se pudieron traer los países
            if (resultadoPaises is Resultado.Error) {
                _estado.update { estadoActual -> estadoActual.copy(mensajeError = resultadoPaises.mensaje) }
                return@launch
            }
            // Primer país de la lista (hoy solo Argentina), o null si no hay ninguno
            val pais = (resultadoPaises as Resultado.Exito).dato.firstOrNull() ?: return@launch
            // Respuesta del back con las provincias del país
            val resultadoProvincias = ubicacionRepositorio.listarProvincias(pais.id)
            // Mostrar el error si no se pudieron traer las provincias
            if (resultadoProvincias is Resultado.Error) {
                _estado.update { estadoActual -> estadoActual.copy(mensajeError = resultadoProvincias.mensaje) }
                return@launch
            }
            _estado.update { estadoActual ->
                estadoActual.copy(provincias = (resultadoProvincias as Resultado.Exito).dato)
            }

            // Respuesta del back con la localidad del cliente
            val resultadoUbicacion = ubicacionRepositorio.obtenerMiLocalidad()
            // Ubicación del cliente, o null si no se pudo traer
            val ubicacion = (resultadoUbicacion as? Resultado.Exito)?.dato
            // Precargar la provincia y la localidad solo si el cliente tiene una guardada
            val provincia = ubicacion?.provincia ?: return@launch
            val localidad = ubicacion.localidad ?: return@launch
            seleccionarProvincia(provincia, localidadInicial = localidad)
        }
    }

    // Guardar la provincia elegida, borrar la localidad y los resultados anteriores y traer sus localidades;
    // si se indica una localidad inicial, elegirla apenas lleguen las localidades
    fun seleccionarProvincia(provincia: ProvinciaDto, localidadInicial: LocalidadDto? = null) {
        _estado.update { estadoActual ->
            estadoActual.copy(
                provinciaSeleccionada = provincia,
                localidades = emptyList(),
                localidadSeleccionada = null,
                textoLocalidad = "",
                centros = emptyList(),
                haBuscado = false,
                mensajeError = null
            )
        }
        viewModelScope.launch {
            // Guardar las localidades solo si el cliente no cambió de provincia mientras se cargaban
            when (val resultado = ubicacionRepositorio.listarLocalidades(provincia.id)) {
                is Resultado.Exito -> {
                    _estado.update { estadoActual ->
                        if (estadoActual.provinciaSeleccionada == provincia) {
                            estadoActual.copy(localidades = resultado.dato)
                        } else {
                            estadoActual
                        }
                    }
                    // Elegir la localidad del cliente y buscar sus centros
                    localidadInicial?.let { localidad -> seleccionarLocalidad(localidad) }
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

    // Guardar la localidad elegida, mostrarla con el partido si su nombre se repite y buscar sus centros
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
        buscar()
    }

    // Guardar la categoría elegida (null = todas) y repetir la búsqueda si ya hay localidad
    fun seleccionarCategoria(categoria: String?) {
        _estado.update { estadoActual -> estadoActual.copy(categoriaSeleccionada = categoria) }
        buscar()
    }

    // Pedir al back los centros de la localidad y la categoría elegidas
    fun buscar() {
        // Localidad elegida; sin ella no se puede buscar
        val localidad = _estado.value.localidadSeleccionada ?: return
        _estado.update { estadoActual -> estadoActual.copy(estaCargando = true, mensajeError = null) }
        viewModelScope.launch {
            // Respuesta del back con los centros encontrados
            val resultado = centroRepositorio.buscar(localidad.id, _estado.value.categoriaSeleccionada)
            // Mostrar los centros o el mensaje del error
            when (resultado) {
                is Resultado.Exito -> _estado.update { estadoActual ->
                    estadoActual.copy(centros = resultado.dato, estaCargando = false, haBuscado = true)
                }
                is Resultado.Error -> _estado.update { estadoActual ->
                    estadoActual.copy(estaCargando = false, mensajeError = resultado.mensaje)
                }
            }
        }
    }

    // Crear el ViewModel con los repositorios de la aplicación
    companion object {
        // Fábrica que usa viewModel(factory = CentroBusquedaViewModel.fabrica)
        val fabrica = viewModelFactory {
            initializer {
                // Aplicación que tiene los repositorios compartidos
                val aplicacion = this[APPLICATION_KEY] as AplicacionReservaEstetica
                CentroBusquedaViewModel(aplicacion.ubicacionRepositorio, aplicacion.centroRepositorio)
            }
        }
    }
}
