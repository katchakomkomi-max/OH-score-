package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Competition
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CompetitionTabs(
  selectedCompetition: Competition,
  onSelectCompetition: (Competition) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Competition.entries.forEach { competition ->
      val isSelected = competition == selectedCompetition
      val bgColor by
        animateColorAsState(
          targetValue = if (isSelected) EmeraldContainer else CardSurface,
          animationSpec = tween(200),
          label = "tabBg",
        )
      val borderColor by
        animateColorAsState(
          targetValue = if (isSelected) EmeraldPrimary else BorderHairline,
          animationSpec = tween(200),
          label = "tabBorder",
        )

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onSelectCompetition(competition) }
            .testTag("tab_${competition.code}")
            .padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (isSelected) EmeraldPrimary else BorderHairline.copy(alpha = 0.7f))
              .padding(horizontal = 6.dp, vertical = 2.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = competition.code,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isSelected) ObsidianBg else TextSecondary,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = competition.displayName,
          style =
            MaterialTheme.typography.titleSmall.copy(
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
          color = if (isSelected) EmeraldBright else TextPrimary,
        )
      }
    }
  }
}
