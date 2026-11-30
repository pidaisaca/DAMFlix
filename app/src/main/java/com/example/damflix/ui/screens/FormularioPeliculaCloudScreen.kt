package com.example.damflix.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.damflix.R
import com.example.damflix.ui.viewmodel.FirestorePeliculaViewModel

@Composable
fun FormularioPeliculaCloudScreen(
    peliculaId: String = "",
    onGuardadoExitoso: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: FirestorePeliculaViewModel = viewModel()
) {
    val peliculaSeleccionada by viewModel.peliculaSeleccionada.collectAsStateWithLifecycle()

    var titulo by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var anioTexto by remember { mutableStateOf("") }
    var esVista by remember { mutableStateOf(false) }
    var esFavorita by remember { mutableStateOf(false) }
    var posterUrl by remember { mutableStateOf("") }

    val esEdicion = peliculaId.isNotBlank()

    LaunchedEffect(peliculaId) {
        if (esEdicion) {
            viewModel.cargarPeliculaPorId(peliculaId)
        } else {
            viewModel.limpiarSeleccion()
        }
    }

    LaunchedEffect(peliculaSeleccionada) {
        if (esEdicion && peliculaSeleccionada != null) {
            val p = peliculaSeleccionada!!
            titulo = p.titulo
            director = p.director
            anioTexto = if (p.anio > 0) p.anio.toString() else ""
            esVista = p.esVista
            esFavorita = p.esFavorita
            posterUrl = p.posterUrl
        }
    }

    val anioInt = anioTexto.toIntOrNull()
    val formularioValido = titulo.isNotBlank() && director.isNotBlank() && anioInt != null && anioInt > 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(
                        id = if (esEdicion) R.string.titulo_editar_pelicula else R.string.titulo_nueva_pelicula
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text(stringResource(id = R.string.label_titulo)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = director,
                    onValueChange = { director = it },
                    label = { Text(stringResource(id = R.string.label_director)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = anioTexto,
                    onValueChange = { anioTexto = it },
                    label = { Text(stringResource(id = R.string.label_anio)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = esVista,
                        onCheckedChange = { esVista = it }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.label_ya_vista),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = {
                        if (formularioValido && anioInt != null) {
                            if (esEdicion) {
                                viewModel.editarPelicula(
                                    id = peliculaId,
                                    titulo = titulo,
                                    director = director,
                                    anio = anioInt,
                                    esVista = esVista,
                                    esFavorita = esFavorita,
                                    posterUrl = posterUrl
                                )
                            } else {
                                viewModel.crearPelicula(
                                    titulo = titulo,
                                    director = director,
                                    anio = anioInt,
                                    esVista = esVista
                                )
                            }
                            onGuardadoExitoso()
                        }
                    },
                    enabled = formularioValido,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(
                            id = if (esEdicion) R.string.btn_actualizar else R.string.btn_guardar
                        )
                    )
                }
            }
        }
    }
}
