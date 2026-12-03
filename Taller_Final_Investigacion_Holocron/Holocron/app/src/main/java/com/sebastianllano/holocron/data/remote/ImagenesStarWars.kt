package com.sebastianllano.holocron.data.remote

// swapi no tiene imágenes, uso esta galería que maneja los mismos ids
object ImagenesStarWars {
    private const val BASE_PERSONAJES =
        "https://vieraboschkova.github.io/swapi-gallery/static/assets/img/people/"

    fun personaje(id: Int): String = "$BASE_PERSONAJES$id.jpg"
}
