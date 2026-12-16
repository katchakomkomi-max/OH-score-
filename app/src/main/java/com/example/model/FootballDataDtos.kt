package com.example.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MatchesResponse(
  val matches: List<MatchDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MatchDto(
  val id: Long,
  val utcDate: String,
  val status: String,
  val matchday: Int? = null,
  val stage: String? = null,
  val group: String? = null,
  val venue: String? = null,
  val homeTeam: TeamDto,
  val awayTeam: TeamDto,
)

@JsonClass(generateAdapter = true)
data class TeamDto(
  val id: Long? = null,
  val name: String? = null,
  val shortName: String? = null,
  val tla: String? = null,
  val crest: String? = null,
)

@JsonClass(generateAdapter = true)
data class StandingsResponse(
  val standings: List<StandingGroupDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class StandingGroupDto(
  val stage: String? = null,
  val type: String? = null,
  val group: String? = null,
  val table: List<TableEntryDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class TableEntryDto(
  val position: Int = 0,
  val team: TeamDto,
  val playedGames: Int = 0,
  val won: Int = 0,
  val draws: Int = 0,
  val lost: Int = 0,
  val points: Int = 0,
  val goalsFor: Int = 0,
  val goalsAgainst: Int = 0,
  val goalDifference: Int = 0,
  val form: String? = null,
)
