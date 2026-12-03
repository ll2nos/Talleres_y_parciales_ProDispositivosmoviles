package com.sebastianllano.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sebastianllano.holocron.HolocronApp
import com.sebastianllano.holocron.data.repository.StarWarsDataSource
import com.sebastianllano.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PersonajesViewModel(private val repository: StarWarsDataSource) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    // vacío = lista normal, con texto = búsqueda
    private var ultimaConsulta = ""

    private var cargaJob: Job? = null
    private var paginaJob: Job? = null

    init {
        cargarPrimeraPagina()
    }

    private fun cargarPrimeraPagina() {
        cancelarCargas()
        cargaJob = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            paginaActual = 1
            _uiState.value = repository.obtenerPersonajes(paginaActual).fold(
                onSuccess = { PersonajesUiState.Success(it.personajes, it.hayMas) },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    fun cargarMas() {
        val actual = _uiState.value
        if (actual !is PersonajesUiState.Success || !actual.hayMas || actual.cargandoMas) return

        _uiState.value = actual.copy(cargandoMas = true, errorPaginacion = null)
        val siguiente = paginaActual + 1

        paginaJob = viewModelScope.launch {
            repository.obtenerPersonajes(siguiente).fold(
                onSuccess = { pagina ->
                    paginaActual = siguiente
                    _uiState.update { estado ->
                        if (estado is PersonajesUiState.Success) {
                            estado.copy(
                                // sin repetir personajes
                                personajes = (estado.personajes + pagina.personajes).distinctBy { it.id },
                                hayMas = pagina.hayMas,
                                cargandoMas = false,
                                errorPaginacion = null
                            )
                        } else estado
                    }
                },
                onFailure = { error ->
                    // si falla cargar más no se pierde la lista
                    _uiState.update { estado ->
                        if (estado is PersonajesUiState.Success) {
                            estado.copy(cargandoMas = false, errorPaginacion = error.aMensajeUsuario())
                        } else estado
                    }
                }
            )
        }
    }

    fun buscar(texto: String) {
        val consulta = texto.trim()
        ultimaConsulta = consulta
        if (consulta.isEmpty()) {
            cargarPrimeraPagina()
        } else {
            ejecutarBusqueda(consulta)
        }
    }

    private fun ejecutarBusqueda(consulta: String) {
        cancelarCargas()
        cargaJob = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            _uiState.value = repository.buscarPersonajes(consulta).fold(
                onSuccess = { lista ->
                    if (lista.isEmpty()) PersonajesUiState.Empty(consulta)
                    else PersonajesUiState.Success(lista, hayMas = false)
                },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    fun reintentar() {
        if (ultimaConsulta.isEmpty()) cargarPrimeraPagina() else ejecutarBusqueda(ultimaConsulta)
    }

    // cancela la carga anterior para que no lleguen resultados viejos
    private fun cancelarCargas() {
        cargaJob?.cancel()
        paginaJob?.cancel()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
