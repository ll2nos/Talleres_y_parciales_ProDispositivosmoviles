package com.sebastianllano.holocron.data.mapper

import com.sebastianllano.holocron.data.model.DetallePersonaje
import com.sebastianllano.holocron.data.model.PaginaPersonajes
import com.sebastianllano.holocron.data.model.Pelicula
import com.sebastianllano.holocron.data.model.Personaje
import com.sebastianllano.holocron.data.remote.ImagenesStarWars
import com.sebastianllano.holocron.data.remote.dto.PageDto
import com.sebastianllano.holocron.data.remote.dto.PeliculaDto
import com.sebastianllano.holocron.data.remote.dto.PersonajeDto

// saca el id del final de la url, swapi no manda el id
fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toIntOrNull() ?: 0

// "unknown" o "n/a" quedan en null
fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

fun String.aIntONull(): Int? = replace(",", "").toIntOrNull()

fun PersonajeDto.toPersonaje(): Personaje {
    val id = url.idDesdeUrl()
    return Personaje(
        id = id,
        nombre = name,
        genero = gender,
        imagenUrl = ImagenesStarWars.personaje(id)
    )
}

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes = PaginaPersonajes(
    personajes = results.map { it.toPersonaje() },
    hayMas = next != null
)

fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje {
    val id = url.idDesdeUrl()
    return DetallePersonaje(
        id = id,
        nombre = name,
        imagenUrl = ImagenesStarWars.personaje(id),
        alturaCm = height.aIntONull(),
        masaKg = mass.aDoubleONull(),
        anioNacimiento = birthYear,
        genero = gender,
        planetaNatal = planeta,
        peliculas = peliculas
    )
}

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate
)
