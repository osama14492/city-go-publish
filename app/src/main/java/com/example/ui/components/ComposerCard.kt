package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AiUiState
import com.example.model.AppLanguage
import com.example.model.BrandPresetConfig
import com.example.ui.theme.CityGoBorderTeal
import com.example.ui.theme.CityGoCardTeal
import com.example.ui.theme.CityGoCardTealAlt
import com.example.ui.theme.CityGoDeepTeal
import com.example.ui.theme.CityGoError
import com.example.ui.theme.CityGoErrorContainer
import com.example.ui.theme.CityGoGold
import com.example.ui.theme.CityGoLagoonTeal
import com.example.ui.theme.CityGoMintMuted
import com.example.ui.theme.CityGoMintWhite
import com.example.ui.theme.CityGoTurquoise

@Composable
fun ComposerCard(
    language: AppLanguage,
    presets: List<BrandPresetConfig>,
    selectedPresetId: String,
    masterCaption: String,
    aiUiState: AiUiState,
    strings: AppStrings,
    onSelectPreset: (String) -> Unit,
    onMasterCaptionChange: (String) -> Unit,
    onAppendPresetFooter: () -> Unit,
    onGenerateAiCaptions: () -> Unit,
    onApplySmartTemplates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CityGoCardTeal),
        border = BorderStroke(1.dp, CityGoBorderTeal),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = strings.composerSectionTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = CityGoMintWhite,
                )
                Text(
                    text = "${masterCaption.length} ${strings.charsLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CityGoMintMuted,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                presets.forEach { preset ->
                    val selected = preset.id == selectedPresetId
                    val label = if (language == AppLanguage.AR) preset.labelAr else preset.labelEn
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) CityGoLagoonTeal else CityGoCardTealAlt,
                        border = BorderStroke(
                            1.dp,
                            if (selected) CityGoGold else CityGoBorderTeal,
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("preset_chip_${preset.id}")
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectPreset(preset.id) },
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) CityGoGold else CityGoMintWhite,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = masterCaption,
                onValueChange = onMasterCaptionChange,
                placeholder = {
                    Text(
                        text = strings.masterCaptionPlaceholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CityGoMintMuted,
                    )
                },
                textStyle = TextStyle(
                    fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                    color = CityGoMintWhite,
                    textDirection = TextDirection.ContentOrRtl,
                ),
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CityGoCardTealAlt,
                    unfocusedContainerColor = CityGoCardTealAlt,
                    focusedBorderColor = CityGoTurquoise,
                    unfocusedBorderColor = CityGoBorderTeal,
                    cursorColor = CityGoGold,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("master_caption_input"),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onAppendPresetFooter,
                    modifier = Modifier.testTag("insert_contact_button"),
                ) {
                    Text(
                        text = "+ ${strings.insertContactChip}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CityGoGold,
                    )
                }

                TextButton(
                    onClick = onApplySmartTemplates,
                    modifier = Modifier.testTag("quick_templates_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FlashOn,
                        contentDescription = null,
                        tint = CityGoTurquoise,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.useSmartTemplatesButton,
                        style = MaterialTheme.typography.labelMedium,
                        color = CityGoTurquoise,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val isBusy = aiUiState is AiUiState.Loading || aiUiState is AiUiState.Streaming
            Button(
                onClick = onGenerateAiCaptions,
                enabled = !isBusy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CityGoTurquoise,
                    contentColor = CityGoDeepTeal,
                    disabledContainerColor = CityGoLagoonTeal,
                    disabledContentColor = CityGoMintMuted,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("generate_ai_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = CityGoMintWhite,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.generatingAiButton,
                        style = MaterialTheme.typography.labelLarge,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.generateAiButton,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            AnimatedVisibility(visible = aiUiState is AiUiState.Success) {
                val isTemplate = (aiUiState as? AiUiState.Success)?.usedSmartTemplates == true
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CityGoLagoonTeal.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = CityGoTurquoise,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isTemplate) strings.smartTemplatesBadge else strings.aiReadyBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = CityGoMintWhite,
                        )
                    }
                }
            }

            AnimatedVisibility(visible = aiUiState is AiUiState.Error) {
                val errMsg = (aiUiState as? AiUiState.Error)?.message.orEmpty()
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CityGoErrorContainer,
                    border = BorderStroke(1.dp, CityGoError.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = errMsg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CityGoMintWhite,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onGenerateAiCaptions,
                                border = BorderStroke(1.dp, CityGoError),
                                modifier = Modifier.testTag("retry_ai_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = CityGoMintWhite,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.retryButton, color = CityGoMintWhite)
                            }
                            Button(
                                onClick = onApplySmartTemplates,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CityGoGold,
                                    contentColor = CityGoDeepTeal,
                                ),
                                modifier = Modifier.testTag("smart_templates_fallback_button"),
                            ) {
                                Text(
                                    text = strings.useSmartTemplatesButton,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
