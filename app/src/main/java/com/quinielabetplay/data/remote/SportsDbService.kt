package com.quinielabetplay.data.remote

import com.quinielabetplay.data.model.EventsResponse
import com.quinielabetplay.data.model.TeamsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface SportsDbService {

    @GET("eventsnextleague.php")
    suspend fun getProximosPartidos(
        @Query("id") leagueId: String = "4497"
    ): EventsResponse

    @GET("eventspastleague.php")
    suspend fun getUltimosResultados(
        @Query("id") leagueId: String = "4497"
    ): EventsResponse

    @GET("search_all_teams.php")
    suspend fun getEquiposColombia(
        @Query("s") sport: String = "Soccer",
        @Query("c") country: String = "Colombia"
    ): TeamsResponse
}
