package com.sebastianllano.holocron.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sebastianllano.holocron.ui.theme.HolocronTheme

@Composable
fun HomeScreen(
    onPersonajes: () -> Unit,
    onPeliculas: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "HOLOCRÓN\nGALÁCTICO",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Archivos de una galaxia muy, muy lejana",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(48.dp))
            Button(onClick = onPersonajes, modifier = Modifier.fillMaxWidth()) {
                Text("Personajes")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onPeliculas, modifier = Modifier.fillMaxWidth()) {
                Text("Películas")
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    HolocronTheme { HomeScreen(onPersonajes = {}, onPeliculas = {}) }
}
