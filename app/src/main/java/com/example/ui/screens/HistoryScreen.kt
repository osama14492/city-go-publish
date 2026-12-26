package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.BrandPresetConfig
import com.example.model.DraftEntry
import com.example.model.SocialPlatform
import com.example.ui.components.PlatformVectorIcon
import com.example.ui.components.platformAccentColor
import com.example.ui.theme.CityGoBorderTeal
import com.example.ui.theme.CityGoCardTeal
import com.example.ui.theme.CityGoCardTealAlt
import com.example.ui.theme.CityGoDeepTeal
import com.example.ui.theme.CityGoError
import com.example.ui.theme.CityGoGold
import com.example.ui.theme.CityGoGoldDeep
import com.example.ui.theme.CityGoLagoonTeal
import com.example.ui.theme.CityGoMintMuted
import com.example.ui.theme.CityGoMintWhite
import com.example.ui.theme.CityGoSuccess
import com.example.ui.theme.CityGoTurquoise
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    history: List<DraftEntry>,
    presets: List<BrandPresetConfig>,
    language: AppLanguage,
    strings: AppStrings,
    onReuseDraft: (DraftEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFormatter = remember(language) {
        SimpleDateFormat(
            "dd MMM yyyy • HH:mm",
            if (language == AppLanguage.AR) Locale("ar") else Locale.ENGLISH,
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (history.isEmpty()) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CityGoCardTeal,
                    border = BorderStroke(1.dp, CityGoBorderTeal),
                    modifier = Modifier.size(68.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = CityGoTurquoise,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.historyEmptyTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CityGoMintWhite,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.historyEmptySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CityGoMintMuted,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "history_header") {
                    Text(
                        text = strings.historyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = CityGoMintWhite,
                    )
                }

                items(items = history, key = { it.id }) { entry ->
                    val preset = presets.firstOrNull { it.id == entry.presetId }
                    val presetName = if (language == AppLanguage.AR) {
                        preset?.labelAr ?: entry.presetId
                    } else {
                        preset?.labelEn ?: entry.presetId
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (entry.isPublishedLog) {
                                            CityGoSuccess.copy(alpha = 0.16f)
                                        } else {
                                            CityGoGoldDeep
                                        },
                                    ) {
                                        Text(
                                            text = if (entry.isPublishedLog) {
                                                strings.publishedBadge
                                            } else {
                                                strings.draftBadge
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (entry.isPublishedLog) CityGoSuccess else CityGoGold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = CityGoLagoonTeal,
                                    ) {
                                        Text(
                                            text = presetName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CityGoMintWhite,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onDeleteEntry(entry.id) },
                                    modifier = Modifier.testTag("delete_draft_${entry.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.deleteLabel,
                                        tint = CityGoError,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            Text(
                                text = dateFormatter.format(Date(entry.timestampMs)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CityGoMintMuted,
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (entry.masterCaption.isNotBlank()) {
                                Text(
                                    text = entry.masterCaption,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = CityGoMintWhite,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            if (!entry.mediaFileName.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CityGoCardTealAlt,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PermMedia,
                                            contentDescription = null,
                                            tint = CityGoTurquoise,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = entry.mediaFileName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CityGoMintMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                entry.selectedPlatformIds.mapNotNull(SocialPlatform::fromId).forEach { p ->
                                    val done = p.id in entry.donePlatformIds
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (done) {
                                            CityGoSuccess.copy(alpha = 0.14f)
                                        } else {
                                            CityGoCardTealAlt
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (done) CityGoSuccess.copy(alpha = 0.6f) else CityGoBorderTeal,
                                        ),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            PlatformVectorIcon(
                                                platform = p,
                                                size = 15.dp,
                                                tint = platformAccentColor(p),
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = if (language == AppLanguage.AR) p.labelAr else p.labelEn,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = CityGoMintWhite,
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { onReuseDraft(entry) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CityGoTurquoise,
                                    contentColor = CityGoDeepTeal,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("reuse_draft_${entry.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.reuseDraftButton,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
