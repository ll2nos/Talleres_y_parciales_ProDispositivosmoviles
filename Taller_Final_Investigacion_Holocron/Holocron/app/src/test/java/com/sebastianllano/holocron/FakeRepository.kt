package com.sebastianllano.holocron

import com.sebastianllano.holocron.data.model.DetallePersonaje
import com.sebastianllano.holocron.data.model.PaginaPersonajes
import com.sebastianllano.holocron.data.model.Pelicula
import com.sebastianllano.holocron.data.model.Personaje
import com.sebastianllano.holocron.data.repository.StarWarsDataSource
import java.io.IOException

// repositorio falso para probar sin internet
class FakeRepository : StarWarsDataSource {

    var respuestaPagina: Result<PaginaPersonajes> = Result.success(
        PaginaPersonajes(listOf(Personaje(1, "Luke Skywalker", "male", "")), hayMas = true)
    )
    var respuestaBusqueda: Result<List<Personaje>> = Result.success(emptyList())
    var llamadasDetalle = 0

    override suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = respuestaPagina

    override suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = respuestaBusqueda

    override suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> {
        llamadasDetalle++
        return Result.success(
            DetallePersonaje(id, "Luke Skywalker", "", 172, 77.0, "19BBY", "male", "Tatooine", emptyList())
        )
    }

    override suspend fun obtenerPeliculas(): Result<List<Pelicula>> = Result.success(emptyList())

    companion object {
        fun sinInternet() = IOException("sin red")
    }
}
