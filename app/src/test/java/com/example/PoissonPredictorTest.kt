package com.example

import com.example.domain.PoissonPredictor
import com.example.model.TableEntryDto
import com.example.model.TeamDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PoissonPredictorTest {

  @Test
  fun `poisson distribution sums to 1 across 1 X 2 outcomes`() {
    val strongHome = TeamDto(id = 1, name = "Paris Saint-Germain", shortName = "PSG", tla = "PSG")
    val avgAway = TeamDto(id = 2, name = "FC Nantes", shortName = "Nantes", tla = "FCN")

    val entries =
      listOf(
        TableEntryDto(
          position = 1,
          team = strongHome,
          playedGames = 15,
          points = 37,
          goalsFor = 36,
          goalsAgainst = 12,
        ),
        TableEntryDto(
          position = 12,
          team = avgAway,
          playedGames = 15,
          points = 18,
          goalsFor = 15,
          goalsAgainst = 24,
        ),
      )

    val leagueAvg = PoissonPredictor.computeLeagueAverageGoalsPerTeam(entries)
    assertEquals(1.70, leagueAvg, 0.01)

    val homeStats = PoissonPredictor.buildTeamStats(strongHome, entries[0], leagueAvg)
    val awayStats = PoissonPredictor.buildTeamStats(avgAway, entries[1], leagueAvg)
    val analysis = PoissonPredictor.predictMatch(homeStats, awayStats, leagueAvg)

    val outcomeSum =
      analysis.homeWinProbability + analysis.drawProbability + analysis.awayWinProbability
    assertEquals(1.0, outcomeSum, 1e-6)
    assertTrue(analysis.homeWinProbability > analysis.awayWinProbability)
    assertEquals(3, analysis.topExactScores.size)
    assertTrue(
      analysis.topExactScores[0].probability >= analysis.topExactScores[1].probability &&
        analysis.topExactScores[1].probability >= analysis.topExactScores[2].probability
    )
    assertTrue(analysis.over25Probability in 0.0..1.0)
    assertTrue(analysis.bttsProbability in 0.0..1.0)
  }

  @Test
  fun `missing standing data falls back safely to neutral strengths`() {
    val teamA = TeamDto(id = 10, name = "Equipe A", shortName = "Eq A", tla = "EQA")
    val teamB = TeamDto(id = 11, name = "Equipe B", shortName = "Eq B", tla = "EQB")

    val statsA = PoissonPredictor.buildTeamStats(teamA, null, 1.35)
    val statsB = PoissonPredictor.buildTeamStats(teamB, null, 1.35)
    assertEquals(1.0, statsA.attackStrength, 1e-6)
    assertEquals(1.0, statsB.defenseStrength, 1e-6)

    val analysis = PoissonPredictor.predictMatch(statsA, statsB, 1.35)
    assertTrue(analysis.expectedHomeGoals > analysis.expectedAwayGoals)
    assertEquals(3, analysis.topExactScores.size)
  }
}
