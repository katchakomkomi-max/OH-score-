package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AnalyzedMatch
import com.example.model.TeamStats
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAway
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailBottomSheet(
  match: AnalyzedMatch,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = SlateSurface,
    contentColor = TextPrimary,
    modifier = Modifier.testTag("match_detail_sheet"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 8.dp)
          .padding(bottom = 20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header
      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
          text = "${match.competition.displayName} · ${match.formattedDateTime}",
          style = MaterialTheme.typography.bodySmall,
          color = EmeraldBright,
        )
        if (!match.venue.isNullOrBlank()) {
          Text(
            text = match.venue,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            TeamCrest(
              crestUrl = match.homeTeam.crestUrl,
              tla = match.homeTeam.tla,
              teamName = match.homeTeam.shortName,
              accentColor = EmeraldPrimary,
              size = 46.dp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = match.homeTeam.shortName,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "λ = ${formatDecimal(match.analysis.expectedHomeGoals)} buts",
              style = MaterialTheme.typography.labelMedium,
              color = EmeraldBright,
            )
          }

          Text(
            text = "VS",
            style = MaterialTheme.typography.titleMedium,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 12.dp),
          )

          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            TeamCrest(
              crestUrl = match.awayTeam.crestUrl,
              tla = match.awayTeam.tla,
              teamName = match.awayTeam.shortName,
              accentColor = SkyAway,
              size = 46.dp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = match.awayTeam.shortName,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "λ = ${formatDecimal(match.analysis.expectedAwayGoals)} buts",
              style = MaterialTheme.typography.labelMedium,
              color = SkyAway,
            )
          }
        }
      }

      HorizontalDivider(color = BorderHairline)

      // Attack / Defense Indices
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "FORCE OFFENSIVE & DÉFENSIVE",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = TextSecondary,
          )
          Text(
            text = "Moy. ligue : ${formatDecimal(match.leagueAvgGoalsPerTeam)} b/m",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          TeamStrengthCard(
            team = match.homeTeam,
            roleLabel = "Domicile",
            accentColor = EmeraldBright,
            modifier = Modifier.weight(1f),
          )
          TeamStrengthCard(
            team = match.awayTeam,
            roleLabel = "Extérieur",
            accentColor = SkyAway,
            modifier = Modifier.weight(1f),
          )
        }
      }

      HorizontalDivider(color = BorderHairline)

      // Score Matrix 0..4 x 0..4
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "MATRICE DE POISSON (SCORES 0 À 4 BUTS)",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = TextSecondary,
        )
        Text(
          text = "Lignes : ${match.homeTeam.tla} (Dom.) · Colonnes : ${match.awayTeam.tla} (Ext.)",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted,
        )

        val matrix = match.analysis.scoreMatrix
        val maxCellProb =
          (0..4).maxOf { i -> (0..4).maxOf { j -> matrix[i][j] } }.coerceAtLeast(0.01)

        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(CardSurface)
              .border(1.dp, BorderHairline, RoundedCornerShape(14.dp))
              .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          // Header row for away goals 0..4
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(modifier = Modifier.width(26.dp))
            for (j in 0..4) {
              Text(
                text = "${match.awayTeam.tla} $j",
                style = MaterialTheme.typography.labelSmall,
                color = SkyAway,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
              )
            }
          }

          for (i in 0..4) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "$i",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = EmeraldBright,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(26.dp),
              )
              for (j in 0..4) {
                val p = matrix[i][j]
                val intensity = (p / maxCellProb).toFloat().coerceIn(0f, 1f)
                val isTop =
                  match.analysis.topExactScores.any { it.homeGoals == i && it.awayGoals == j }
                val cellBg =
                  when {
                    isTop -> AmberAccent.copy(alpha = 0.22f + intensity * 0.22f)
                    else -> EmeraldPrimary.copy(alpha = 0.05f + intensity * 0.26f)
                  }
                val cellBorder = if (isTop) AmberAccent.copy(alpha = 0.7f) else BorderHairline

                Column(
                  modifier =
                    Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(8.dp))
                      .background(cellBg)
                      .border(1.dp, cellBorder, RoundedCornerShape(8.dp))
                      .padding(vertical = 6.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "$i-$j",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                  )
                  Text(
                    text = String.format(java.util.Locale.FRANCE, "%.1f%%", p * 100.0),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isTop) AmberAccent else TextSecondary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TeamStrengthCard(
  team: TeamStats,
  roleLabel: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(CardSurfaceElevated)
        .border(1.dp, BorderHairline, RoundedCornerShape(14.dp))
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = roleLabel.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = accentColor,
    )
    StatRow(
      label = "Attaque",
      value = "${formatDecimal(team.attackStrength)}x",
      valueColor = EmeraldBright,
    )
    StatRow(
      label = "Défense (enc.)",
      value = "${formatDecimal(team.defenseStrength)}x",
      valueColor = AmberAccent,
    )
    StatRow(
      label = "Marqués / m",
      value = formatDecimal(team.goalsForPerMatch),
      valueColor = TextPrimary,
    )
    StatRow(
      label = "Encaissés / m",
      value = formatDecimal(team.goalsAgainstPerMatch),
      valueColor = TextPrimary,
    )
    if (team.hasStandingData) {
      StatRow(
        label = "Matchs joués",
        value = "${team.playedGames} (${team.points} pts)",
        valueColor = TextSecondary,
      )
    }
  }
}

@Composable
private fun StatRow(
  label: String,
  value: String,
  valueColor: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = TextSecondary,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = valueColor,
    )
  }
}
