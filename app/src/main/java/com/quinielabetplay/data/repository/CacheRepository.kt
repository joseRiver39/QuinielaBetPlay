package com.quinielabetplay.data.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.quinielabetplay.data.model.EquipoDTO
import com.quinielabetplay.data.model.PartidoDTO
import kotlinx.coroutines.*
import java.util.Date
import kotlin.coroutines.resume

// Responsabilidad: Repositorio central de caché en Firestore con arquitectura de protección asíncrona infalible contra bloqueos.

class CacheRepository {
    private val db = FirebaseFirestore.getInstance()
    private val gson = Gson()
    private val TAG = "QuinielaBetPlay_Cache"

    suspend fun isCacheValido(coleccion: String): Boolean = suspendCancellableCoroutine { continuation ->
        Log.d(TAG, "Verificando validez de cache para: $coleccion")
        var isResumed = false

        // Temporizador de respaldo manual de 3 segundos para evitar bloqueos del SDK de Firebase
        val timerJob = CoroutineScope(Dispatchers.Default).launch {
            delay(3000)
            if (!isResumed && continuation.isActive) {
                isResumed = true
                Log.w(TAG, "Timeout de 3 segundos alcanzado al verificar cache para: $coleccion. Continuando con API...")
                continuation.resume(false)
            }
        }

        db.collection("cache_partidos").document(coleccion).get()
            .addOnCompleteListener { task ->
                timerJob.cancel() // Cancelar el temporizador si responde antes
                if (!isResumed && continuation.isActive) {
                    isResumed = true
                    if (task.isSuccessful) {
                        val doc = task.result
                        if (doc != null && doc.exists()) {
                            val timestamp = doc.getTimestamp("timestamp")
                            val expiresInHours = doc.getDouble("expiresInHours")
                            if (timestamp != null && expiresInHours != null) {
                                val now = Date()
                                val diffInMillis = now.time - timestamp.toDate().time
                                val diffInHours = diffInMillis.toDouble() / (1000 * 60 * 60)
                                val esValido = diffInHours < expiresInHours
                                Log.d(TAG, "Cache '$coleccion' edad: ${String.format("%.2f", diffInHours)}h. Expira en: ${expiresInHours}h. ¿Es válido? $esValido")
                                continuation.resume(esValido)
                            } else {
                                Log.w(TAG, "El documento de cache existe pero faltan metadatos. Retornando falso.")
                                continuation.resume(false)
                            }
                        } else {
                            Log.d(TAG, "El documento de cache para '$coleccion' no existe en Firestore.")
                            continuation.resume(false)
                        }
                    } else {
                        Log.e(TAG, "Fallo al leer Firestore para '$coleccion': ${task.exception?.localizedMessage}")
                        continuation.resume(false)
                    }
                }
            }
    }

    suspend fun guardarPartidos(coleccion: String, partidos: List<PartidoDTO>, expiresInHours: Double) = suspendCancellableCoroutine<Unit> { continuation ->
        Log.d(TAG, "Intentando guardar ${partidos.size} partidos en Firestore para la colección: $coleccion")
        if (partidos.isEmpty()) {
            Log.w(TAG, "Lista de partidos vacía. Omitiendo escritura en Firestore.")
            if (continuation.isActive) continuation.resume(Unit)
            return@suspendCancellableCoroutine
        }

        var isResumed = false
        val timerJob = CoroutineScope(Dispatchers.Default).launch {
            delay(3000)
            if (!isResumed && continuation.isActive) {
                isResumed = true
                Log.w(TAG, "Timeout de 3 segundos alcanzado al guardar cache para: $coleccion. Continuando...")
                continuation.resume(Unit)
            }
        }

        try {
            val jsonData = gson.toJson(partidos)
            val data = hashMapOf(
                "data" to jsonData,
                "timestamp" to Timestamp.now(),
                "expiresInHours" to expiresInHours
            )
            db.collection("cache_partidos").document(coleccion).set(data)
                .addOnCompleteListener { task ->
                    timerJob.cancel()
                    if (!isResumed && continuation.isActive) {
                        isResumed = true
                        if (task.isSuccessful) {
                            Log.d(TAG, "Partidos guardados con éxito en Firestore para: $coleccion")
                        } else {
                            Log.e(TAG, "Error al guardar partidos en Firestore para $coleccion: ${task.exception?.localizedMessage}")
                        }
                        continuation.resume(Unit)
                    }
                }
        } catch (e: Exception) {
            timerJob.cancel()
            Log.e(TAG, "Excepción al serializar/guardar partidos en cache: ${e.localizedMessage}")
            if (!isResumed && continuation.isActive) {
                isResumed = true
                continuation.resume(Unit)
            }
        }
    }

    suspend fun leerPartidos(coleccion: String): List<PartidoDTO>? = suspendCancellableCoroutine { continuation ->
        Log.d(TAG, "Leyendo partidos desde Firestore para: $coleccion")
        var isResumed = false
        val timerJob = CoroutineScope(Dispatchers.Default).launch {
            delay(3000)
            if (!isResumed && continuation.isActive) {
                isResumed = true
                Log.w(TAG, "Timeout de 3 segundos alcanzado al leer partidos de cache: $coleccion")
                continuation.resume(null)
            }
        }

        db.collection("cache_partidos").document(coleccion).get()
            .addOnCompleteListener { task ->
                timerJob.cancel()
                if (!isResumed && continuation.isActive) {
                    isResumed = true
                    if (task.isSuccessful) {
                        val doc = task.result
                        if (doc != null && doc.exists()) {
                            val jsonData = doc.getString("data")
                            if (jsonData != null) {
                                try {
                                    val type = object : TypeToken<List<PartidoDTO>>() {}.type
                                    val lista: List<PartidoDTO> = gson.fromJson(jsonData, type)
                                    Log.d(TAG, "Leídos con éxito ${lista.size} partidos desde Firestore cache.")
                                    continuation.resume(lista)
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error al parsear el JSON de cache: ${e.localizedMessage}")
                                    continuation.resume(null)
                                }
                            } else {
                                Log.w(TAG, "El documento existe pero la clave 'data' es nula para $coleccion")
                                continuation.resume(null)
                            }
                        } else {
                            Log.d(TAG, "No hay documento de cache de partidos para $coleccion")
                            continuation.resume(null)
                        }
                    } else {
                        Log.e(TAG, "Fallo al obtener documento de partidos de Firestore: ${task.exception?.localizedMessage}")
                        continuation.resume(null)
                    }
                }
            }
    }

    suspend fun guardarEquipos(equipos: List<EquipoDTO>, expiresInHours: Double = 168.0) = suspendCancellableCoroutine<Unit> { continuation ->
        var isResumed = false
        val timerJob = CoroutineScope(Dispatchers.Default).launch {
            delay(3000)
            if (!isResumed && continuation.isActive) {
                isResumed = true
                continuation.resume(Unit)
            }
        }

        try {
            val jsonData = gson.toJson(equipos)
            val data = hashMapOf(
                "data" to jsonData,
                "timestamp" to Timestamp.now(),
                "expiresInHours" to expiresInHours
            )
            db.collection("cache_partidos").document("equipos").set(data)
                .addOnCompleteListener { task ->
                    timerJob.cancel()
                    if (!isResumed && continuation.isActive) {
                        isResumed = true
                        continuation.resume(Unit)
                    }
                }
        } catch (e: Exception) {
            timerJob.cancel()
            if (!isResumed && continuation.isActive) {
                isResumed = true
                continuation.resume(Unit)
            }
        }
    }

    suspend fun leerEquipos(): List<EquipoDTO>? = suspendCancellableCoroutine { continuation ->
        var isResumed = false
        val timerJob = CoroutineScope(Dispatchers.Default).launch {
            delay(3000)
            if (!isResumed && continuation.isActive) {
                isResumed = true
                continuation.resume(null)
            }
        }

        db.collection("cache_partidos").document("equipos").get()
            .addOnCompleteListener { task ->
                timerJob.cancel()
                if (!isResumed && continuation.isActive) {
                    isResumed = true
                    if (task.isSuccessful) {
                        val doc = task.result
                        if (doc != null && doc.exists()) {
                            val jsonData = doc.getString("data")
                            if (jsonData != null) {
                                try {
                                    val type = object : TypeToken<List<EquipoDTO>>() {}.type
                                    val lista: List<EquipoDTO> = gson.fromJson(jsonData, type)
                                    continuation.resume(lista)
                                } catch (e: Exception) {
                                    continuation.resume(null)
                                }
                            } else {
                                continuation.resume(null)
                            }
                        } else {
                            continuation.resume(null)
                        }
                    } else {
                        continuation.resume(null)
                    }
                }
            }
    }
}
