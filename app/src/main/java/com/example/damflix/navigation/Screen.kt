package com.example.damflix.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.damflix.R

sealed class Screen(
    val route: String,
    @StringRes val titleResId: Int,
    val icon: ImageVector,
) {
    object Home : Screen(
        route = "home",
        titleResId = R.string.menu_inicio,
        icon = Icons.Default.Home,
    )

    object CloudCatalog : Screen(
        route = "catalogo",
        titleResId = R.string.menu_catalogo,
        icon = Icons.AutoMirrored.Filled.List,
    )

    object CloudAdd : Screen(
        route = "alta",
        titleResId = R.string.menu_alta,
        icon = Icons.Default.AddCircle,
    )

    object Explorar : Screen(
        route = "explorar",
        titleResId = R.string.menu_explorar,
        icon = Icons.Default.Search,
    )

    object Profile : Screen(
        route = "profile",
        titleResId = R.string.nav_profile,
        icon = Icons.Default.Person,
    )

    object CloudDetail : Screen(
        route = "detalle/{peliculaId}",
        titleResId = R.string.title_movie_detail,
        icon = Icons.Default.Info,
    ) {
        fun createRoute(peliculaId: String): String = "detalle/$peliculaId"
    }

    object CloudEdit : Screen(
        route = "editar/{peliculaId}",
        titleResId = R.string.titulo_editar_pelicula,
        icon = Icons.Default.Edit,
    ) {
        fun createRoute(peliculaId: String): String = "editar/$peliculaId"
    }
}
