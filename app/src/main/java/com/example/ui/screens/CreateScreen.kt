package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.AppStrings
import com.example.media.MediaHelper
import com.example.model.AiUiState
import com.example.model.AppLanguage
import com.example.model.BrandPresetConfig
import com.example.model.MediaKind
import com.example.model.PickedMedia
import com.example.model.QueueItemStatus
import com.example.model.SocialPlatform
import com.example.ui.components.PlatformVectorIcon
import com.example.ui.components.platformAccentColor
import com.example.ui.theme.CityGoBorderTeal
import com.example.ui.theme.CityGoCardTeal
import com.example.ui.theme.CityGoCardTealAlt
import com.example.ui.theme.CityGoDeepTeal
import com.example.ui.theme.CityGoError
import com.example.ui.theme.CityGoErrorContainer
import com.example.ui.theme.CityGoGold
import com.example.ui.theme.CityGoGoldDeep
import com.example.ui.theme.CityGoLagoonTeal
import com.example.ui.theme.CityGoMintMuted
import com.example.ui.theme.CityGoMintWhite
import com.example.ui.theme.CityGoSuccess
import com.example.ui.theme.CityGoTurquoise
import com.example.viewmodel.PublishUiState
import java.io.File

@Composable
fun CreateScreen(
    uiState: PublishUiState,
    strings: AppStrings,
    onMediaPicked: (android.net.Uri) -> Unit,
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
            // 1. Media Picker & Compact Preview
            item(key = "media_section") {
                MediaPickerSection(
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

            // 2. Master Post Composer + Brand Presets + AI Trigger
            item(key = "composer_section") {
                ComposerSection(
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

            // 3. Platform Selector Header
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

            // 4. Platform Cards
            items(
                items = SocialPlatform.entries,
                key = { it.id },
            ) { platform ->
                val isSelected = platform.id in uiState.selectedPlatformIds
                val tailored = uiState.tailoredCaptions[platform.id].orEmpty()
                val effectiveText = tailored.ifBlank { uiState.masterCaption }
                val expanded = expandedMap[platform.id] ?: false
                val queueStatus = uiState.queueStatuses[platform.id]

                PlatformCard(
                    platform = platform,
                    language = uiState.language,
                    isSelected = isSelected,
                    isExpanded = expanded,
                    captionText = tailored,
                    hasMasterFallback = tailored.isBlank() && uiState.masterCaption.isNotBlank(),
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

            // 5. Primary Guided Queue CTA + Save Draft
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

@Composable
private fun MediaPickerSection(
    media: PickedMedia?,
    isProcessing: Boolean,
    strings: AppStrings,
    onPickClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CityGoCardTeal),
        border = BorderStroke(1.dp, CityGoBorderTeal),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.PermMedia,
                        contentDescription = null,
                        tint = CityGoTurquoise,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.mediaSectionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = CityGoMintWhite,
                    )
                }

                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = CityGoTurquoise,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (media == null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CityGoCardTealAlt,
                    border = BorderStroke(1.dp, CityGoLagoonTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pick_media_button")
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onPickClick),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.pickMediaButton,
                                style = MaterialTheme.typography.titleSmall,
                                color = CityGoTurquoise,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.mediaEmptyHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CityGoMintMuted,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CityGoTurquoise.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideoLibrary,
                                contentDescription = strings.pickMediaButton,
                                tint = CityGoTurquoise,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            } else {
                var videoFrame by remember(media.cachedFilePath) { mutableStateOf<Bitmap?>(null) }
                LaunchedEffect(media.cachedFilePath, media.kind) {
                    videoFrame = if (media.kind == MediaKind.VIDEO) {
                        MediaHelper.extractVideoThumbnail(media.cachedFilePath)
                    } else {
                        null
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CityGoCardTealAlt)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CityGoDeepTeal)
                            .border(1.dp, CityGoBorderTeal, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (media.kind == MediaKind.IMAGE) {
                            AsyncImage(
                                model = File(media.cachedFilePath),
                                contentDescription = media.fileName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else if (videoFrame != null) {
                            Image(
                                bitmap = videoFrame!!.asImageBitmap(),
                                contentDescription = media.fileName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(CityGoDeepTeal.copy(alpha = 0.8f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = CityGoGold,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (media.kind == MediaKind.VIDEO) {
                                    Icons.Rounded.VideoLibrary
                                } else {
                                    Icons.Rounded.Image
                                },
                                contentDescription = media.fileName,
                                tint = CityGoTurquoise,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media.fileName,
                            style = MaterialTheme.typography.titleSmall,
                            color = CityGoMintWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val typeLabel = if (media.kind == MediaKind.VIDEO) {
                            strings.videoLabel
                        } else {
                            strings.imageLabel
                        }
                        val sizeText = MediaHelper.formatSize(media.sizeBytes)
                        val durationText = MediaHelper.formatDuration(media.durationMs)
                        val metaLine = listOfNotNull(typeLabel, sizeText, durationText)
                            .joinToString(" • ")

                        Text(
                            text = metaLine,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CityGoTurquoise,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = onPickClick,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                border = BorderStroke(1.dp, CityGoBorderTeal),
                                modifier = Modifier.testTag("change_media_button"),
                            ) {
                                Text(
                                    text = strings.changeMediaButton,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CityGoMintWhite,
                                )
                            }
                            IconButton(
                                onClick = onRemoveClick,
                                modifier = Modifier.testTag("remove_media_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.removeMediaButton,
                                    tint = CityGoError,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposerSection(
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
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CityGoCardTeal),
        border = BorderStroke(1.dp, CityGoBorderTeal),
        modifier = Modifier.fillMaxWidth(),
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

            // Quick Preset Chips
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
                                Text("Retry", color = CityGoMintWhite)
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

@Composable
private fun PlatformCard(
    platform: SocialPlatform,
    language: AppLanguage,
    isSelected: Boolean,
    isExpanded: Boolean,
    captionText: String,
    hasMasterFallback: Boolean,
    effectiveCharCount: Int,
    queueStatus: QueueItemStatus?,
    strings: AppStrings,
    onToggleSelect: () -> Unit,
    onToggleExpand: () -> Unit,
    onCaptionChange: (String) -> Unit,
    onCopyOnly: () -> Unit,
    onCopyAndShare: () -> Unit,
) {
    val label = if (language == AppLanguage.AR) platform.labelAr else platform.labelEn
    val accent = platformAccentColor(platform)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) CityGoCardTeal else CityGoCardTeal.copy(alpha = 0.65f),
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) CityGoTurquoise.copy(alpha = 0.7f) else CityGoBorderTeal,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("platform_card_${platform.id}"),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelect() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = CityGoTurquoise,
                        uncheckedColor = CityGoMintMuted,
                        checkmarkColor = CityGoDeepTeal,
                    ),
                    modifier = Modifier.testTag("platform_checkbox_${platform.id}"),
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.14f),
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PlatformVectorIcon(
                            platform = platform,
                            size = 18.dp,
                            tint = accent,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onToggleExpand),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        color = CityGoMintWhite,
                    )
                    Text(
                        text = if (effectiveCharCount > 0) {
                            "$effectiveCharCount ${strings.charsLabel}"
                        } else {
                            strings.editCaptionHint
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = CityGoMintMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (queueStatus != null) {
                    val (statusText, statusColor) = when (queueStatus) {
                        QueueItemStatus.DONE -> strings.statusDone to CityGoSuccess
                        QueueItemStatus.READY -> strings.statusReady to CityGoGold
                        QueueItemStatus.PENDING -> strings.statusPending to CityGoMintMuted
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusColor.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.testTag("platform_expand_${platform.id}"),
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = label,
                        tint = CityGoMintMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded || captionText.isNotBlank()) {
                Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                    OutlinedTextField(
                        value = captionText,
                        onValueChange = onCaptionChange,
                        placeholder = {
                            Text(
                                text = if (hasMasterFallback) {
                                    strings.editCaptionHint
                                } else {
                                    strings.editCaptionHint
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = CityGoMintMuted,
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                            fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                            color = CityGoMintWhite,
                            textDirection = TextDirection.ContentOrRtl,
                        ),
                        minLines = 2,
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CityGoCardTealAlt,
                            unfocusedContainerColor = CityGoCardTealAlt,
                            focusedBorderColor = CityGoTurquoise,
                            unfocusedBorderColor = CityGoBorderTeal,
                            cursorColor = CityGoGold,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("platform_caption_input_${platform.id}"),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onCopyOnly,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CityGoBorderTeal),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_only_${platform.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = CityGoMintWhite,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.copyOnlyButton,
                                style = MaterialTheme.typography.labelMedium,
                                color = CityGoMintWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Button(
                            onClick = onCopyAndShare,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CityGoLagoonTeal,
                                contentColor = CityGoMintWhite,
                            ),
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("copy_and_share_${platform.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = CityGoGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.copyAndShareButton,
                                style = MaterialTheme.typography.labelMedium,
                                color = CityGoGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
