package com.quinielabetplay.data.model

import com.google.gson.annotations.SerializedName

data class PartidoDTO(
    @SerializedName("idEvent") val idEvent: String = "",
    @SerializedName("strEvent") val strEvent: String = "",
    @SerializedName("strHomeTeam") val equipoLocal: String = "",
    @SerializedName("strAwayTeam") val equipoVisitante: String = "",
    @SerializedName("dateEvent") val fecha: String = "",
    @SerializedName("strTime") val hora: String = "",
    @SerializedName("intHomeScore") val golesLocal: String? = null,
    @SerializedName("intAwayScore") val golesVisitante: String? = null,
    @SerializedName("strStatus") val estado: String = "",
    @SerializedName("intRound") val jornada: String = "",
    @SerializedName("strThumb") val imagen: String? = null,
    @SerializedName("strHomeTeamBadge") val logoLocal: String? = null,
    @SerializedName("strAwayTeamBadge") val logoVisitante: String? = null
)

data class EventsResponse(
    @SerializedName("events") val events: List<PartidoDTO>?
)
