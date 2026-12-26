package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.SocialPlatform
import com.example.ui.theme.CityGoGold
import com.example.ui.theme.CityGoMintWhite
import com.example.ui.theme.CityGoTurquoise

@Composable
fun PlatformVectorIcon(
    platform: SocialPlatform,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = platformAccentColor(platform),
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (platform) {
            SocialPlatform.FACEBOOK -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.84f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.22f, h * 0.22f),
                    style = stroke,
                )
                val fPath = Path().apply {
                    moveTo(w * 0.56f, h * 0.88f)
                    lineTo(w * 0.56f, h * 0.44f)
                    quadraticTo(w * 0.56f, h * 0.30f, w * 0.70f, h * 0.30f)
                    moveTo(w * 0.42f, h * 0.54f)
                    lineTo(w * 0.68f, h * 0.54f)
                }
                drawPath(fPath, color = tint, style = stroke)
            }

            SocialPlatform.INSTAGRAM -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.10f, h * 0.10f),
                    size = Size(w * 0.80f, h * 0.80f),
                    cornerRadius = CornerRadius(w * 0.24f, h * 0.24f),
                    style = stroke,
                )
                drawCircle(
                    color = tint,
                    radius = w * 0.19f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = stroke,
                )
                drawCircle(
                    color = tint,
                    radius = w * 0.055f,
                    center = Offset(w * 0.72f, h * 0.28f),
                )
            }

            SocialPlatform.TIKTOK -> {
                val notePath = Path().apply {
                    moveTo(w * 0.56f, h * 0.14f)
                    lineTo(w * 0.56f, h * 0.67f)
                    cubicTo(w * 0.56f, h * 0.80f, w * 0.42f, h * 0.88f, w * 0.30f, h * 0.82f)
                    cubicTo(w * 0.20f, h * 0.76f, w * 0.22f, h * 0.60f, w * 0.34f, h * 0.57f)
                    cubicTo(w * 0.41f, h * 0.55f, w * 0.48f, h * 0.57f, w * 0.56f, h * 0.62f)
                    moveTo(w * 0.56f, h * 0.16f)
                    cubicTo(w * 0.62f, h * 0.29f, w * 0.71f, h * 0.34f, w * 0.82f, h * 0.35f)
                }
                drawPath(notePath, color = tint, style = stroke)
            }

            SocialPlatform.YOUTUBE_SHORTS -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.10f, h * 0.18f),
                    size = Size(w * 0.80f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.20f, h * 0.20f),
                    style = stroke,
                )
                val play = Path().apply {
                    moveTo(w * 0.42f, h * 0.36f)
                    lineTo(w * 0.66f, h * 0.50f)
                    lineTo(w * 0.42f, h * 0.64f)
                    close()
                }
                drawPath(play, color = tint)
            }

            SocialPlatform.WHATSAPP -> {
                val bubble = Path().apply {
                    moveTo(w * 0.20f, h * 0.74f)
                    lineTo(w * 0.13f, h * 0.88f)
                    lineTo(w * 0.30f, h * 0.82f)
                    cubicTo(w * 0.54f, h * 0.92f, w * 0.86f, h * 0.78f, w * 0.86f, h * 0.49f)
                    cubicTo(w * 0.86f, h * 0.27f, w * 0.69f, h * 0.12f, w * 0.49f, h * 0.12f)
                    cubicTo(w * 0.26f, h * 0.12f, w * 0.12f, h * 0.32f, w * 0.14f, h * 0.53f)
                    cubicTo(w * 0.14f, h * 0.61f, w * 0.17f, h * 0.68f, w * 0.20f, h * 0.74f)
                }
                drawPath(bubble, color = tint, style = stroke)
                val phone = Path().apply {
                    moveTo(w * 0.37f, h * 0.37f)
                    quadraticTo(w * 0.42f, h * 0.56f, w * 0.62f, h * 0.61f)
                }
                drawPath(phone, color = tint, style = stroke)
            }

            SocialPlatform.TELEGRAM -> {
                val plane = Path().apply {
                    moveTo(w * 0.88f, h * 0.16f)
                    lineTo(w * 0.12f, h * 0.47f)
                    lineTo(w * 0.44f, h * 0.58f)
                    lineTo(w * 0.74f, h * 0.86f)
                    close()
                    moveTo(w * 0.88f, h * 0.16f)
                    lineTo(w * 0.44f, h * 0.58f)
                }
                drawPath(plane, color = tint, style = stroke)
            }
        }
    }
}

fun platformAccentColor(platform: SocialPlatform): Color = when (platform) {
    SocialPlatform.FACEBOOK -> Color(0xFF60A5FA)
    SocialPlatform.INSTAGRAM -> Color(0xFFF472B6)
    SocialPlatform.TIKTOK -> CityGoMintWhite
    SocialPlatform.YOUTUBE_SHORTS -> Color(0xFFF87171)
    SocialPlatform.WHATSAPP -> CityGoTurquoise
    SocialPlatform.TELEGRAM -> CityGoGold
}
