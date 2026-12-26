package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishQueueSheet(
    language: AppLanguage,
    queueOrder: List<SocialPlatform>,
    queueIndex: Int,
    queueStatuses: Map<String, QueueItemStatus>,
    effectiveCaptionProvider: (SocialPlatform) -> String,
    strings: AppStrings,
    onCopyAndOpenShare: () -> Unit,
    onMarkDoneAndNext: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentPlatform = queueOrder.getOrNull(queueIndex) ?: return
    val currentCaption = effectiveCaptionProvider(currentPlatform)
    val isLast = queueIndex >= queueOrder.lastIndex

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CityGoCardTeal,
        contentColor = CityGoMintWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = strings.queueSheetTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = CityGoMintWhite,
                    )
                    Text(
                        text = strings.queueStepOf(queueIndex + 1, queueOrder.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CityGoGold,
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("queue_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = CityGoMintMuted,
                    )
                }
            }

            // Status Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                queueOrder.forEach { platform ->
                    val status = queueStatuses[platform.id] ?: QueueItemStatus.PENDING
                    val label = if (language == AppLanguage.AR) platform.labelAr else platform.labelEn
                    val (bgColor, borderColor, statusTag) = when (status) {
                        QueueItemStatus.DONE -> Triple(
                            CityGoSuccess.copy(alpha = 0.16f),
                            CityGoSuccess,
                            strings.statusDone,
                        )
                        QueueItemStatus.READY -> Triple(
                            CityGoLagoonTeal,
                            CityGoGold,
                            strings.statusReady,
                        )
                        QueueItemStatus.PENDING -> Triple(
                            CityGoCardTealAlt,
                            CityGoBorderTeal,
                            strings.statusPending,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = BorderStroke(1.dp, borderColor),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PlatformVectorIcon(
                                platform = platform,
                                size = 16.dp,
                                tint = platformAccentColor(platform),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$label • $statusTag",
                                style = MaterialTheme.typography.labelMedium,
                                color = CityGoMintWhite,
                            )
                        }
                    }
                }
            }

            // Active Platform Preview Card
            val currentName = if (language == AppLanguage.AR) {
                currentPlatform.labelAr
            } else {
                currentPlatform.labelEn
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CityGoCardTealAlt,
                border = BorderStroke(1.dp, CityGoTurquoise.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlatformVectorIcon(
                            platform = currentPlatform,
                            size = 20.dp,
                            tint = platformAccentColor(currentPlatform),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentName,
                            style = MaterialTheme.typography.titleMedium,
                            color = CityGoTurquoise,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            text = currentCaption.ifBlank { "—" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = CityGoMintWhite,
                        )
                    }
                }
            }

            Button(
                onClick = onCopyAndOpenShare,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CityGoTurquoise,
                    contentColor = CityGoDeepTeal,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("queue_copy_share_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.queueCopyAndOpenShare,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            OutlinedButton(
                onClick = onMarkDoneAndNext,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CityGoGold),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CityGoGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("queue_mark_done_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLast) strings.queueFinish else strings.queueMarkDoneNext,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
