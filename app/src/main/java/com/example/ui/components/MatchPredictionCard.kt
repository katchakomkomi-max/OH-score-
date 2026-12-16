package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.model.ExactScoreProbability
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyAway
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun MatchPredictionCard(
  match: AnalyzedMatch,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val analysis = match.analysis
  val homePct = analysis.homeWinProbability * 100.0
  val drawPct = analysis.drawProbability * 100.0
  val awayPct = analysis.awayWinProbability * 100.0
  val over25Pct = analysis.over25Probability * 100.0
  val bttsPct = analysis.bttsProbability * 100.0

  Surface(
    color = CardSurface,
    shape = RoundedCornerShape(18.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("match_card_${match.matchId}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Top metadata row: date/time, matchday, expected goals xG pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (match.matchday != null) {
            Box(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(CardSurfaceElevated)
                  .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
              Text(
                text = "J${match.matchday}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = EmeraldBright,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
          }
          Text(
            text = match.formattedDateTime,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(CardSurfaceElevated)
              .border(1.dp, BorderHairline, RoundedCornerShape(8.dp))
              .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoGraph,
            contentDescription = null,
            tint = EmeraldBright,
            modifier = Modifier.size(13.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text =
              "xG ${formatDecimal(analysis.expectedHomeGoals)} - ${formatDecimal(analysis.expectedAwayGoals)}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Teams header row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Home team
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TeamCrest(
            crestUrl = match.homeTeam.crestUrl,
            tla = match.homeTeam.tla,
            teamName = match.homeTeam.shortName,
            accentColor = EmeraldPrimary,
            size = 38.dp,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = match.homeTeam.shortName,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                if (match.homeTeam.hasStandingData) {
                  "#${match.homeTeam.position} · ${formatDecimal(match.homeTeam.goalsForPerMatch)} BM/m"
                } else {
                  "Domicile"
                },
              style = MaterialTheme.typography.bodySmall,
              color = TextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Text(
          text = "VS",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = TextMuted,
          modifier = Modifier.padding(horizontal = 8.dp),
        )

        // Away team
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.End,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
          ) {
            Text(
              text = match.awayTeam.shortName,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              textAlign = TextAlign.End,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                if (match.awayTeam.hasStandingData) {
                  "#${match.awayTeam.position} · ${formatDecimal(match.awayTeam.goalsForPerMatch)} BM/m"
                } else {
                  "Extérieur"
                },
              style = MaterialTheme.typography.bodySmall,
              color = TextMuted,
              textAlign = TextAlign.End,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          TeamCrest(
            crestUrl = match.awayTeam.crestUrl,
            tla = match.awayTeam.tla,
            teamName = match.awayTeam.shortName,
            accentColor = SkyAway,
            size = 38.dp,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 1 / X / 2 Segmented probability bar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(50))
            .background(CardSurfaceElevated),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Box(
          modifier =
            Modifier
              .weight(homePct.toFloat().coerceAtLeast(1f))
              .fillMaxHeight()
              .background(EmeraldPrimary)
        )
        Box(
          modifier =
            Modifier
              .weight(drawPct.toFloat().coerceAtLeast(1f))
              .fillMaxHeight()
              .background(AmberAccent)
        )
        Box(
          modifier =
            Modifier
              .weight(awayPct.toFloat().coerceAtLeast(1f))
              .fillMaxHeight()
              .background(SkyAway)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // 1 / X / 2 Tiles
      val maxOutcome = maxOf(homePct, drawPct, awayPct)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutcomeTile(
          label = "1",
          subtitle = match.homeTeam.tla,
          percentage = homePct,
          accentColor = EmeraldBright,
          isLeader = homePct == maxOutcome,
          modifier = Modifier.weight(1f),
        )
        OutcomeTile(
          label = "X",
          subtitle = "Nul",
          percentage = drawPct,
          accentColor = AmberAccent,
          isLeader = drawPct == maxOutcome,
          modifier = Modifier.weight(1f),
        )
        OutcomeTile(
          label = "2",
          subtitle = match.awayTeam.tla,
          percentage = awayPct,
          accentColor = SkyAway,
          isLeader = awayPct == maxOutcome,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = BorderHairline, thickness = 1.dp)
      Spacer(modifier = Modifier.height(12.dp))

      // Top 3 exact scores
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "TOP 3 SCORES EXACTS",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = TextSecondary,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "Détails Poisson",
            style = MaterialTheme.typography.bodySmall,
            color = EmeraldBright,
          )
          Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = EmeraldBright,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        analysis.topExactScores.forEachIndexed { index, exactScore ->
          ExactScorePill(
            rank = index + 1,
            exactScore = exactScore,
            modifier = Modifier.weight(1f),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Over 2.5 & BTTS metrics
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GoalMarketPill(
          title = "Plus de 2,5 buts",
          percentage = over25Pct,
          accentColor = EmeraldBright,
          modifier = Modifier.weight(1f),
        )
        GoalMarketPill(
          title = "Les 2 équipes marquent",
          percentage = bttsPct,
          accentColor = SkyAway,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun OutcomeTile(
  label: String,
  subtitle: String,
  percentage: Double,
  accentColor: Color,
  isLeader: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(if (isLeader) accentColor.copy(alpha = 0.14f) else CardSurfaceElevated)
        .border(
          width = 1.dp,
          color = if (isLeader) accentColor.copy(alpha = 0.55f) else BorderHairline,
          shape = RoundedCornerShape(10.dp),
        )
        .padding(horizontal = 8.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = accentColor,
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = formatPercent(percentage),
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = TextPrimary,
    )
  }
}

@Composable
private fun ExactScorePill(
  rank: Int,
  exactScore: ExactScoreProbability,
  modifier: Modifier = Modifier,
) {
  val isTop = rank == 1
  val bg = if (isTop) AmberContainer.copy(alpha = 0.7f) else CardSurfaceElevated
  val border = if (isTop) AmberAccent.copy(alpha = 0.55f) else BorderHairline
  val accent = if (isTop) AmberAccent else TextSecondary

  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .background(bg)
        .border(1.dp, border, RoundedCornerShape(12.dp))
        .padding(horizontal = 8.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = "#$rank",
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = accent,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = exactScore.scoreLabel,
      style = MaterialTheme.typography.titleLarge,
      color = TextPrimary,
    )
    Text(
      text = formatPercent(exactScore.probability * 100.0),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = if (isTop) AmberAccent else EmeraldBright,
    )
  }
}

@Composable
private fun GoalMarketPill(
  title: String,
  percentage: Double,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val fraction = (percentage / 100.0).toFloat().coerceIn(0f, 1f)
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .background(CardSurfaceElevated)
        .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 9.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = formatPercent(percentage),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = accentColor,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(4.dp)
          .clip(RoundedCornerShape(50))
          .background(BorderHairline)
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth(fraction)
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .background(accentColor)
      )
    }
  }
}

fun formatPercent(value: Double): String = String.format(Locale.FRANCE, "%.1f%%", value)

fun formatDecimal(value: Double): String = String.format(Locale.FRANCE, "%.2f", value)
