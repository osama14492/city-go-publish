package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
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
import com.example.ui.theme.CityGoSuccess
import com.example.ui.theme.CityGoTurquoise

@Composable
fun SettingsScreen(
    language: AppLanguage,
    presets: List<BrandPresetConfig>,
    userDisplayName: String?,
    userEmail: String?,
    isCloudSynced: Boolean,
    cloudSyncError: String?,
    strings: AppStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSavePresets: (List<BrandPresetConfig>) -> Unit,
    onResetPresets: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val editablePresets = remember { mutableStateListOf<BrandPresetConfig>() }
    LaunchedEffect(presets) {
        editablePresets.clear()
        editablePresets.addAll(presets)
    }

    val isAr = language == AppLanguage.AR

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "settings_title") {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CityGoMintWhite,
                )
            }

            // Account & Cloud Sync Card
            item(key = "account_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CityGoCardTeal),
                    border = BorderStroke(1.dp, CityGoBorderTeal),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    tint = CityGoTurquoise,
                                    modifier = Modifier.size(34.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = userDisplayName?.takeIf { it.isNotBlank() }
                                            ?: if (isAr) "حساب Google المتصل" else "Google Account",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CityGoMintWhite,
                                    )
                                    if (!userEmail.isNullOrBlank()) {
                                        Text(
                                            text = userEmail,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CityGoMintMuted,
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isCloudSynced) {
                                    CityGoSuccess.copy(alpha = 0.16f)
                                } else {
                                    CityGoCardTealAlt
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudDone,
                                        contentDescription = null,
                                        tint = if (isCloudSynced) CityGoSuccess else CityGoGold,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isAr) "سحابة Firebase" else "Cloud Sync",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCloudSynced) CityGoSuccess else CityGoGold,
                                    )
                                }
                            }
                        }

                        if (!cloudSyncError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CityGoErrorContainer,
                                border = BorderStroke(1.dp, CityGoError.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = cloudSyncError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CityGoMintWhite,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CityGoError.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sign_out_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = CityGoError,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAr) "تسجيل الخروج" else "Sign Out",
                                style = MaterialTheme.typography.labelLarge,
                                color = CityGoError,
                            )
                        }
                    }
                }
            }

            // Language Card
            item(key = "language_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CityGoCardTeal),
                    border = BorderStroke(1.dp, CityGoBorderTeal),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = CityGoTurquoise,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.languageSettingTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = CityGoMintWhite,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.languageSettingSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CityGoMintMuted,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LanguageOptionPill(
                                label = "العربية (RTL)",
                                selected = language == AppLanguage.AR,
                                onClick = { onSelectLanguage(AppLanguage.AR) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lang_ar_button"),
                            )
                            LanguageOptionPill(
                                label = "English (LTR)",
                                selected = language == AppLanguage.EN,
                                onClick = { onSelectLanguage(AppLanguage.EN) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lang_en_button"),
                            )
                        }
                    }
                }
            }

            // Brand Presets Header
            item(key = "presets_header") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = CityGoGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.presetsSettingTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = CityGoMintWhite,
                    )
                }
            }

            items(
                items = editablePresets.indices.toList(),
                key = { idx -> editablePresets[idx].id },
            ) { idx ->
                val item = editablePresets[idx]
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CityGoCardTeal),
                    border = BorderStroke(1.dp, CityGoBorderTeal),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (isAr) item.labelAr else item.labelEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = CityGoGold,
                        )
                        OutlinedTextField(
                            value = item.handle,
                            onValueChange = { newVal ->
                                editablePresets[idx] = item.copy(handle = newVal)
                            },
                            label = { Text(strings.handleLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = settingsTextFieldColors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = item.whatsappNumber,
                            onValueChange = { newVal ->
                                editablePresets[idx] = item.copy(whatsappNumber = newVal)
                            },
                            label = { Text(strings.whatsappLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = settingsTextFieldColors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = item.defaultHashtags,
                            onValueChange = { newVal ->
                                editablePresets[idx] = item.copy(defaultHashtags = newVal)
                            },
                            label = { Text(strings.hashtagsLabel) },
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            colors = settingsTextFieldColors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            item(key = "save_presets_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { onSavePresets(editablePresets.toList()) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CityGoTurquoise,
                            contentColor = CityGoDeepTeal,
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("save_presets_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.savePresetsButton, style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onResetPresets,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CityGoBorderTeal),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reset_presets_button"),
                    ) {
                        Text(
                            text = strings.resetPresetsButton,
                            style = MaterialTheme.typography.labelMedium,
                            color = CityGoMintMuted,
                        )
                    }
                }
            }

            // Android Permissions & Sharing Guide
            item(key = "android_guide") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CityGoCardTeal),
                    border = BorderStroke(1.dp, CityGoBorderTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = CityGoTurquoise,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.guideSectionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = CityGoMintWhite,
                            )
                        }

                        GuideItem(
                            icon = Icons.Rounded.PermMedia,
                            title = strings.guideZeroPermissionTitle,
                            body = strings.guideZeroPermissionBody,
                        )
                        GuideItem(
                            icon = Icons.Rounded.ContentCopy,
                            title = strings.guideClipboardFirstTitle,
                            body = strings.guideClipboardFirstBody,
                        )
                        GuideItem(
                            icon = Icons.Rounded.CheckCircle,
                            title = strings.guideQueueTitle,
                            body = strings.guideQueueBody,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CityGoLagoonTeal else CityGoCardTealAlt,
        border = BorderStroke(1.dp, if (selected) CityGoGold else CityGoBorderTeal),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) CityGoGold else CityGoMintWhite,
            )
        }
    }
}

@Composable
private fun GuideItem(
    icon: ImageVector,
    title: String,
    body: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CityGoGold,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = CityGoMintWhite,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = CityGoMintMuted,
            )
        }
    }
}

@Composable
private fun settingsTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = CityGoCardTealAlt,
    unfocusedContainerColor = CityGoCardTealAlt,
    focusedBorderColor = CityGoTurquoise,
    unfocusedBorderColor = CityGoBorderTeal,
    focusedLabelColor = CityGoTurquoise,
    unfocusedLabelColor = CityGoMintMuted,
    focusedTextColor = CityGoMintWhite,
    unfocusedTextColor = CityGoMintWhite,
    cursorColor = CityGoGold,
)
