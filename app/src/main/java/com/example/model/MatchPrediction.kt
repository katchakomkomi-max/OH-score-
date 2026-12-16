package com.example.model

data class TeamStats(
  val teamId: Long,
  val teamName: String,
  val shortName: String,
  val tla: String,
  val crestUrl: String?,
  val position: Int,
  val playedGames: Int,
  val points: Int,
  val goalsFor: Int,
  val goalsAgainst: Int,
  val goalsForPerMatch: Double,
  val goalsAgainstPerMatch: Double,
  val attackStrength: Double,
  val defenseStrength: Double,
  val form: String?,
  val hasStandingData: Boolean,
)

data class ExactScoreProbability(
  val homeGoals: Int,
  val awayGoals: Int,
  val probability: Double,
) {
  val scoreLabel: String
    get() = "$homeGoals-$awayGoals"
}

data class PoissonAnalysis(
  val expectedHomeGoals: Double,
  val expectedAwayGoals: Double,
  val homeWinProbability: Double,
  val drawProbability: Double,
  val awayWinProbability: Double,
  val topExactScores: List<ExactScoreProbability>,
  val over25Probability: Double,
  val bttsProbability: Double,
  val scoreMatrix: List<List<Double>>,
)

data class AnalyzedMatch(
  val matchId: Long,
  val competition: Competition,
  val utcDate: String,
  val formattedDateTime: String,
  val status: String,
  val matchday: Int?,
  val venue: String?,
  val homeTeam: TeamStats,
  val awayTeam: TeamStats,
  val leagueAvgGoalsPerTeam: Double,
  val analysis: PoissonAnalysis,
)
