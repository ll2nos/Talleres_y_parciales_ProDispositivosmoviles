package com.sebastianllano.holocron

import com.sebastianllano.holocron.data.mapper.aDoubleONull
import com.sebastianllano.holocron.data.mapper.idDesdeUrl
import com.sebastianllano.holocron.data.mapper.toDetalle
import com.sebastianllano.holocron.data.remote.dto.PersonajeDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {

    @Test
    fun idDesdeUrl_extraeElId() {
        assertEquals(1, "https://swapi.dev/api/people/1/".idDesdeUrl())
        assertEquals(10, "https://swapi.dev/api/planets/10/".idDesdeUrl())
    }

    @Test
    fun aDoubleONull_limpiaComaYDesconocido() {
        assertEquals(1358.0, "1,358".aDoubleONull())
        assertNull("unknown".aDoubleONull())
        assertEquals(77.0, "77".aDoubleONull())
    }

    @Test
    fun toDetalle_convierteUnknownEnNull() {
        val tarkin = PersonajeDto(
            name = "Wilhuff Tarkin", height = "180", mass = "unknown", birthYear = "64BBY",
            gender = "male", homeworld = "https://swapi.dev/api/planets/21/",
            films = emptyList(), url = "https://swapi.dev/api/people/12/"
        )
        val detalle = tarkin.toDetalle(planeta = "Eriadu", peliculas = emptyList())
        assertEquals(12, detalle.id)
        assertEquals(180, detalle.alturaCm)
        assertNull(detalle.masaKg)
        assertEquals(true, detalle.imagenUrl.endsWith("/people/12.jpg"))
    }
}
