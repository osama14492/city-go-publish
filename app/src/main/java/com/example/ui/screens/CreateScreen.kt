package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AiUiState
import com.example.model.SocialPlatform
import com.example.ui.components.ComposerCard
import com.example.ui.components.MediaPickerCard
import com.example.ui.components.PlatformShareCard
import com.example.ui.theme.CityGoBorderTeal
import com.example.ui.theme.CityGoDeepTeal
import com.example.ui.theme.CityGoGold
import com.example.ui.theme.CityGoLagoonTeal
import com.example.ui.theme.CityGoMintMuted
import com.example.ui.theme.CityGoMintWhite
import com.example.ui.theme.CityGoTurquoise
import com.example.viewmodel.PublishUiState

@Composable
fun CreateScreen(
    uiState: PublishUiState,
    strings: AppStrings,
    onMediaPicked: (Uri) -> Unit,
    onRemoveMedia: () -> Unit,
    onSelectPreset: (String) -> Unit,
    onMasterCaptionChange: (String) -> Unit,
    onAppendPresetFooter: () -> Unit,
    onGenerateAiCaptions: () -> Unit,
    onApplySmartTemplates: () -> Unit,
    onTogglePlatform: (SocialPlatform) -> Unit,
    onSelectAllPlatforms: () -> Unit,
    onClearAllPlatforms: () -> Unit,
    onUpdatePlatformCaption: (SocialPlatform, String) -> Unit,
    onCopyOnly: (SocialPlatform) -> Unit,
    onCopyAndShare: (SocialPlatform) -> Unit,
    onStartQueue: () -> Unit,
    onSaveDraft: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onMediaPicked(uri)
            }
        },
    )

    val expandedMap = remember {
        mutableStateMapOf<String, Boolean>().apply {
            SocialPlatform.entries.forEach { put(it.id, false) }
        }
    }

    LaunchedEffect(uiState.aiUiState) {
        if (uiState.aiUiState is AiUiState.Success) {
            uiState.selectedPlatformIds.forEach { id ->
                expandedMap[id] = true
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "media_section") {
                MediaPickerCard(
                    media = uiState.pickedMedia,
                    isProcessing = uiState.isProcessingMedia,
                    strings = strings,
                    onPickClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
                        )
                    },
                    onRemoveClick = onRemoveMedia,
                )
            }

            item(key = "composer_section") {
                ComposerCard(
                    language = uiState.language,
                    presets = uiState.presets,
                    selectedPresetId = uiState.selectedPresetId,
                    masterCaption = uiState.masterCaption,
                    aiUiState = uiState.aiUiState,
                    strings = strings,
                    onSelectPreset = onSelectPreset,
                    onMasterCaptionChange = onMasterCaptionChange,
                    onAppendPresetFooter = onAppendPresetFooter,
                    onGenerateAiCaptions = onGenerateAiCaptions,
                    onApplySmartTemplates = onApplySmartTemplates,
                )
            }

            item(key = "platforms_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.platformsSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = CityGoMintWhite,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CityGoLagoonTeal,
                        ) {
                            Text(
                                text = "${uiState.selectedPlatformIds.size}/${SocialPlatform.entries.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CityGoGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = onSelectAllPlatforms,
                            modifier = Modifier.testTag("select_all_platforms_button"),
                        ) {
                            Text(strings.selectAll, color = CityGoTurquoise)
                        }
                        TextButton(
                            onClick = onClearAllPlatforms,
                            modifier = Modifier.testTag("clear_all_platforms_button"),
                        ) {
                            Text(strings.clearAll, color = CityGoMintMuted)
                        }
                    }
                }
            }

            items(
                items = SocialPlatform.entries,
                key = { it.id },
            ) { platform ->
                val isSelected = platform.id in uiState.selectedPlatformIds
                val tailored = uiState.tailoredCaptions[platform.id].orEmpty()
                val effectiveText = tailored.ifBlank { uiState.masterCaption }
                val expanded = expandedMap[platform.id] ?: false
                val queueStatus = uiState.queueStatuses[platform.id]

                PlatformShareCard(
                    platform = platform,
                    language = uiState.language,
                    isSelected = isSelected,
                    isExpanded = expanded,
                    captionText = tailored,
                    masterCaptionPreview = uiState.masterCaption,
                    effectiveCharCount = effectiveText.length,
                    queueStatus = queueStatus,
                    strings = strings,
                    onToggleSelect = { onTogglePlatform(platform) },
                    onToggleExpand = { expandedMap[platform.id] = !expanded },
                    onCaptionChange = { onUpdatePlatformCaption(platform, it) },
                    onCopyOnly = { onCopyOnly(platform) },
                    onCopyAndShare = { onCopyAndShare(platform) },
                )
            }

            item(key = "publish_actions") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onStartQueue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("publish_queue_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CityGoGold,
                            contentColor = CityGoDeepTeal,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${strings.publishQueueButton} (${uiState.selectedPlatformIds.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    OutlinedButton(
                        onClick = onSaveDraft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_draft_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CityGoBorderTeal),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = CityGoMintWhite,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            tint = CityGoTurquoise,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.saveDraftButton,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
