package com.example.damflix.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.damflix.R
import com.example.damflix.model.PeliculaCloud
import com.example.damflix.ui.components.CaratulaPeliculaImage
import com.example.damflix.ui.viewmodel.FirestorePeliculaViewModel

@Composable
fun ListaPeliculasCloudScreen(
    modifier: Modifier = Modifier,
    onPeliculaClick: (String) -> Unit = {},
    onEditarClick: (String) -> Unit = {},
    viewModel: FirestorePeliculaViewModel = viewModel()
) {
    val peliculas by viewModel.listaPeliculas.collectAsStateWithLifecycle()

    ListaPeliculasCloudContent(
        peliculas = peliculas,
        onPeliculaClick = onPeliculaClick,
        onToggleFavorito = { viewModel.conmutarFavorito(it) },
        onEditarClick = onEditarClick,
        onEliminarClick = { viewModel.borrarPelicula(it.id) },
        modifier = modifier
    )
}

@Composable
fun ListaPeliculasCloudContent(
    peliculas: List<PeliculaCloud>,
    onPeliculaClick: (String) -> Unit,
    onToggleFavorito: (PeliculaCloud) -> Unit,
    onEditarClick: (String) -> Unit,
    onEliminarClick: (PeliculaCloud) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        if (peliculas.isEmpty()) {
            Text(
                text = stringResource(id = R.string.msg_catalogo_vacio),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = peliculas,
                    key = { it.id }
                ) { pelicula ->
                    TarjetaPeliculaCloudItem(
                        pelicula = pelicula,
                        onPeliculaClick = { onPeliculaClick(pelicula.id) },
                        onToggleFavorito = { onToggleFavorito(pelicula) },
                        onEditarClick = { onEditarClick(pelicula.id) },
                        onEliminarClick = { onEliminarClick(pelicula) }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaPeliculaCloudItem(
    pelicula: PeliculaCloud,
    onPeliculaClick: () -> Unit,
    onToggleFavorito: () -> Unit,
    onEditarClick: () -> Unit,
    onEliminarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onPeliculaClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CaratulaPeliculaImage(
                posterUrl = pelicula.posterUrl,
                tituloPelicula = pelicula.titulo,
                ancho = 56.dp,
                alto = 80.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = pelicula.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(id = R.string.detalle_director, pelicula.director),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = stringResource(id = R.string.detalle_anio, pelicula.anio),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (pelicula.esVista) {
                        stringResource(id = R.string.estado_vista)
                    } else {
                        stringResource(id = R.string.estado_pendiente)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (pelicula.esVista) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleFavorito) {
                    Icon(
                        imageVector = if (pelicula.esFavorita) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = stringResource(id = R.string.desc_favorito),
                        tint = if (pelicula.esFavorita) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onEditarClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(id = R.string.desc_editar),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onEliminarClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(id = R.string.desc_eliminar),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
