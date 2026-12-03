package com.sebastianllano.holocron.data.model

// altura y masa quedan en null cuando la api dice unknown
data class DetallePersonaje(
    val id: Int,
    val nombre: String,
    val imagenUrl: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String,
    val genero: String,
    val planetaNatal: String,
    val peliculas: List<String>
)
