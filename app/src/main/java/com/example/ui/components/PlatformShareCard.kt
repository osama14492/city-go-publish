package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.QueueItemStatus
import com.example.model.SocialPlatform
import com.example.ui.theme.CityGoBorderTeal
import com.example.ui.theme.CityGoCardTeal
import com.example.ui.theme.CityGoCardTealAlt
import com.example.ui.theme.CityGoDeepTeal
import com.example.ui.theme.CityGoGold
import com.example.ui.theme.CityGoLagoonTeal
import com.example.ui.theme.CityGoMintMuted
import com.example.ui.theme.CityGoMintWhite
import com.example.ui.theme.CityGoSuccess
import com.example.ui.theme.CityGoTurquoise

@Composable
fun PlatformShareCard(
    platform: SocialPlatform,
    language: AppLanguage,
    isSelected: Boolean,
    isExpanded: Boolean,
    captionText: String,
    masterCaptionPreview: String,
    effectiveCharCount: Int,
    queueStatus: QueueItemStatus?,
    strings: AppStrings,
    onToggleSelect: () -> Unit,
    onToggleExpand: () -> Unit,
    onCaptionChange: (String) -> Unit,
    onCopyOnly: () -> Unit,
    onCopyAndShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (language == AppLanguage.AR) platform.labelAr else platform.labelEn
    val accent = platformAccentColor(platform)
    val showExpandedBody = isExpanded || captionText.isNotBlank()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) CityGoCardTeal else CityGoCardTeal.copy(alpha = 0.65f),
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) CityGoTurquoise.copy(alpha = 0.7f) else CityGoBorderTeal,
        ),
        modifier = modifier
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

                if (!showExpandedBody) {
                    IconButton(
                        onClick = onCopyAndShare,
                        modifier = Modifier.testTag("quick_share_${platform.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "${strings.copyAndShareButton} $label",
                            tint = CityGoGold,
                            modifier = Modifier.size(19.dp),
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

            AnimatedVisibility(visible = showExpandedBody) {
                Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                    OutlinedTextField(
                        value = captionText,
                        onValueChange = onCaptionChange,
                        placeholder = {
                            Text(
                                text = masterCaptionPreview.takeIf { it.isNotBlank() } ?: strings.editCaptionHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CityGoMintMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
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
