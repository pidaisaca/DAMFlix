package com.example.damflix.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface PeliculaApiService {
    @GET("shows")
    suspend fun obtenerCatalogoRemoto(): List<PeliculaDto>

    @GET("search/shows")
    suspend fun buscarProducciones(
        @Query("q") consulta: String,
    ): List<SearchResultDto>
}
