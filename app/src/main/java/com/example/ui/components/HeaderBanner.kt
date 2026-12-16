package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HeaderBanner(
  hasApiKey: Boolean,
  isRefreshing: Boolean,
  onRefreshClick: () -> Unit,
  onSettingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .background(ObsidianBg)
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_stadium_header_1797357518762),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      alpha = 0.42f,
      modifier = Modifier.matchParentSize(),
    )

    Box(
      modifier =
        Modifier
          .matchParentSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  ObsidianBg.copy(alpha = 0.55f),
                  ObsidianBg.copy(alpha = 0.85f),
                  ObsidianBg,
                )
            )
          )
    )

    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  Brush.linearGradient(
                    colors = listOf(EmeraldPrimary, Color(0xFF059669))
                  )
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Analytics,
              contentDescription = "Icône PoissonFoot",
              tint = ObsidianBg,
              modifier = Modifier.size(22.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = stringResource(id = R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Loi de Poisson · Football-Data v4",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            color = if (hasApiKey) EmeraldContainer else AmberContainer,
            shape = RoundedCornerShape(50),
            modifier =
              Modifier.border(
                width = 1.dp,
                color = if (hasApiKey) EmeraldPrimary.copy(alpha = 0.45f) else AmberAccent.copy(alpha = 0.5f),
                shape = RoundedCornerShape(50),
              ),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (hasApiKey) EmeraldBright else AmberAccent)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (hasApiKey) "API active" else "Clé requise",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (hasApiKey) EmeraldBright else AmberAccent,
              )
            }
          }

          IconButton(
            onClick = onRefreshClick,
            enabled = hasApiKey && !isRefreshing,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("refresh_button")
                .clip(CircleShape)
                .background(CardSurfaceElevated.copy(alpha = 0.85f)),
          ) {
            if (isRefreshing) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = EmeraldBright,
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = stringResource(id = R.string.refresh),
                tint = if (hasApiKey) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp),
              )
            }
          }

          IconButton(
            onClick = onSettingsClick,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("settings_button")
                .clip(CircleShape)
                .background(CardSurfaceElevated.copy(alpha = 0.85f))
                .border(1.dp, BorderHairline, CircleShape),
          ) {
            Icon(
              imageVector = if (hasApiKey) Icons.Rounded.Settings else Icons.Rounded.Key,
              contentDescription = stringResource(id = R.string.settings_title),
              tint = if (hasApiKey) TextPrimary else AmberAccent,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}
