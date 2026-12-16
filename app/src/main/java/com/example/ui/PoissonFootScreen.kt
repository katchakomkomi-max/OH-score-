package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CompetitionPredictionBundle
import com.example.ui.components.ApiSettingsSheet
import com.example.ui.components.CompetitionTabs
import com.example.ui.components.HeaderBanner
import com.example.ui.components.MatchDetailBottomSheet
import com.example.ui.components.MatchPredictionCard
import com.example.ui.components.formatDecimal
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PoissonFootScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = ObsidianBg,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    bottomBar = { LegalFooter() },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      HeaderBanner(
        hasApiKey = state.effectiveApiKey.isNotEmpty(),
        isRefreshing = state.isRefreshing,
        onRefreshClick = viewModel::refresh,
        onSettingsClick = viewModel::openSettings,
      )

      CompetitionTabs(
        selectedCompetition = state.selectedCompetition,
        onSelectCompetition = viewModel::selectCompetition,
      )

      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
      ) {
        when (val content = state.contentState) {
          is MatchesContentState.Loading -> LoadingState(state.selectedCompetition.displayName)
          is MatchesContentState.MissingApiKey ->
            MissingKeyState(onOpenSettings = viewModel::openSettings)
          is MatchesContentState.Error ->
            ErrorState(
              message = content.message,
              isAuthError = content.isAuthError,
              onRetry = viewModel::refresh,
              onOpenSettings = viewModel::openSettings,
            )
          is MatchesContentState.Success ->
            MatchesContent(
              bundle = content.bundle,
              searchQuery = state.searchQuery,
              onSearchChange = viewModel::updateSearchQuery,
              onMatchClick = viewModel::openMatchDetail,
            )
        }
      }
    }
  }

  if (state.isSettingsOpen) {
    ApiSettingsSheet(
      currentCustomKey = state.customApiKey,
      hasBuildConfigKey = state.hasBuildConfigKey,
      onSaveKey = viewModel::saveCustomApiKey,
      onResetKey = viewModel::resetCustomApiKey,
      onDismiss = viewModel::closeSettings,
    )
  }

  state.selectedMatchForDetail?.let { selectedMatch ->
    MatchDetailBottomSheet(
      match = selectedMatch,
      onDismiss = viewModel::closeMatchDetail,
    )
  }
}

@Composable
private fun MatchesContent(
  bundle: CompetitionPredictionBundle,
  searchQuery: String,
  onSearchChange: (String) -> Unit,
  onMatchClick: (com.example.model.AnalyzedMatch) -> Unit,
) {
  val filteredMatches =
    if (searchQuery.isBlank()) {
      bundle.matches
    } else {
      val q = searchQuery.trim().lowercase()
      bundle.matches.filter {
        it.homeTeam.teamName.lowercase().contains(q) ||
          it.homeTeam.shortName.lowercase().contains(q) ||
          it.awayTeam.teamName.lowercase().contains(q) ||
          it.awayTeam.shortName.lowercase().contains(q)
      }
    }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 720.dp
    val columns = if (isExpanded) 2 else 1

    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Search & League stats summary bar
      Column(
        modifier =
          Modifier
            .widthIn(max = if (isExpanded) 1100.dp else 640.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${filteredMatches.size} match(s) à venir",
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
          )
          Text(
            text =
              "Moy. ${bundle.competition.code} : ${formatDecimal(bundle.leagueAvgGoalsPerTeam)} buts/équipe",
            style = MaterialTheme.typography.bodySmall,
            color = EmeraldBright,
          )
        }

        if (bundle.matches.size > 3) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
              Text(
                text = "Filtrer par équipe...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
              )
            },
            singleLine = true,
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Rechercher une équipe",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp),
              )
            },
            trailingIcon = {
              AnimatedVisibility(
                visible = searchQuery.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut(),
              ) {
                IconButton(
                  onClick = { onSearchChange("") },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Effacer la recherche",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            },
            shape = RoundedCornerShape(14.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = BorderHairline,
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface,
                cursorColor = EmeraldBright,
              ),
            modifier = Modifier.fillMaxWidth().testTag("search_input"),
          )
        }
      }

      if (filteredMatches.isEmpty()) {
        EmptyMatchesState(
          competitionName = bundle.competition.displayName,
          isFiltered = searchQuery.isNotBlank(),
        )
      } else {
        LazyVerticalGrid(
          columns = GridCells.Fixed(columns),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier =
            Modifier
              .widthIn(max = if (isExpanded) 1100.dp else 640.dp)
              .fillMaxSize()
              .testTag("matches_list"),
        ) {
          items(filteredMatches, key = { it.matchId }) { match ->
            MatchPredictionCard(
              match = match,
              onClick = { onMatchClick(match) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LoadingState(competitionName: String) {
  Column(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    CircularProgressIndicator(
      color = EmeraldBright,
      strokeWidth = 3.dp,
      modifier = Modifier.size(40.dp),
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "Calcul Poisson · $competitionName",
      style = MaterialTheme.typography.titleMedium,
      color = TextPrimary,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Récupération des matchs et du classement en direct...",
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun MissingKeyState(onOpenSettings: () -> Unit) {
  Column(
    modifier = Modifier.widthIn(max = 520.dp).fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier
          .size(64.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(AmberContainer)
          .border(1.dp, AmberAccent.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Key,
        contentDescription = null,
        tint = AmberAccent,
        modifier = Modifier.size(30.dp),
      )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = stringResource(id = R.string.missing_key_title),
      style = MaterialTheme.typography.headlineMedium,
      color = TextPrimary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(id = R.string.missing_key_body),
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(20.dp))
    Button(
      onClick = onOpenSettings,
      shape = RoundedCornerShape(14.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = EmeraldPrimary,
          contentColor = ObsidianBg,
        ),
      modifier = Modifier.height(48.dp).testTag("open_settings_cta"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Key,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(id = R.string.open_settings),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      )
    }
  }
}

@Composable
private fun ErrorState(
  message: String,
  isAuthError: Boolean,
  onRetry: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  Column(
    modifier = Modifier.widthIn(max = 520.dp).fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier
          .size(60.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(CoralContainer)
          .border(1.dp, CoralError.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.ErrorOutline,
        contentDescription = null,
        tint = CoralError,
        modifier = Modifier.size(28.dp),
      )
    }
    Spacer(modifier = Modifier.height(14.dp))
    Text(
      text = "Impossible de charger les matchs",
      style = MaterialTheme.typography.titleLarge,
      color = TextPrimary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(18.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      if (isAuthError) {
        Button(
          onClick = onOpenSettings,
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = EmeraldPrimary,
              contentColor = ObsidianBg,
            ),
          modifier = Modifier.height(48.dp),
        ) {
          Text(stringResource(id = R.string.open_settings))
        }
      }
      Button(
        onClick = onRetry,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = CardSurface,
            contentColor = TextPrimary,
          ),
        modifier = Modifier.height(48.dp).testTag("retry_button"),
      ) {
        Text("Réessayer")
      }
    }
  }
}

@Composable
private fun EmptyMatchesState(
  competitionName: String,
  isFiltered: Boolean,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.SportsSoccer,
      contentDescription = null,
      tint = TextMuted,
      modifier = Modifier.size(44.dp),
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text =
        if (isFiltered) {
          "Aucun match ne correspond à votre recherche."
        } else {
          "Aucun match programmé pour $competitionName."
        },
      style = MaterialTheme.typography.titleMedium,
      color = TextPrimary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text =
        if (isFiltered) {
          "Essayez un autre nom d'équipe."
        } else {
          "Revenez à l'approche de la prochaine journée."
        },
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
fun LegalFooter(modifier: Modifier = Modifier) {
  Surface(
    color = SlateSurface,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      HorizontalDivider(color = BorderHairline, thickness = 1.dp)
      Text(
        text = stringResource(id = R.string.legal_disclaimer),
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted,
        textAlign = TextAlign.Center,
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("legal_footer"),
      )
    }
  }
}
