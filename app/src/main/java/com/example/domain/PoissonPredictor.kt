package com.example.domain

import com.example.model.ExactScoreProbability
import com.example.model.PoissonAnalysis
import com.example.model.TableEntryDto
import com.example.model.TeamDto
import com.example.model.TeamStats
import kotlin.math.exp
import kotlin.math.pow

object PoissonPredictor {
  private const val MAX_GOALS = 7
  private const val DEFAULT_LEAGUE_AVG_GOALS = 1.35
  private const val HOME_ADVANTAGE_FACTOR = 1.08
  private const val AWAY_FACTOR = 0.92
  private const val MIN_STRENGTH = 0.35
  private const val MAX_STRENGTH = 2.60
  private const val MIN_LAMBDA = 0.25
  private const val MAX_LAMBDA = 4.20

  fun computeLeagueAverageGoalsPerTeam(entries: List<TableEntryDto>): Double {
    val validEntries = entries.filter { it.playedGames > 0 }
    if (validEntries.isEmpty()) return DEFAULT_LEAGUE_AVG_GOALS
    val totalGoals = validEntries.sumOf { it.goalsFor }
    val totalGames = validEntries.sumOf { it.playedGames }
    if (totalGames <= 0) return DEFAULT_LEAGUE_AVG_GOALS
    return (totalGoals.toDouble() / totalGames.toDouble()).coerceIn(0.60, 2.50)
  }

  fun buildTeamStats(
    team: TeamDto,
    tableEntry: TableEntryDto?,
    leagueAvgGoalsPerTeam: Double,
  ): TeamStats {
    val teamId = team.id ?: tableEntry?.team?.id ?: 0L
    val fullName = team.name ?: tableEntry?.team?.name ?: "Équipe"
    val shortName = team.shortName?.takeIf { it.isNotBlank() }
      ?: tableEntry?.team?.shortName?.takeIf { it.isNotBlank() }
      ?: fullName
    val tla = team.tla?.takeIf { it.isNotBlank() }
      ?: tableEntry?.team?.tla?.takeIf { it.isNotBlank() }
      ?: shortName.take(3).uppercase()
    val crestUrl = team.crest ?: tableEntry?.team?.crest

    if (tableEntry == null || tableEntry.playedGames <= 0) {
      return TeamStats(
        teamId = teamId,
        teamName = fullName,
        shortName = shortName,
        tla = tla,
        crestUrl = crestUrl,
        position = tableEntry?.position ?: 0,
        playedGames = 0,
        points = tableEntry?.points ?: 0,
        goalsFor = 0,
        goalsAgainst = 0,
        goalsForPerMatch = leagueAvgGoalsPerTeam,
        goalsAgainstPerMatch = leagueAvgGoalsPerTeam,
        attackStrength = 1.0,
        defenseStrength = 1.0,
        form = tableEntry?.form,
        hasStandingData = false,
      )
    }

    val played = tableEntry.playedGames.toDouble()
    val gfPerMatch = tableEntry.goalsFor.toDouble() / played
    val gaPerMatch = tableEntry.goalsAgainst.toDouble() / played
    val safeLeagueAvg = leagueAvgGoalsPerTeam.coerceAtLeast(0.50)

    val rawAttack = gfPerMatch / safeLeagueAvg
    val rawDefense = gaPerMatch / safeLeagueAvg

    return TeamStats(
      teamId = teamId,
      teamName = fullName,
      shortName = shortName,
      tla = tla,
      crestUrl = crestUrl,
      position = tableEntry.position,
      playedGames = tableEntry.playedGames,
      points = tableEntry.points,
      goalsFor = tableEntry.goalsFor,
      goalsAgainst = tableEntry.goalsAgainst,
      goalsForPerMatch = gfPerMatch,
      goalsAgainstPerMatch = gaPerMatch,
      attackStrength = rawAttack.coerceIn(MIN_STRENGTH, MAX_STRENGTH),
      defenseStrength = rawDefense.coerceIn(MIN_STRENGTH, MAX_STRENGTH),
      form = tableEntry.form,
      hasStandingData = true,
    )
  }

  fun predictMatch(
    homeStats: TeamStats,
    awayStats: TeamStats,
    leagueAvgGoalsPerTeam: Double,
  ): PoissonAnalysis {
    val safeAvg = leagueAvgGoalsPerTeam.coerceAtLeast(0.50)
    val lambdaHome =
      (safeAvg * homeStats.attackStrength * awayStats.defenseStrength * HOME_ADVANTAGE_FACTOR)
        .coerceIn(MIN_LAMBDA, MAX_LAMBDA)
    val lambdaAway =
      (safeAvg * awayStats.attackStrength * homeStats.defenseStrength * AWAY_FACTOR)
        .coerceIn(MIN_LAMBDA, MAX_LAMBDA)

    val homeDist = DoubleArray(MAX_GOALS + 1) { k -> poissonProbability(lambdaHome, k) }
    val awayDist = DoubleArray(MAX_GOALS + 1) { k -> poissonProbability(lambdaAway, k) }

    val rawMatrix = Array(MAX_GOALS + 1) { i ->
      DoubleArray(MAX_GOALS + 1) { j -> homeDist[i] * awayDist[j] }
    }
    val matrixSum = rawMatrix.sumOf { row -> row.sum() }.coerceAtLeast(1e-9)

    var homeWin = 0.0
    var draw = 0.0
    var awayWin = 0.0
    var over25 = 0.0
    var btts = 0.0
    val exactScores = ArrayList<ExactScoreProbability>((MAX_GOALS + 1) * (MAX_GOALS + 1))

    val normalizedMatrix = List(MAX_GOALS + 1) { i ->
      List(MAX_GOALS + 1) { j ->
        val p = rawMatrix[i][j] / matrixSum
        when {
          i > j -> homeWin += p
          i == j -> draw += p
          else -> awayWin += p
        }
        if (i + j >= 3) over25 += p
        if (i >= 1 && j >= 1) btts += p
        exactScores.add(ExactScoreProbability(homeGoals = i, awayGoals = j, probability = p))
        p
      }
    }

    val topScores = exactScores.sortedByDescending { it.probability }.take(3)

    return PoissonAnalysis(
      expectedHomeGoals = lambdaHome,
      expectedAwayGoals = lambdaAway,
      homeWinProbability = homeWin,
      drawProbability = draw,
      awayWinProbability = awayWin,
      topExactScores = topScores,
      over25Probability = over25,
      bttsProbability = btts,
      scoreMatrix = normalizedMatrix,
    )
  }

  fun poissonProbability(lambda: Double, k: Int): Double {
    if (k < 0) return 0.0
    val safeLambda = lambda.coerceAtLeast(0.0)
    return exp(-safeLambda) * safeLambda.pow(k.toDouble()) / factorial(k)
  }

  private fun factorial(n: Int): Double {
    var result = 1.0
    for (i in 2..n) {
      result *= i.toDouble()
    }
    return result
  }
}
