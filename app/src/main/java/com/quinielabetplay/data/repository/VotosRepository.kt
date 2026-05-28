package com.quinielabetplay.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.quinielabetplay.data.model.RankingItem
import com.quinielabetplay.data.model.Voto
import com.quinielabetplay.utils.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class VotosRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Guarda o actualiza el voto del usuario para un partido
    suspend fun votar(
        idEvent: String,
        prediccion: String,
        equipoLocal: String,
        equipoVisitante: String
    ): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid
                ?: return Result.failure(Exception("Usuario no autenticado"))

            val docId = "${userId}_${idEvent}"
            val voto = hashMapOf(
                "userId" to userId,
                "idEvent" to idEvent,
                "prediccion" to prediccion,
                "equipoLocal" to equipoLocal,
                "equipoVisitante" to equipoVisitante,
                "timestamp" to Timestamp.now(),
                "esCorrecta" to null
            )

            db.collection("votos").document(docId).set(voto).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtiene todos los votos del usuario actual como Flow<Map<idEvent, prediccion>>
    fun getVotosUsuario(): Flow<Map<String, String>> = callbackFlow {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            trySend(emptyMap())
            close()
            return@callbackFlow
        }

        val listener = db.collection("votos")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyMap())
                    return@addSnapshotListener
                }

                val votos = snapshot?.documents?.associate { doc ->
                    val idEvent = doc.getString("idEvent") ?: ""
                    val prediccion = doc.getString("prediccion") ?: ""
                    idEvent to prediccion
                } ?: emptyMap()

                trySend(votos)
            }

        awaitClose { listener.remove() }
    }

    // Obtiene el ranking top 50 ordenado por puntos
    fun getRanking(): Flow<List<RankingItem>> = callbackFlow {
        val listener = db.collection("ranking")
            .orderBy("puntosTotal", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val ranking = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        RankingItem(
                            userId = doc.id,
                            nombre = doc.getString("nombre") ?: "",
                            fotoUrl = doc.getString("fotoUrl") ?: "",
                            puntosTotal = (doc.getLong("puntosTotal") ?: 0L).toInt(),
                            aciertosTotal = (doc.getLong("aciertosTotal") ?: 0L).toInt()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                trySend(ranking)
            }

        awaitClose { listener.remove() }
    }

    // Ingresa resultado real y calcula puntos (solo admin)
    suspend fun ingresarResultado(
        idEvent: String,
        golesLocal: Int,
        golesVisitante: Int,
        equipoLocal: String,
        equipoVisitante: String
    ): Result<Unit> {
        return try {
            // Determinar ganador del partido
            val resultadoCorrecto = when {
                golesLocal > golesVisitante -> "local"
                golesLocal == golesVisitante -> "empate"
                else -> "visitante"
            }

            // 1. Leer todos los votos para este partido
            val votosSnapshot = db.collection("votos")
                .whereEqualTo("idEvent", idEvent)
                .get()
                .await()

            val batch = db.batch()

            // 2. Para cada voto: calcular si es correcto y sumar puntos
            for (docVoto in votosSnapshot.documents) {
                val prediccion = docVoto.getString("prediccion") ?: continue
                val userId = docVoto.getString("userId") ?: continue
                val esCorrecta = prediccion == resultadoCorrecto

                // 3. Marcar esCorrecta en el voto
                batch.update(docVoto.reference, "esCorrecta", esCorrecta)

                if (esCorrecta) {
                    // 4. Sumar +3 puntos al ranking del usuario
                    val rankingRef = db.collection("ranking").document(userId)
                    val rankingDoc = rankingRef.get().await()

                    if (rankingDoc.exists()) {
                        val puntosActuales = (rankingDoc.getLong("puntosTotal") ?: 0L).toInt()
                        val aciertosActuales = (rankingDoc.getLong("aciertosTotal") ?: 0L).toInt()
                        batch.update(rankingRef, mapOf(
                            "puntosTotal" to puntosActuales + Constants.PUNTOS_POR_ACIERTO,
                            "aciertosTotal" to aciertosActuales + 1,
                            "ultimaActualizacion" to Timestamp.now()
                        ))
                    } else {
                        // Usuario no tiene ranking aún — crearlo
                        val userDoc = db.collection("users").document(userId).get().await()
                        batch.set(rankingRef, mapOf(
                            "userId" to userId,
                            "nombre" to (userDoc.getString("nombre") ?: "Jugador"),
                            "fotoUrl" to (userDoc.getString("fotoUrl") ?: ""),
                            "puntosTotal" to Constants.PUNTOS_POR_ACIERTO,
                            "aciertosTotal" to 1,
                            "ultimaActualizacion" to Timestamp.now()
                        ))
                    }
                }
            }

            // 5. Ejecutar todo de forma atómica
            batch.commit().await()
            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
