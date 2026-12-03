package com.sebastianllano.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sebastianllano.holocron.data.model.Personaje
import androidx.compose.foundation.shape.CircleShape
import com.sebastianllano.holocron.ui.components.EmptyView
import com.sebastianllano.holocron.ui.components.ErrorView
import com.sebastianllano.holocron.ui.components.FotoPersonaje
import com.sebastianllano.holocron.ui.components.HolocronTopBar
import com.sebastianllano.holocron.ui.components.LoadingView
import com.sebastianllano.holocron.ui.components.generoEnEspanol

@Composable
fun PersonajesScreen(
    onPersonajeClick: (Int) -> Unit,
    onVolver: () -> Unit,
    viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var texto by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current

    val ejecutarBusqueda = {
        focus.clearFocus()
        viewModel.buscar(texto)
    }

    Scaffold(topBar = { HolocronTopBar("Personajes", onVolver) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Buscar por nombre") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { ejecutarBusqueda() }),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = { ejecutarBusqueda() }) { Text("Buscar") }
            }

            when (val s = state) {
                PersonajesUiState.Loading -> LoadingView()
                is PersonajesUiState.Error -> ErrorView(s.mensaje, onReintentar = viewModel::reintentar)
                is PersonajesUiState.Empty -> EmptyView("Ningún registro del Holocrón coincide con «${s.consulta}»")
                is PersonajesUiState.Success -> ListaPersonajes(
                    estado = s,
                    onPersonajeClick = onPersonajeClick,
                    onCargarMas = viewModel::cargarMas
                )
            }
        }
    }
}

@Composable
private fun ListaPersonajes(
    estado: PersonajesUiState.Success,
    onPersonajeClick: (Int) -> Unit,
    onCargarMas: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(estado.personajes, key = { it.id }) { personaje ->
            FilaPersonaje(personaje, onClick = { onPersonajeClick(personaje.id) })
        }
        item(key = "pie") {
            PieDeLista(estado, onCargarMas)
        }
    }
}

@Composable
private fun FilaPersonaje(personaje: Personaje, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FotoPersonaje(
                url = personaje.imagenUrl,
                nombre = personaje.nombre,
                tamano = 64.dp,
                forma = CircleShape
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = personaje.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Género: ${personaje.genero.generoEnEspanol()}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun PieDeLista(estado: PersonajesUiState.Success, onCargarMas: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            estado.cargandoMas -> CircularProgressIndicator(Modifier.size(32.dp))
            estado.errorPaginacion != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = estado.errorPaginacion,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(onClick = onCargarMas) { Text("Reintentar") }
            }
            estado.hayMas -> Button(onClick = onCargarMas) { Text("Cargar más") }
            else -> Text(
                text = "Fin de los registros (${estado.personajes.size})",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
