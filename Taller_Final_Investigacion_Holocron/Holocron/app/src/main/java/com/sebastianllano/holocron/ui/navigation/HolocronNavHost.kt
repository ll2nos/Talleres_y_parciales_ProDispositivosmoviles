package com.sebastianllano.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sebastianllano.holocron.ui.detalle.DetalleScreen
import com.sebastianllano.holocron.ui.home.HomeScreen
import com.sebastianllano.holocron.ui.peliculas.PeliculasScreen
import com.sebastianllano.holocron.ui.personajes.PersonajesScreen

object Rutas {
    const val HOME = "home"
    const val PERSONAJES = "personajes"
    const val DETALLE = "detalle/{id}"
    const val PELICULAS = "peliculas"

    fun detalle(id: Int) = "detalle/$id"
}

// al detalle solo se le pasa el id
@Composable
fun HolocronNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Rutas.HOME) {
        composable(Rutas.HOME) {
            HomeScreen(
                onPersonajes = { navController.navigate(Rutas.PERSONAJES) },
                onPeliculas = { navController.navigate(Rutas.PELICULAS) }
            )
        }
        composable(Rutas.PERSONAJES) {
            PersonajesScreen(
                onPersonajeClick = { id -> navController.navigate(Rutas.detalle(id)) },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            DetalleScreen(id = id, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.PELICULAS) {
            PeliculasScreen(onVolver = { navController.popBackStack() })
        }
    }
}
