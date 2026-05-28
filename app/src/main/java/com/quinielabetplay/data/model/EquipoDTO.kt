package com.quinielabetplay.data.model

import com.google.gson.annotations.SerializedName

data class EquipoDTO(
    @SerializedName("idTeam") val idTeam: String = "",
    @SerializedName("strTeam") val nombre: String = "",
    @SerializedName("strBadge") val escudo: String? = null,
    @SerializedName("strStadium") val estadio: String? = null,
    @SerializedName("strColour1") val color1: String? = null,
    @SerializedName("strDescriptionES") val descripcion: String? = null
)

data class TeamsResponse(
    @SerializedName("teams") val teams: List<EquipoDTO>?
)
