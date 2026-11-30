package com.example.damflix.data.remote

import com.example.damflix.model.PeliculaCloud
import com.google.gson.annotations.SerializedName

data class PeliculaDto(
    @SerializedName("id") val remoteId: Int = 0,
    val name: String = "",
    val premiered: String? = null,
    val network: NetworkDto? = null,
    val image: ImageDto? = null,
)

data class NetworkDto(
    val name: String? = null,
)

data class ImageDto(
    val medium: String? = null,
    val original: String? = null,
)

data class SearchResultDto(
    val score: Double = 0.0,
    val show: PeliculaDto = PeliculaDto(),
)

fun PeliculaDto.toDomain(): PeliculaCloud {
    return PeliculaCloud(
        id = "",
        titulo = this.name.trim(),
        director = this.network?.name ?: "Producción Streaming",
        anio = this.premiered?.take(4)?.toIntOrNull() ?: 2024,
        esVista = false,
        esFavorita = false,
        posterUrl = this.image?.medium.orEmpty(),
    )
}
