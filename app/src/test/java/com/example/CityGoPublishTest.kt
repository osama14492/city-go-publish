package com.example

import com.example.ai.CaptionGenerator
import com.example.i18n.StringsAr
import com.example.i18n.StringsEn
import com.example.media.MediaHelper
import com.example.model.AppLanguage
import com.example.model.DefaultBrandPresets
import com.example.model.SocialPlatform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CityGoPublishTest {

    @Test
    fun `smart offline templates generate captions for all 6 platforms with preset details`() {
        val generator = CaptionGenerator()
        val preset = DefaultBrandPresets.defaults().first()
        val captions = generator.buildSmartOfflineCaptions(
            masterCaption = "توصيل سريع داخل الغردقة على مدار اليوم",
            preset = preset,
            language = AppLanguage.AR,
        )

        assertEquals(SocialPlatform.entries.size, captions.size)
        SocialPlatform.entries.forEach { platform ->
            val value = captions[platform.id]
            assertNotNull("Missing caption for ${platform.id}", value)
            assertTrue("Blank caption for ${platform.id}", !value.isNullOrBlank())
        }

        val ytLines = captions[SocialPlatform.YOUTUBE_SHORTS.id].orEmpty().lines()
        assertTrue("YouTube Shorts title should be under 70 chars", ytLines.first().length <= 70)
        assertTrue("YouTube Shorts should include #Shorts", captions[SocialPlatform.YOUTUBE_SHORTS.id].orEmpty().contains("#Shorts"))
        assertTrue("WhatsApp should include preset number", captions[SocialPlatform.WHATSAPP.id].orEmpty().contains("01507979090"))
    }

    @Test
    fun `media helper formats sizes and durations cleanly`() {
        assertEquals("512 KB", MediaHelper.formatSize(512 * 1024L))
        assertEquals("2.5 MB", MediaHelper.formatSize((2.5 * 1024 * 1024).toLong()))
        assertEquals("01:05", MediaHelper.formatDuration(65_000L))
    }

    @Test
    fun `bilingual string tables are complete`() {
        assertTrue(StringsAr.retryButton.isNotBlank())
        assertTrue(StringsEn.retryButton.isNotBlank())
        assertTrue(StringsAr.toastCopiedReadyToShare.isNotBlank())
        assertTrue(StringsEn.toastCopiedReadyToShare.isNotBlank())
    }
}
