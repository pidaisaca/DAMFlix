package com.example.damflix.ui.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.damflix.R
import com.example.damflix.data.FirestorePeliculaRepository
import com.example.damflix.data.remote.ApiClient
import com.example.damflix.data.remote.PeliculaApiService
import com.example.damflix.data.remote.toDomain
import com.example.damflix.model.PeliculaCloud
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface ExplorarUiState {
    object Cargando : ExplorarUiState
    data class Exito(val peliculas: List<PeliculaCloud>) : ExplorarUiState
    data class Error(@StringRes val mensajeResId: Int) : ExplorarUiState
}

class ExplorarViewModel(
    private val apiService: PeliculaApiService = ApiClient.apiService,
    private val firestoreRepository: FirestorePeliculaRepository = FirestorePeliculaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExplorarUiState>(ExplorarUiState.Cargando)
    val uiState: StateFlow<ExplorarUiState> = _uiState.asStateFlow()

    init {
        cargarPeliculasOnline()
    }

    fun cargarPeliculasOnline() {
        viewModelScope.launch {
            _uiState.value = ExplorarUiState.Cargando
            try {
                val dtos = apiService.obtenerCatalogoRemoto()
                val peliculas = dtos.map { it.toDomain() }
                _uiState.value = ExplorarUiState.Exito(peliculas)
            } catch (e: IOException) {
                _uiState.value = ExplorarUiState.Error(R.string.error_sin_conexion)
            } catch (e: HttpException) {
                _uiState.value = ExplorarUiState.Error(R.string.error_servidor_http)
            } catch (e: Exception) {
                _uiState.value = ExplorarUiState.Error(R.string.error_servidor_http)
            }
        }
    }

    fun buscarOnline(query: String) {
        if (query.isBlank()) {
            cargarPeliculasOnline()
            return
        }

        viewModelScope.launch {
            _uiState.value = ExplorarUiState.Cargando
            try {
                val resultados = apiService.buscarProducciones(query.trim())
                val peliculas = resultados.map { it.show.toDomain() }
                _uiState.value = ExplorarUiState.Exito(peliculas)
            } catch (e: IOException) {
                _uiState.value = ExplorarUiState.Error(R.string.error_sin_conexion)
            } catch (e: HttpException) {
                _uiState.value = ExplorarUiState.Error(R.string.error_servidor_http)
            } catch (e: Exception) {
                _uiState.value = ExplorarUiState.Error(R.string.error_servidor_http)
            }
        }
    }

    fun importarAFirestore(pelicula: PeliculaCloud, onExito: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                firestoreRepository.guardarPelicula(pelicula)
                onExito?.invoke()
            } catch (e: Exception) {
                // Manejar error si fuera necesario
            }
        }
    }
}

class ExplorarViewModelFactory(
    private val apiService: PeliculaApiService = ApiClient.apiService,
    private val firestoreRepository: FirestorePeliculaRepository = FirestorePeliculaRepository()
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExplorarViewModel::class.java)) {
            return ExplorarViewModel(apiService, firestoreRepository) as T
        }
        throw IllegalArgumentException("Clase ViewModel desconocida: ${modelClass.name}")
    }
}
