package com.sebastianllano.holocron.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sebastianllano.holocron.data.model.DetallePersonaje
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import com.sebastianllano.holocron.ui.components.ErrorView
import com.sebastianllano.holocron.ui.components.FotoPersonaje
import com.sebastianllano.holocron.ui.components.HolocronTopBar
import com.sebastianllano.holocron.ui.components.LoadingView
import com.sebastianllano.holocron.ui.components.comoAltura
import com.sebastianllano.holocron.ui.components.comoMasa
import com.sebastianllano.holocron.ui.components.generoEnEspanol
import com.sebastianllano.holocron.ui.components.textoOSinDato
import com.sebastianllano.holocron.ui.theme.HolocronTheme

@Composable
fun DetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
) {
    // al rotar se vuelve a llamar, pero el viewmodel no repite la petición
    LaunchedEffect(id) { viewModel.cargar(id) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { HolocronTopBar("Detalle", onVolver) }) { padding ->
        val modifier = Modifier.padding(padding)
        when (val s = state) {
            DetalleUiState.Loading -> LoadingView(modifier)
            is DetalleUiState.Error -> ErrorView(s.mensaje, viewModel::reintentar, modifier)
            is DetalleUiState.Success -> ContenidoDetalle(s.detalle, modifier)
        }
    }
}

@Composable
private fun ContenidoDetalle(detalle: DetallePersonaje, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FotoPersonaje(
            url = detalle.imagenUrl,
            nombre = detalle.nombre,
            tamano = 220.dp,
            forma = RoundedCornerShape(24.dp)
        )
        Text(
            text = detalle.nombre,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Dato("Altura", detalle.alturaCm.comoAltura())
                Dato("Peso", detalle.masaKg.comoMasa())
                Dato("Año de nacimiento", detalle.anioNacimiento.textoOSinDato())
                Dato("Género", detalle.genero.generoEnEspanol())
                Dato("Planeta natal", detalle.planetaNatal.textoOSinDato())
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Películas (${detalle.peliculas.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider()
                detalle.peliculas.forEach { titulo ->
                    Text("• $titulo", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview
@Composable
private fun ContenidoDetallePreview() {
    HolocronTheme {
        ContenidoDetalle(
            DetallePersonaje(
                id = 1, nombre = "Luke Skywalker", imagenUrl = "", alturaCm = 172, masaKg = 77.0,
                anioNacimiento = "19BBY", genero = "male", planetaNatal = "Tatooine",
                peliculas = listOf("A New Hope", "The Empire Strikes Back")
            )
        )
    }
}
