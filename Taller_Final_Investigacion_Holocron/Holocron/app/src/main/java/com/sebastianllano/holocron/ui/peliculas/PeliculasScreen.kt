package com.sebastianllano.holocron.ui.peliculas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sebastianllano.holocron.data.model.Pelicula
import com.sebastianllano.holocron.ui.components.ErrorView
import com.sebastianllano.holocron.ui.components.HolocronTopBar
import com.sebastianllano.holocron.ui.components.LoadingView

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { HolocronTopBar("Películas", onVolver) }) { padding ->
        val modifier = Modifier.padding(padding)
        when (val s = state) {
            PeliculasUiState.Loading -> LoadingView(modifier)
            is PeliculasUiState.Error -> ErrorView(s.mensaje, viewModel::reintentar, modifier)
            is PeliculasUiState.Success -> LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(s.peliculas, key = { it.id }) { TarjetaPelicula(it) }
            }
        }
    }
}

@Composable
private fun TarjetaPelicula(pelicula: Pelicula) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniaturaEpisodio(pelicula.episodio)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Director: ${pelicula.director}", style = MaterialTheme.typography.bodyMedium)
                Text("Estreno: ${pelicula.fechaEstreno}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// miniatura dibujada porque swapi no trae pósters
@Composable
private fun MiniaturaEpisodio(episodio: Int) {
    val (arriba, abajo) = when (episodio) {
        in 1..3 -> Color(0xFF1E3A8A) to Color(0xFF0B1026)   // Precuelas: azul profundo
        in 4..6 -> Color(0xFF1F5F99) to Color(0xFF0A1A2B)   // Original: azul acero
        else -> Color(0xFF2A4A6B) to Color(0xFF0B1420)      // Otras (p. ej. el espejo): azul gris
    }
    Box(
        modifier = Modifier
            .size(width = 72.dp, height = 104.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(arriba, abajo)))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "EPISODIO",
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = episodio.aRomano(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun Int.aRomano(): String = when (this) {
    1 -> "I"; 2 -> "II"; 3 -> "III"; 4 -> "IV"; 5 -> "V"
    6 -> "VI"; 7 -> "VII"; 8 -> "VIII"; 9 -> "IX"
    else -> toString()
}
