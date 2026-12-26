package com.example.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.model.AppLanguage
import com.example.model.BrandPresetConfig
import com.example.model.MediaKind
import com.example.model.SocialPlatform
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CaptionGenerator"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class CaptionGenerator {

    private val captionsSchema = Schema.obj(
        properties = mapOf(
            SocialPlatform.FACEBOOK.id to Schema.string(
                description = "Friendly conversational Facebook post with clear CTA and 4-6 hashtags",
            ),
            SocialPlatform.INSTAGRAM.id to Schema.string(
                description = "Punchy Instagram Reels/Post hook, clean line breaks, and 10-12 relevant hashtags",
            ),
            SocialPlatform.TIKTOK.id to Schema.string(
                description = "Short energetic TikTok hook with trending-style Arabic/English hashtags",
            ),
            SocialPlatform.YOUTUBE_SHORTS.id to Schema.string(
                description = "Catchy title under 70 chars on line 1, concise description on next lines, and #Shorts",
            ),
            SocialPlatform.WHATSAPP.id to Schema.string(
                description = "Crisp direct WhatsApp message with clear CTA and contact number or link slot",
            ),
            SocialPlatform.TELEGRAM.id to Schema.string(
                description = "Clean formatted Telegram channel/chat post with CTA and contact link slot",
            ),
        ),
    )

    private fun buildGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = captionsSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildGenerationConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildGenerationConfig(ThinkingLevel.MINIMAL),
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateWithGemini(
        masterCaption: String,
        preset: BrandPresetConfig,
        language: AppLanguage,
        mediaKind: MediaKind?,
        onProgressChars: (Int) -> Unit,
    ): Map<String, String> {
        val langInstruction = if (language == AppLanguage.AR) {
            "Write primarily in natural Egyptian/Modern Arabic (matching the user's input language, mixing English brand tags where natural)."
        } else {
            "Write primarily in crisp engaging English (preserving Arabic brand tags if present in the input)."
        }
        val mediaHint = when (mediaKind) {
            MediaKind.VIDEO -> "Attached media: short vertical video / Reel."
            MediaKind.IMAGE -> "Attached media: high-impact social photo / graphic."
            null -> "Attached media: text post or forthcoming media."
        }

        val prompt = """
            You are a senior social media copywriter for ${preset.labelEn} (${preset.labelAr}).
            $langInstruction
            Brand handle: ${preset.handle.ifBlank { "None" }}
            WhatsApp contact: ${preset.whatsappNumber.ifBlank { "[Add WhatsApp / Link]" }}
            Default hashtags to weave in naturally: ${preset.defaultHashtags}
            Tone guidance: ${if (language == AppLanguage.AR) preset.toneHintAr else preset.toneHintEn}
            $mediaHint

            Master post idea / caption from the user:
            \"\"\"
            $masterCaption
            \"\"\"

            Generate tailored, ready-to-paste captions for every platform following these exact platform rules:
            1. facebook: Friendly conversational post + clear call-to-action + 4 to 6 hashtags.
            2. instagram: Punchy 1-line hook + clean line breaks + CTA + 10 to 12 relevant hashtags at the bottom.
            3. tiktok: Short energetic hook (1-2 crisp lines) + trending-style Arabic/English hashtags.
            4. youtube_shorts: Line 1 MUST be a catchy title strictly under 70 characters, followed by a concise 1-2 line description and #Shorts.
            5. whatsapp: Crisp direct message with clear CTA and WhatsApp/contact slot (${preset.whatsappNumber.ifBlank { "[Contact Link]" }}).
            6. telegram: Clean structured broadcast message with CTA and handle/contact link.
        """.trimIndent()

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onProgressChars(buffer.length)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Model returned an empty response.")
        }

        val obj = JSONObject(jsonText)
        return buildMap {
            SocialPlatform.entries.forEach { platform ->
                put(platform.id, obj.optString(platform.id, "").trim())
            }
        }
    }

    fun buildSmartOfflineCaptions(
        masterCaption: String,
        preset: BrandPresetConfig,
        language: AppLanguage,
    ): Map<String, String> {
        val core = masterCaption.trim().ifBlank {
            if (language == AppLanguage.AR) {
                "عرض جديد ومميز من ${preset.labelAr} — جاهز لخدمتكم في أي وقت!"
            } else {
                "Fresh update from ${preset.labelEn} — ready to serve you fast!"
            }
        }

        val firstLine = core.lineSequence().firstOrNull { it.isNotBlank() }?.trim() ?: core
        val shortTitle = if (firstLine.length > 62) "${firstLine.take(59)}..." else firstLine
        val handlePart = preset.handle.takeIf { it.isNotBlank() }?.let { " $it" }.orEmpty()
        val waSlot = preset.whatsappNumber.takeIf { it.isNotBlank() } ?: "[Contact Link]"
        val baseTags = preset.defaultHashtags.split(Regex("\\s+")).filter { it.startsWith("#") }
        val fbTags = (baseTags.take(5).ifEmpty { listOf("#CityGo", "#Hurghada", "#الغردقة", "#خدمات") })
            .joinToString(" ")
        val igTags = (baseTags + listOf(
            "#Reels", "#Explore", "#HurghadaLife", "#RedSea",
            "#ريلز", "#اكسبلور", "#الغردقة_الآن", "#خدمات_سريعة",
        )).distinct().take(11).joinToString(" ")
        val ttTags = (baseTags.take(3) + listOf("#FYP", "#ForYou", "#تيك_توك", "#ترند", "#الغردقة"))
            .distinct().take(7).joinToString(" ")

        return if (language == AppLanguage.AR) {
            mapOf(
                SocialPlatform.FACEBOOK.id to buildString {
                    appendLine(core)
                    appendLine()
                    appendLine("للطلب والاستفسار تواصل معنا مباشرة على واتساب: $waSlot$handlePart")
                    appendLine()
                    append(fbTags)
                },
                SocialPlatform.INSTAGRAM.id to buildString {
                    appendLine("✨ $firstLine")
                    appendLine()
                    appendLine(core)
                    appendLine()
                    appendLine("📩 احفظ المنشور وشاركنا رأيك أو تواصل معنا: $waSlot")
                    appendLine(".")
                    append(igTags)
                },
                SocialPlatform.TIKTOK.id to buildString {
                    appendLine("⚡ $firstLine")
                    appendLine("تواصل سريع: $waSlot$handlePart")
                    append(ttTags)
                },
                SocialPlatform.YOUTUBE_SHORTS.id to buildString {
                    appendLine(shortTitle)
                    appendLine()
                    appendLine(core)
                    appendLine("واتساب: $waSlot$handlePart")
                    append("#Shorts #الغردقة")
                },
                SocialPlatform.WHATSAPP.id to buildString {
                    appendLine("*${preset.labelAr}* ⚡")
                    appendLine(core)
                    appendLine()
                    append("للتأكيد والطلب السريع: $waSlot")
                },
                SocialPlatform.TELEGRAM.id to buildString {
                    appendLine("🚀 ${preset.labelAr}$handlePart")
                    appendLine()
                    appendLine(core)
                    appendLine()
                    append("📲 تواصل مباشر: $waSlot")
                },
            )
        } else {
            mapOf(
                SocialPlatform.FACEBOOK.id to buildString {
                    appendLine(core)
                    appendLine()
                    appendLine("Message us anytime on WhatsApp: $waSlot$handlePart")
                    appendLine()
                    append(fbTags)
                },
                SocialPlatform.INSTAGRAM.id to buildString {
                    appendLine("✨ $firstLine")
                    appendLine()
                    appendLine(core)
                    appendLine()
                    appendLine("📩 DM us or tap WhatsApp: $waSlot")
                    appendLine(".")
                    append(igTags)
                },
                SocialPlatform.TIKTOK.id to buildString {
                    appendLine("⚡ $firstLine")
                    appendLine("WhatsApp: $waSlot$handlePart")
                    append(ttTags)
                },
                SocialPlatform.YOUTUBE_SHORTS.id to buildString {
                    appendLine(shortTitle)
                    appendLine()
                    appendLine(core)
                    appendLine("Contact: $waSlot$handlePart")
                    append("#Shorts #Hurghada")
                },
                SocialPlatform.WHATSAPP.id to buildString {
                    appendLine("*${preset.labelEn}* ⚡")
                    appendLine(core)
                    appendLine()
                    append("Quick order / info: $waSlot")
                },
                SocialPlatform.TELEGRAM.id to buildString {
                    appendLine("🚀 ${preset.labelEn}$handlePart")
                    appendLine()
                    appendLine(core)
                    appendLine()
                    append("📲 Direct contact: $waSlot")
                },
            )
        }
    }

    fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
