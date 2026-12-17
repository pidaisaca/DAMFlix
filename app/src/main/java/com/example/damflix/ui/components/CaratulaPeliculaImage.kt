package com.example.damflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.damflix.R

@Composable
fun CaratulaPeliculaImage(
    posterUrl: String,
    tituloPelicula: String,
    modifier: Modifier = Modifier,
    ancho: Dp = 64.dp,
    alto: Dp = 92.dp
) {
    val boxModifier = modifier
        .size(width = ancho, height = alto)
        .clip(RoundedCornerShape(8.dp))

    if (posterUrl.isBlank()) {
        CaratulaPlaceholder(
            tituloPelicula = tituloPelicula,
            modifier = boxModifier
        )
    } else {
        val context = LocalContext.current
        val descripcion = stringResource(id = R.string.desc_caratula, tituloPelicula)

        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(posterUrl)
                .crossfade(true)
                .build(),
            contentDescription = descripcion,
            contentScale = ContentScale.Crop,
            modifier = boxModifier,
            loading = {
                CaratulaPlaceholder(
                    tituloPelicula = tituloPelicula,
                    modifier = Modifier.fillMaxSize()
                )
            },
            error = {
                CaratulaPlaceholder(
                    tituloPelicula = tituloPelicula,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    }
}

@Composable
private fun CaratulaPlaceholder(
    tituloPelicula: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Movie,
            contentDescription = stringResource(id = R.string.desc_caratula, tituloPelicula),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
