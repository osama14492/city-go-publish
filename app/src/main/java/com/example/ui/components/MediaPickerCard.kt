package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.AppStrings
import com.example.media.MediaHelper
import com.example.model.MediaKind
import com.example.model.PickedMedia
import com.example.ui.theme.CityGoBorderTeal
import com.example.ui.theme.CityGoCardTeal
import com.example.ui.theme.CityGoCardTealAlt
import com.example.ui.theme.CityGoDeepTeal
import com.example.ui.theme.CityGoError
import com.example.ui.theme.CityGoGold
import com.example.ui.theme.CityGoLagoonTeal
import com.example.ui.theme.CityGoMintMuted
import com.example.ui.theme.CityGoMintWhite
import com.example.ui.theme.CityGoTurquoise
import java.io.File

@Composable
fun MediaPickerCard(
    media: PickedMedia?,
    isProcessing: Boolean,
    strings: AppStrings,
    onPickClick: () -> Unit,
    onRemoveClick: () -> Unit,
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
