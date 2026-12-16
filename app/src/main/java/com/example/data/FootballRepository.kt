package com.example.data

import com.example.domain.PoissonPredictor
import com.example.model.AnalyzedMatch
import com.example.model.Competition
import com.example.model.TableEntryDto
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException

data class CompetitionPredictionBundle(
  val competition: Competition,
  val matches: List<AnalyzedMatch>,
  val leagueAvgGoalsPerTeam: Double,
  val standingsCount: Int,
  val fetchedAtMillis: Long,
)

sealed class ApiError(message: String? = null) : Exception(message) {
  data object MissingApiKey : ApiError("Clé API manquante")
  data object InvalidApiKey : ApiError("Clé API invalide")
  data object RateLimited : ApiError("Limite de requêtes atteinte")
  data class HttpFailure(val code: Int, override val message: String) : ApiError(message)
  data class NetworkFailure(override val message: String) : ApiError(message)
}

class FootballRepository(private val api: FootballDataApi) {
  private val cache = ConcurrentHashMap<Competition, CachedEntry>()

  private data class CachedEntry(
    val apiKey: String,
    val bundle: CompetitionPredictionBundle,
  )

  suspend fun getCompetitionAnalysis(
    competition: Competition,
    apiKey: String,
    forceRefresh: Boolean = false,
  ): Result<CompetitionPredictionBundle> {
    val trimmedKey = apiKey.trim()
    if (trimmedKey.isEmpty()) {
      return Result.failure(ApiError.MissingApiKey)
    }

    val now = System.currentTimeMillis()
    if (!forceRefresh) {
      val cached = cache[competition]
      if (cached != null && cached.apiKey == trimmedKey && (now - cached.bundle.fetchedAtMillis) < CACHE_TTL_MS) {
        return Result.success(cached.bundle)
      }
    }

    return try {
      val bundle = coroutineScope {
        val standingsDeferred = async { api.getStandings(competition.code, trimmedKey) }
        val scheduledDeferred = async {
          api.getMatches(
            competitionCode = competition.code,
            status = "SCHEDULED",
            apiKey = trimmedKey,
          )
        }

        val standingsResponse = standingsDeferred.await()
        var matchesResponse = scheduledDeferred.await()

        // Dans l'API Football-Data v4, les prochains matchs avec horaire confirme ont parfois le statut TIMED.
        if (matchesResponse.matches.isEmpty()) {
          matchesResponse =
            api.getMatches(
              competitionCode = competition.code,
              status = "TIMED",
              apiKey = trimmedKey,
            )
        }

        val totalTableEntries = extractTotalTableEntries(standingsResponse.standings)
        val tableByTeamId =
          totalTableEntries.mapNotNull { entry -> entry.team.id?.let { id -> id to entry } }.toMap()
        val leagueAvgGoals = PoissonPredictor.computeLeagueAverageGoalsPerTeam(totalTableEntries)

        val analyzedMatches =
          matchesResponse.matches
            .sortedBy { it.utcDate }
            .map { match ->
              val homeEntry = match.homeTeam.id?.let { tableByTeamId[it] }
              val awayEntry = match.awayTeam.id?.let { tableByTeamId[it] }
              val homeStats = PoissonPredictor.buildTeamStats(match.homeTeam, homeEntry, leagueAvgGoals)
              val awayStats = PoissonPredictor.buildTeamStats(match.awayTeam, awayEntry, leagueAvgGoals)
              val analysis = PoissonPredictor.predictMatch(homeStats, awayStats, leagueAvgGoals)

              AnalyzedMatch(
                matchId = match.id,
                competition = competition,
                utcDate = match.utcDate,
                formattedDateTime = formatMatchDate(match.utcDate),
                status = match.status,
                matchday = match.matchday,
                venue = match.venue,
                homeTeam = homeStats,
                awayTeam = awayStats,
                leagueAvgGoalsPerTeam = leagueAvgGoals,
                analysis = analysis,
              )
            }

        CompetitionPredictionBundle(
          competition = competition,
          matches = analyzedMatches,
          leagueAvgGoalsPerTeam = leagueAvgGoals,
          standingsCount = totalTableEntries.size,
          fetchedAtMillis = now,
        )
      }

      cache[competition] = CachedEntry(apiKey = trimmedKey, bundle = bundle)
      Result.success(bundle)
    } catch (e: HttpException) {
      val mapped =
        when (e.code()) {
          401, 403 -> ApiError.InvalidApiKey
          429 -> ApiError.RateLimited
          else -> ApiError.HttpFailure(e.code(), "Erreur API Football-Data (${e.code()})")
        }
      Result.failure(mapped)
    } catch (e: IOException) {
      Result.failure(ApiError.NetworkFailure(e.localizedMessage ?: "Erreur réseau"))
    } catch (e: Exception) {
      Result.failure(ApiError.NetworkFailure(e.localizedMessage ?: "Erreur inattendue"))
    }
  }

  fun clearCache() {
    cache.clear()
  }

  private fun extractTotalTableEntries(
    standings: List<com.example.model.StandingGroupDto>,
  ): List<TableEntryDto> {
    val totalGroups = standings.filter { it.type.equals("TOTAL", ignoreCase = true) }
    val selected = if (totalGroups.isNotEmpty()) totalGroups else standings
    return selected.flatMap { it.table }
  }

  companion object {
    private const val CACHE_TTL_MS = 5 * 60 * 1000L

    fun formatMatchDate(utcIso: String): String {
      return try {
        val parser =
          SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
          }
        val date = parser.parse(utcIso) ?: return utcIso
        val formatter =
          SimpleDateFormat("EEE d MMM · HH:mm", Locale.FRANCE).apply {
            timeZone = TimeZone.getDefault()
          }
        formatter.format(date).replaceFirstChar { it.uppercase(Locale.FRANCE) }
      } catch (_: Exception) {
        utcIso
      }
    }
  }
}
