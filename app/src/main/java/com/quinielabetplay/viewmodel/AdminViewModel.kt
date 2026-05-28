package com.quinielabetplay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quinielabetplay.data.repository.VotosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {
    private val votosRepo = VotosRepository()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun ingresarResultado(
        idEvent: String,
        equipoLocal: String,
        equipoVisitante: String,
        golesL: Int,
        golesV: Int
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _mensaje.value = null

            val resultado = votosRepo.ingresarResultado(
                idEvent = idEvent,
                golesLocal = golesL,
                golesVisitante = golesV,
                equipoLocal = equipoLocal,
                equipoVisitante = equipoVisitante
            )

            resultado.onSuccess {
                val ganador = when {
                    golesL > golesV -> "Victoria $equipoLocal ($golesL-$golesV)"
                    golesL == golesV -> "Empate ($golesL-$golesV)"
                    else -> "Victoria $equipoVisitante ($golesL-$golesV)"
                }
                _mensaje.value = "✅ Resultado registrado: $ganador. Puntos distribuidos."
            }.onFailure { e ->
                _mensaje.value = "❌ Error al registrar resultado: ${e.message}"
            }

            _isLoading.value = false
        }
    }

    fun enviarNotificacion(titulo: String, mensajeVal: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _mensaje.value = null

            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            db.collection("jornada_activa")
                .document("notificacion")
                .set(mapOf(
                    "titulo" to titulo,
                    "mensaje" to mensajeVal,
                    "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                ))
                .addOnSuccessListener {
                    _mensaje.value = "✅ Notificación registrada en Firestore. Se enviará a 'alertas_jornadas'."
                }
                .addOnFailureListener { e ->
                    _mensaje.value = "❌ Error al guardar notificación: ${e.message}"
                }
            _isLoading.value = false
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
