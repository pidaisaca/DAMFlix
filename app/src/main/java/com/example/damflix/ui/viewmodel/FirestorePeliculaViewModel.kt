package com.example.damflix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.damflix.data.FirestorePeliculaRepository
import com.example.damflix.model.PeliculaCloud
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FirestorePeliculaViewModel(
    private val repository: FirestorePeliculaRepository = FirestorePeliculaRepository()
) : ViewModel() {

    val listaPeliculas: StateFlow<List<PeliculaCloud>> = repository.observarPeliculas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _peliculaSeleccionada = MutableStateFlow<PeliculaCloud?>(null)
    val peliculaSeleccionada: StateFlow<PeliculaCloud?> = _peliculaSeleccionada.asStateFlow()

    fun cargarPeliculaPorId(id: String) {
        viewModelScope.launch {
            _peliculaSeleccionada.value = repository.obtenerPorId(id)
        }
    }

    fun limpiarSeleccion() {
        _peliculaSeleccionada.value = null
    }

    fun crearPelicula(
        titulo: String,
        director: String,
        anio: Int,
        esVista: Boolean,
        posterUrl: String = "",
        trailerUrl: String = ""
    ) {
        viewModelScope.launch {
            val nuevaPelicula = PeliculaCloud(
                titulo = titulo.trim(),
                director = director.trim(),
                anio = anio,
                esVista = esVista,
                esFavorita = false,
                posterUrl = posterUrl.trim(),
                trailerUrl = trailerUrl.trim()
            )
            repository.guardarPelicula(nuevaPelicula)
        }
    }

    fun editarPelicula(
        id: String,
        titulo: String,
        director: String,
        anio: Int,
        esVista: Boolean,
        esFavorita: Boolean,
        posterUrl: String = "",
        trailerUrl: String = ""
    ) {
        viewModelScope.launch {
            val peliculaEditada = PeliculaCloud(
                id = id,
                titulo = titulo.trim(),
                director = director.trim(),
                anio = anio,
                esVista = esVista,
                esFavorita = esFavorita,
                posterUrl = posterUrl.trim(),
                trailerUrl = trailerUrl.trim()
            )
            repository.actualizarPelicula(peliculaEditada)
        }
    }

    fun conmutarFavorito(pelicula: PeliculaCloud) {
        viewModelScope.launch {
            repository.conmutarFavorito(pelicula)
        }
    }

    fun borrarPelicula(peliculaId: String) {
        viewModelScope.launch {
            repository.eliminarPelicula(peliculaId)
        }
    }
}

class FirestorePeliculaViewModelFactory(
    private val repository: FirestorePeliculaRepository = FirestorePeliculaRepository()
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FirestorePeliculaViewModel::class.java)) {
            return FirestorePeliculaViewModel(repository) as T
        }
        throw IllegalArgumentException("Clase ViewModel desconocida: ${modelClass.name}")
    }
}
