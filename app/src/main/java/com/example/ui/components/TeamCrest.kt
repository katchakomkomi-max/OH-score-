package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.TextPrimary

@Composable
fun TeamCrest(
  crestUrl: String?,
  tla: String,
  teamName: String,
  accentColor: Color,
  size: Dp = 40.dp,
  modifier: Modifier = Modifier,
) {
  val isRasterImage =
    !crestUrl.isNullOrBlank() &&
      !crestUrl.endsWith(".svg", ignoreCase = true)

  if (isRasterImage) {
    SubcomposeAsyncImage(
      model = crestUrl,
      contentDescription = "Blason $teamName",
      contentScale = ContentScale.Fit,
      modifier =
        modifier
          .size(size)
          .clip(CircleShape)
          .background(CardSurfaceElevated)
          .border(1.dp, BorderHairline, CircleShape)
          .padding(5.dp),
      loading = { MonogramBadge(tla = tla, accentColor = accentColor, size = size) },
      error = { MonogramBadge(tla = tla, accentColor = accentColor, size = size) },
    )
  } else {
    MonogramBadge(
      tla = tla,
      accentColor = accentColor,
      size = size,
      modifier = modifier,
    )
  }
}

@Composable
private fun MonogramBadge(
  tla: String,
  accentColor: Color,
  size: Dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(accentColor.copy(alpha = 0.14f))
        .border(1.2.dp, accentColor.copy(alpha = 0.45f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = tla.take(3).uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = TextPrimary,
    )
  }
}
