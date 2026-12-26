package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.BrandPresetConfig
import com.example.model.DefaultBrandPresets
import com.example.model.DraftEntry
import com.example.model.MediaKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.publishDataStore by preferencesDataStore(name = "citygo_publish_prefs")

data class StoredAppData(
    val language: AppLanguage,
    val presets: List<BrandPresetConfig>,
    val activeDraft: DraftEntry?,
    val history: List<DraftEntry>,
)

class PublishStorage(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val PRESETS_JSON = stringPreferencesKey("brand_presets_json")
        val ACTIVE_DRAFT_JSON = stringPreferencesKey("active_draft_json")
        val HISTORY_JSON = stringPreferencesKey("history_list_json")
    }

    val appDataFlow: Flow<StoredAppData> = context.publishDataStore.data.map { prefs ->
        val language = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
        val presets = parsePresets(prefs[Keys.PRESETS_JSON])
        val activeDraft = prefs[Keys.ACTIVE_DRAFT_JSON]?.let(::parseDraft)
        val history = parseHistory(prefs[Keys.HISTORY_JSON])
        StoredAppData(
            language = language,
            presets = presets,
            activeDraft = activeDraft,
            history = history,
        )
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.publishDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun savePresets(presets: List<BrandPresetConfig>) {
        val arr = JSONArray()
        presets.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("labelAr", p.labelAr)
                    put("labelEn", p.labelEn)
                    put("handle", p.handle)
                    put("whatsappNumber", p.whatsappNumber)
                    put("defaultHashtags", p.defaultHashtags)
                    put("toneHintAr", p.toneHintAr)
                    put("toneHintEn", p.toneHintEn)
                },
            )
        }
        context.publishDataStore.edit { prefs ->
            prefs[Keys.PRESETS_JSON] = arr.toString()
        }
    }

    suspend fun saveActiveDraft(draft: DraftEntry) {
        context.publishDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_DRAFT_JSON] = draftToJson(draft).toString()
        }
    }

    suspend fun saveHistory(history: List<DraftEntry>) {
        val arr = JSONArray()
        history.take(50).forEach { entry ->
            arr.put(draftToJson(entry))
        }
        context.publishDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = arr.toString()
        }
    }

    private fun parsePresets(raw: String?): List<BrandPresetConfig> {
        if (raw.isNullOrBlank()) return DefaultBrandPresets.defaults()
        return try {
            val arr = JSONArray(raw)
            val parsed = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        BrandPresetConfig(
                            id = obj.getString("id"),
                            labelAr = obj.getString("labelAr"),
                            labelEn = obj.getString("labelEn"),
                            handle = obj.optString("handle", ""),
                            whatsappNumber = obj.optString("whatsappNumber", ""),
                            defaultHashtags = obj.optString("defaultHashtags", ""),
                            toneHintAr = obj.optString("toneHintAr", ""),
                            toneHintEn = obj.optString("toneHintEn", ""),
                        ),
                    )
                }
            }
            parsed.ifEmpty { DefaultBrandPresets.defaults() }
        } catch (_: Exception) {
            DefaultBrandPresets.defaults()
        }
    }

    private fun parseHistory(raw: String?): List<DraftEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    parseDraft(arr.getJSONObject(i).toString())?.let(::add)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun draftToJson(draft: DraftEntry): JSONObject = JSONObject().apply {
        put("id", draft.id)
        put("timestampMs", draft.timestampMs)
        put("presetId", draft.presetId)
        put("masterCaption", draft.masterCaption)
        put("selectedPlatformIds", JSONArray(draft.selectedPlatformIds.toList()))
        put("donePlatformIds", JSONArray(draft.donePlatformIds.toList()))
        put(
            "tailoredCaptions",
            JSONObject().apply {
                draft.tailoredCaptions.forEach { (k, v) -> put(k, v) }
            },
        )
        put("mediaFileName", draft.mediaFileName ?: JSONObject.NULL)
        put("mediaKind", draft.mediaKind?.name ?: JSONObject.NULL)
        put("mediaSizeBytes", draft.mediaSizeBytes ?: JSONObject.NULL)
        put("mediaDurationMs", draft.mediaDurationMs ?: JSONObject.NULL)
        put("cachedMediaPath", draft.cachedMediaPath ?: JSONObject.NULL)
        put("mediaMimeType", draft.mediaMimeType ?: JSONObject.NULL)
        put("isPublishedLog", draft.isPublishedLog)
    }

    private fun parseDraft(raw: String): DraftEntry? {
        return try {
            val obj = JSONObject(raw)
            val selectedArr = obj.optJSONArray("selectedPlatformIds") ?: JSONArray()
            val selectedIds = buildSet {
                for (i in 0 until selectedArr.length()) {
                    add(selectedArr.getString(i))
                }
            }
            val doneArr = obj.optJSONArray("donePlatformIds") ?: JSONArray()
            val doneIds = buildSet {
                for (i in 0 until doneArr.length()) {
                    add(doneArr.getString(i))
                }
            }
            val tailoredObj = obj.optJSONObject("tailoredCaptions") ?: JSONObject()
            val tailored = buildMap {
                val keys = tailoredObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, tailoredObj.optString(key, ""))
                }
            }
            val kindStr = obj.optString("mediaKind", "").takeIf { it.isNotBlank() && it != "null" }
            val mediaKind = kindStr?.let { runCatching { MediaKind.valueOf(it) }.getOrNull() }

            DraftEntry(
                id = obj.getString("id"),
                timestampMs = obj.optLong("timestampMs", System.currentTimeMillis()),
                presetId = obj.optString("presetId", DefaultBrandPresets.defaults().first().id),
                masterCaption = obj.optString("masterCaption", ""),
                selectedPlatformIds = selectedIds,
                tailoredCaptions = tailored,
                donePlatformIds = doneIds,
                mediaFileName = obj.optString("mediaFileName", "").takeIf { it.isNotBlank() && it != "null" },
                mediaKind = mediaKind,
                mediaSizeBytes = if (obj.isNull("mediaSizeBytes")) null else obj.optLong("mediaSizeBytes"),
                mediaDurationMs = if (obj.isNull("mediaDurationMs")) null else obj.optLong("mediaDurationMs"),
                cachedMediaPath = obj.optString("cachedMediaPath", "").takeIf { it.isNotBlank() && it != "null" },
                mediaMimeType = obj.optString("mediaMimeType", "").takeIf { it.isNotBlank() && it != "null" },
                isPublishedLog = obj.optBoolean("isPublishedLog", false),
            )
        } catch (_: Exception) {
            null
        }
    }
}
