package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.ui.theme.CityGoBorderTeal
import com.example.ui.theme.CityGoCardTeal
import com.example.ui.theme.CityGoDeepTeal
import com.example.ui.theme.CityGoGold
import com.example.ui.theme.CityGoLagoonTeal
import com.example.ui.theme.CityGoMintMuted
import com.example.ui.theme.CityGoMintWhite
import com.example.ui.theme.CityGoTurquoise
import com.example.ui.theme.JakartaFontFamily

@Composable
fun CityGoHeader(
    tagline: String,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CityGoDeepTeal,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CityGoLagoonTeal.copy(alpha = 0.32f), CityGoDeepTeal),
                    ),
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(CityGoLagoonTeal, CityGoCardTeal),
                                ),
                            )
                            .border(1.dp, CityGoGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RocketLaunch,
                            contentDescription = "CITY GO PUBLISH",
                            tint = CityGoTurquoise,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Stacked CITY GO / PUBLISH wordmark in crisp white, turquoise (#14B8A6), and gold (#E5B84B)
                    Column {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "CITY",
                                    fontFamily = JakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    letterSpacing = 1.2.sp,
                                    color = CityGoMintWhite,
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "GO",
                                    fontFamily = JakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    letterSpacing = 1.2.sp,
                                    color = CityGoTurquoise,
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "PUBLISH",
                                fontFamily = JakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 3.2.sp,
                                color = CityGoGold,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(CityGoTurquoise),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tagline,
                                style = MaterialTheme.typography.labelMedium,
                                color = CityGoMintMuted,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = CityGoCardTeal,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CityGoBorderTeal),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("header_language_toggle")
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleLanguage),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (language == AppLanguage.AR) "AR" else "EN",
                            fontFamily = JakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = CityGoGold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                CityGoTurquoise.copy(alpha = 0.55f),
                                CityGoGold.copy(alpha = 0.40f),
                                CityGoBorderTeal.copy(alpha = 0.25f),
                            ),
                        ),
                    ),
            )
        }
    }
}
