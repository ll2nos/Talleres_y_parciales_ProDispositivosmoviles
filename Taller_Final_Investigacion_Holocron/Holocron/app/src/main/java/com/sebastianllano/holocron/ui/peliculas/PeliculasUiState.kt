package com.sebastianllano.holocron.ui.peliculas

import com.sebastianllano.holocron.data.model.Pelicula

sealed interface PeliculasUiState {
    data object Loading : PeliculasUiState
    data class Success(val peliculas: List<Pelicula>) : PeliculasUiState
    data class Error(val mensaje: String) : PeliculasUiState
}
