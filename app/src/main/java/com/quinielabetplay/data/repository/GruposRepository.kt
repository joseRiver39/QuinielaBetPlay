package com.quinielabetplay.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.quinielabetplay.data.model.Grupo
import com.quinielabetplay.data.model.RankingItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// Responsabilidad: Gestión de grupos privados de quiniela en Firestore.
class GruposRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val gruposRef = db.collection("grupos")

    // Caracteres permitidos para el código de grupo
    private val CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"

    // Genera un código aleatorio de 6 caracteres
    private fun generarCodigo(): String =
        (1..6).map { CHARS.random() }.joinToString("")

    // Crea un grupo nuevo con código único, agrega al usuario como primer miembro
    suspend fun crearGrupo(nombre: String): Result<Grupo> = runCatching {
        val userId = auth.currentUser?.uid
            ?: throw Exception("Usuario no autenticado")

        // Generar código único (reintenta si ya existe)
        var codigo: String
        var intentos = 0
        do {
            codigo = generarCodigo()
            val existente = gruposRef.whereEqualTo("codigo", codigo).get().await()
            if (existente.isEmpty) break
            intentos++
        } while (intentos < 5)

        val nuevoGrupo = Grupo(
            nombre = nombre.trim(),
            codigo = codigo,
            creadoPor = userId,
            miembros = listOf(userId),
            totalMiembros = 1,
            creadoEn = Timestamp.now()
        )

        // Crear el documento en Firestore
        val docRef = gruposRef.add(
            hashMapOf(
                "nombre" to nuevoGrupo.nombre,
                "codigo" to nuevoGrupo.codigo,
                "creadoPor" to nuevoGrupo.creadoPor,
                "miembros" to nuevoGrupo.miembros,
                "totalMiembros" to nuevoGrupo.totalMiembros,
                "creadoEn" to nuevoGrupo.creadoEn
            )
        ).await()

        nuevoGrupo.copy(id = docRef.id)
    }

    // Une al usuario actual al grupo con ese código
    suspend fun unirseAGrupo(codigo: String): Result<Grupo> = runCatching {
        val userId = auth.currentUser?.uid
            ?: throw Exception("Usuario no autenticado")

        val codigoLimpio = codigo.trim().uppercase()

        // Buscar el grupo por código
        val snapshot = gruposRef
            .whereEqualTo("codigo", codigoLimpio)
            .get()
            .await()

        if (snapshot.isEmpty) {
            throw Exception("Código inválido o grupo no encontrado")
        }

        val doc = snapshot.documents.first()
        val grupoId = doc.id
        val miembros = doc.get("miembros") as? List<*> ?: emptyList<String>()

        if (userId in miembros) {
            throw Exception("Ya eres miembro de este grupo")
        }

        // Agregar userId a la lista de miembros usando arrayUnion
        gruposRef.document(grupoId).update(
            mapOf(
                "miembros" to FieldValue.arrayUnion(userId),
                "totalMiembros" to (miembros.size + 1)
            )
        ).await()

        Grupo(
            id = grupoId,
            nombre = doc.getString("nombre") ?: "",
            codigo = doc.getString("codigo") ?: "",
            creadoPor = doc.getString("creadoPor") ?: "",
            miembros = miembros.filterIsInstance<String>() + userId,
            totalMiembros = miembros.size + 1,
            creadoEn = doc.getTimestamp("creadoEn")
        )
    }

    // Obtiene todos los grupos del usuario actual en tiempo real
    fun getMisGrupos(userId: String): Flow<List<Grupo>> = callbackFlow {
        val listener = gruposRef
            .whereArrayContains("miembros", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val grupos = snapshot?.documents?.map { doc ->
                    Grupo(
                        id = doc.id,
                        nombre = doc.getString("nombre") ?: "",
                        codigo = doc.getString("codigo") ?: "",
                        creadoPor = doc.getString("creadoPor") ?: "",
                        miembros = (doc.get("miembros") as? List<*>)
                            ?.filterIsInstance<String>() ?: emptyList(),
                        totalMiembros = (doc.getLong("totalMiembros") ?: 0L).toInt(),
                        creadoEn = doc.getTimestamp("creadoEn")
                    )
                } ?: emptyList()
                trySend(grupos)
            }
        awaitClose { listener.remove() }
    }

    // Obtiene ranking interno de un grupo específico
    fun getRankingGrupo(grupoId: String): Flow<List<RankingItem>> = callbackFlow {
        val listener = db.collection("ranking_grupos")
            .document(grupoId)
            .collection("miembros")
            .orderBy("puntosTotal", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val ranking = snapshot?.documents?.mapNotNull { doc ->
                    val puntos = (doc.getLong("puntosTotal") ?: 0L).toInt()
                    val aciertos = (doc.getLong("aciertosTotal") ?: 0L).toInt()
                    RankingItem(
                        userId = doc.id,
                        nombre = doc.getString("nombre") ?: "Usuario",
                        fotoUrl = doc.getString("fotoUrl") ?: "",
                        puntosTotal = puntos,
                        aciertosTotal = aciertos
                    )
                } ?: emptyList()
                trySend(ranking)
            }
        awaitClose { listener.remove() }
    }

    // Abandona un grupo (elimina al userId de la lista de miembros)
    suspend fun abandonarGrupo(grupoId: String): Result<Unit> = runCatching {
        val userId = auth.currentUser?.uid
            ?: throw Exception("Usuario no autenticado")

        val docRef = gruposRef.document(grupoId)
        val doc = docRef.get().await()
        val miembros = (doc.get("miembros") as? List<*>)
            ?.filterIsInstance<String>() ?: emptyList()

        docRef.update(
            mapOf(
                "miembros" to FieldValue.arrayRemove(userId),
                "totalMiembros" to maxOf(0, miembros.size - 1)
            )
        ).await()
    }
}
