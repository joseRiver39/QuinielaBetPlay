package com.quinielabetplay.data.model

import com.google.firebase.Timestamp

// Responsabilidad: Modelo de datos para un grupo privado de quiniela entre amigos.
data class Grupo(
    val id: String = "",
    val nombre: String = "",
    val codigo: String = "",           // 6 caracteres únicos ej: "XK94BN"
    val creadoPor: String = "",        // userId del creador
    val miembros: List<String> = emptyList(),
    val totalMiembros: Int = 0,
    val creadoEn: Timestamp? = null
)
