package com.example.data

import com.example.model.MatchesResponse
import com.example.model.StandingsResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface FootballDataApi {
  @GET("competitions/{code}/matches")
  suspend fun getMatches(
    @Path("code") competitionCode: String,
    @Query("status") status: String = "SCHEDULED",
    @Header("X-Auth-Token") apiKey: String,
  ): MatchesResponse

  @GET("competitions/{code}/standings")
  suspend fun getStandings(
    @Path("code") competitionCode: String,
    @Header("X-Auth-Token") apiKey: String,
  ): StandingsResponse
}
