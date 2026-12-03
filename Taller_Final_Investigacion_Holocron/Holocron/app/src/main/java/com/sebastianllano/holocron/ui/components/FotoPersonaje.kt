package com.sebastianllano.holocron.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage

// si la imagen no carga se muestra la inicial del nombre
@Composable
fun FotoPersonaje(
    url: String,
    nombre: String,
    tamano: Dp,
    forma: Shape,
    modifier: Modifier = Modifier
) {
    SubcomposeAsyncImage(
        model = url,
        contentDescription = "Foto de $nombre",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(tamano)
            .clip(forma),
        loading = { Inicial(nombre, tamano) },
        error = { Inicial(nombre, tamano) }
    )
}

@Composable
private fun Inicial(nombre: String, tamano: Dp) {
    Box(
        modifier = Modifier
            .size(tamano)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nombre.take(1),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            fontSize = (tamano.value * 0.4f).sp
        )
    }
}
