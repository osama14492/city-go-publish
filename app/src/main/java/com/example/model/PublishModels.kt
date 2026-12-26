package com.example.model

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}

enum class BrandPreset(val id: String) {
    CITY_GO_HURGHADA("city_go_hurghada"),
    FRESHLY("freshly"),
    PERSONAL("personal");

    companion object {
        fun fromId(id: String?): BrandPreset =
            entries.firstOrNull { it.id == id } ?: CITY_GO_HURGHADA
    }
}

data class BrandPresetConfig(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val handle: String,
    val whatsappNumber: String,
    val defaultHashtags: String,
    val toneHintAr: String,
    val toneHintEn: String,
)

object DefaultBrandPresets {
    fun defaults(): List<BrandPresetConfig> = listOf(
        BrandPresetConfig(
            id = BrandPreset.CITY_GO_HURGHADA.id,
            labelAr = "CITY GO الغردقة",
            labelEn = "CITY GO Hurghada",
            handle = "@CityGoHurghada",
            whatsappNumber = "01507979090",
            defaultHashtags = "#CityGo #CityGoHurghada #الغردقة #Hurghada #توصيل_سريع #مشاوير_الغردقة",
            toneHintAr = "أسلوب احترافي ودود وسريع يبرز خدمة سيتي جو في الغردقة مع رقم واتساب 01507979090",
            toneHintEn = "Friendly, energetic local Hurghada tone highlighting fast CITY GO service and WhatsApp 01507979090",
        ),
        BrandPresetConfig(
            id = BrandPreset.FRESHLY.id,
            labelAr = "FRESHLY",
            labelEn = "FRESHLY",
            handle = "@FreshlyHurghada",
            whatsappNumber = "01507979090",
            defaultHashtags = "#Freshly #FreshFood #الغردقة #فريشلي #أكل_طازج #HurghadaEats",
            toneHintAr = "أسلوب حيوي ومشجع يركز على الجودة والطعم الطازج والطلب السريع",
            toneHintEn = "Crisp, vibrant, appetizing tone focused on freshness, quality, and instant ordering",
        ),
        BrandPresetConfig(
            id = BrandPreset.PERSONAL.id,
            labelAr = "شخصي / عام",
            labelEn = "Personal / General",
            handle = "",
            whatsappNumber = "",
            defaultHashtags = "#محتوى #فيديو #ريلز #Reels #Shorts",
            toneHintAr = "أسلوب طبيعي مباشر ومناسب للمحتوى الشخصي والعام",
            toneHintEn = "Clean, authentic, versatile tone for personal or general creator posts",
        ),
    )
}

enum class SocialPlatform(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val packageNames: List<String>,
) {
    FACEBOOK(
        id = "facebook",
        labelEn = "Facebook",
        labelAr = "فيسبوك",
        packageNames = listOf("com.facebook.katana", "com.facebook.lite"),
    ),
    INSTAGRAM(
        id = "instagram",
        labelEn = "Instagram",
        labelAr = "إنستجرام",
        packageNames = listOf("com.instagram.android"),
    ),
    TIKTOK(
        id = "tiktok",
        labelEn = "TikTok",
        labelAr = "تيك توك",
        packageNames = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"),
    ),
    YOUTUBE_SHORTS(
        id = "youtube_shorts",
        labelEn = "YouTube Shorts",
        labelAr = "يوتيوب شورتس",
        packageNames = listOf("com.google.android.youtube"),
    ),
    WHATSAPP(
        id = "whatsapp",
        labelEn = "WhatsApp",
        labelAr = "واتساب",
        packageNames = listOf("com.whatsapp", "com.whatsapp.w4b"),
    ),
    TELEGRAM(
        id = "telegram",
        labelEn = "Telegram",
        labelAr = "تيليجرام",
        packageNames = listOf("org.telegram.messenger", "org.telegram.plus"),
    );

    companion object {
        fun fromId(id: String): SocialPlatform? = entries.firstOrNull { it.id == id }
    }
}

enum class QueueItemStatus {
    PENDING,
    READY,
    DONE,
}

enum class MediaKind {
    IMAGE,
    VIDEO,
}

data class PickedMedia(
    val cachedFilePath: String,
    val fileName: String,
    val mimeType: String,
    val kind: MediaKind,
    val sizeBytes: Long,
    val durationMs: Long?,
)

data class DraftEntry(
    val id: String,
    val timestampMs: Long,
    val presetId: String,
    val masterCaption: String,
    val selectedPlatformIds: Set<String>,
    val tailoredCaptions: Map<String, String>,
    val donePlatformIds: Set<String>,
    val mediaFileName: String?,
    val mediaKind: MediaKind?,
    val mediaSizeBytes: Long?,
    val mediaDurationMs: Long?,
    val cachedMediaPath: String?,
    val mediaMimeType: String?,
    val isPublishedLog: Boolean,
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val charsReceived: Int) : AiUiState
    data class Success(val usedSmartTemplates: Boolean = false) : AiUiState
    data class Error(val message: String) : AiUiState
}
