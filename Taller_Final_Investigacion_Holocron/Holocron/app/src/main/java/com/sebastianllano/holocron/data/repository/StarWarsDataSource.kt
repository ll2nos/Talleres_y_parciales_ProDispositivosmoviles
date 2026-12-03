package com.sebastianllano.holocron.data.repository

import com.sebastianllano.holocron.data.model.DetallePersonaje
import com.sebastianllano.holocron.data.model.PaginaPersonajes
import com.sebastianllano.holocron.data.model.Pelicula
import com.sebastianllano.holocron.data.model.Personaje

// interfaz para poder usar un repositorio falso en los tests
interface StarWarsDataSource {
    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes>
    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>>
    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje>
    suspend fun obtenerPeliculas(): Result<List<Pelicula>>
}
