package com.example.damflix.data

import com.example.damflix.model.PeliculaCloud
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestorePeliculaRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collectionRef = firestore.collection("peliculas")

    fun observarPeliculas(): Flow<List<PeliculaCloud>> = callbackFlow {
        val listenerRegistration = collectionRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val peliculas = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(PeliculaCloud::class.java)
                }
                trySend(peliculas)
            }
        }
        awaitClose { listenerRegistration.remove() }
    }

    suspend fun obtenerPorId(id: String): PeliculaCloud? {
        val doc = collectionRef.document(id).get().await()
        return doc.toObject(PeliculaCloud::class.java)
    }

    suspend fun guardarPelicula(pelicula: PeliculaCloud) {
        val peliculaMap = hashMapOf(
            "titulo" to pelicula.titulo,
            "director" to pelicula.director,
            "anio" to pelicula.anio,
            "esVista" to pelicula.esVista,
            "esFavorita" to pelicula.esFavorita,
            "posterUrl" to pelicula.posterUrl,
            "trailerUrl" to pelicula.trailerUrl
        )
        collectionRef.add(peliculaMap).await()
    }

    suspend fun conmutarFavorito(pelicula: PeliculaCloud) {
        if (pelicula.id.isNotBlank()) {
            collectionRef.document(pelicula.id)
                .update("esFavorita", !pelicula.esFavorita)
                .await()
        }
    }

    suspend fun actualizarPelicula(pelicula: PeliculaCloud) {
        if (pelicula.id.isNotBlank()) {
            val peliculaMap = hashMapOf(
                "titulo" to pelicula.titulo,
                "director" to pelicula.director,
                "anio" to pelicula.anio,
                "esVista" to pelicula.esVista,
                "esFavorita" to pelicula.esFavorita,
                "posterUrl" to pelicula.posterUrl,
                "trailerUrl" to pelicula.trailerUrl
            )
            collectionRef.document(pelicula.id).set(peliculaMap).await()
        }
    }

    suspend fun eliminarPelicula(peliculaId: String) {
        if (peliculaId.isNotBlank()) {
            collectionRef.document(peliculaId).delete().await()
        }
    }
}
