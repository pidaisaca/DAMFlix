package com.example.damflix.model

import com.google.firebase.firestore.DocumentId

data class PeliculaCloud(
    @DocumentId val id: String = "",
    val titulo: String = "",
    val director: String = "",
    val anio: Int = 0,
    val esVista: Boolean = false,
    val esFavorita: Boolean = false,
    val posterUrl: String = "",   // URL HTTPS (TVMaze) o URI local (CameraX)
    val trailerUrl: String = ""   // URL de vídeo MP4 en streaming
)
