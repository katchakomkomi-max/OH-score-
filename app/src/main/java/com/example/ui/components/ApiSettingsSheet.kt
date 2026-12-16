package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiSettingsSheet(
  currentCustomKey: String,
  hasBuildConfigKey: Boolean,
  onSaveKey: (String) -> Unit,
  onResetKey: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var keyInput by remember(currentCustomKey) { mutableStateOf(currentCustomKey) }
  var isKeyVisible by remember { mutableStateOf(false) }
  val clipboardManager = LocalClipboardManager.current

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = SlateSurface,
    contentColor = TextPrimary,
    modifier = Modifier.testTag("settings_sheet"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 8.dp)
          .padding(bottom = 20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.Key,
          contentDescription = null,
          tint = EmeraldBright,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(id = R.string.settings_title),
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
        )
      }

      Text(
        text =
          "Connectez l'application à l'API gratuite Football-Data.org v4. Votre jeton est envoyé dans l'en-tête X-Auth-Token et mémorisé localement.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )

      if (hasBuildConfigKey && currentCustomKey.isBlank()) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(EmeraldContainer)
              .border(1.dp, EmeraldPrimary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
              .padding(12.dp),
        ) {
          Text(
            text =
              "La variable système FOOTBALL_DATA_API_KEY est active. Vous pouvez coller une autre clé ci-dessous pour la remplacer.",
            style = MaterialTheme.typography.bodySmall,
            color = EmeraldBright,
          )
        }
      }

      OutlinedTextField(
        value = keyInput,
        onValueChange = { keyInput = it },
        label = { Text(stringResource(id = R.string.settings_api_key_label)) },
        placeholder = { Text(stringResource(id = R.string.settings_api_key_hint)) },
        singleLine = true,
        visualTransformation =
          if (isKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
        textStyle = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = BorderHairline,
            focusedContainerColor = CardSurface,
            unfocusedContainerColor = CardSurface,
            focusedLabelColor = EmeraldBright,
            unfocusedLabelColor = TextSecondary,
            cursorColor = EmeraldBright,
          ),
        trailingIcon = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = {
                val clip = clipboardManager.getText()?.text.orEmpty().trim()
                if (clip.isNotEmpty()) keyInput = clip
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("paste_api_key_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentPaste,
                contentDescription = "Coller la clé",
                tint = EmeraldBright,
              )
            }
            IconButton(
              onClick = { isKeyVisible = !isKeyVisible },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector =
                  if (isKeyVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = if (isKeyVisible) "Masquer la clé" else "Afficher la clé",
                tint = TextSecondary,
              )
            }
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("api_key_input"),
      )

      Text(
        text = "Obtenir une clé gratuite : https://www.football-data.org/client/register",
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (currentCustomKey.isNotBlank()) {
          OutlinedButton(
            onClick = {
              keyInput = ""
              onResetKey()
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
            modifier =
              Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("reset_api_key_button"),
          ) {
            Text(stringResource(id = R.string.settings_reset))
          }
        } else {
          TextButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text(
              text = stringResource(id = R.string.settings_close),
              color = TextSecondary,
            )
          }
        }

        Button(
          onClick = { onSaveKey(keyInput) },
          enabled = keyInput.trim().isNotEmpty(),
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = EmeraldPrimary,
              contentColor = ObsidianBg,
              disabledContainerColor = CardSurfaceElevated,
              disabledContentColor = TextMuted,
            ),
          modifier =
            Modifier
              .weight(1.4f)
              .height(48.dp)
              .testTag("save_api_key_button"),
        ) {
          Text(
            text = "Enregistrer & Charger",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          )
        }
      }
    }
  }
}
