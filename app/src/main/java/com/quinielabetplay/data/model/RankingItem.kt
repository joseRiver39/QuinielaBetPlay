package com.quinielabetplay.data.model

data class RankingItem(
    val userId: String = "",
    val nombre: String = "",
    val fotoUrl: String = "",
    val puntosTotal: Int = 0,
    val aciertosTotal: Int = 0
)
