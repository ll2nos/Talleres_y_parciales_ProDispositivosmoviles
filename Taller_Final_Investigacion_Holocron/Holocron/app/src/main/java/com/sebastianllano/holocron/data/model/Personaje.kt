package com.sebastianllano.holocron.data.model

data class Personaje(val id: Int, val nombre: String, val genero: String, val imagenUrl: String)

data class PaginaPersonajes(val personajes: List<Personaje>, val hayMas: Boolean)
