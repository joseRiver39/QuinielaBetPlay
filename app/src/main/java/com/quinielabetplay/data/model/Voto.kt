package com.quinielabetplay.data.model

import com.google.firebase.Timestamp

data class Voto(
    val userId: String = "",
    val idEvent: String = "",
    val prediccion: String = "",       // "local" | "empate" | "visitante"
    val equipoLocal: String = "",
    val equipoVisitante: String = "",
    val timestamp: Timestamp? = null,
    val esCorrecta: Boolean? = null
)
