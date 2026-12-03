package com.sebastianllano.holocron.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sebastianllano.holocron.ui.theme.HolocronTheme
import retrofit2.HttpException
import java.io.IOException

// convierte la excepción en un mensaje para el usuario
fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException -> when {
        code() == 404 -> "No encontramos ese registro en el Holocrón."
        code() >= 500 -> "Los servidores del Holocrón tienen problemas (${code()}). Intenta más tarde."
        else -> "El servidor tuvo un problema (${code()})."
    }
    else -> "Ocurrió un error inesperado."
}

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorView(mensaje: String, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}

@Composable
fun EmptyView(mensaje: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingViewPreview() {
    HolocronTheme { Surface { LoadingView() } }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewPreview() {
    HolocronTheme {
        Surface { ErrorView("Sin conexión. Revisa tu internet e inténtalo de nuevo.", onReintentar = {}) }
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyViewPreview() {
    HolocronTheme {
        Surface { EmptyView("Ningún registro del Holocrón coincide con «xyz»") }
    }
}
