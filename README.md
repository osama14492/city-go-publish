# CITY GO PUBLISH

Lightweight, Android-first bilingual (Arabic RTL default / English LTR) social publishing companion built in Kotlin + Jetpack Compose with CITY GO's official dark teal & gold palette (`#071A1F`, `#0B4F51`, `#14B8A6`, `#E5B84B`, `#F2FAF9`).

## Core Features
- **Zero-Permission Media Picker & Preview**: Picks video or photo via Android `PickVisualMedia`, caches a shareable `FileProvider` copy, extracts video duration & frame thumbnail, and lets you change or remove media quickly.
- **Master Post Composer & Brand Presets**: Includes `CITY GO الغردقة` (`@CityGoHurghada`, WhatsApp `01507979090`), `FRESHLY`, and `Personal / General` presets with auto-RTL/LTR direction.
- **AI Caption Tailoring + Smart Templates**: Uses Gemini via Firebase AI Logic (`gemini-4-hydrogen` with automatic `gemini-3.5-flash-lite` failover) to tailor captions for Facebook, Instagram, TikTok, YouTube Shorts, WhatsApp, and Telegram, plus instant offline Smart Templates.
- **Clipboard-First Native Android Share & Guided Queue**: Always copies the platform's tailored caption to `ClipboardManager` first (`"تم نسخ الوصف — اختر التطبيق الآن"`) before opening the Android Share Sheet with the attached media, and provides a step-by-step sequential publish queue (`Pending` / `Ready` / `Done ✓`).
- **Local Drafts, History & Settings**: Persists drafts, published logs, brand presets, and AR/EN language preferences locally via Jetpack DataStore.

## Build Android APK
```bash
./gradlew assembleDebug
```
The installable debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

### GitHub Actions
If `app/google-services.json` is not committed to your GitHub repository (AI Studio's GitHub sync may omit it), add a repository secret named `GOOGLE_SERVICES_JSON` (containing the JSON from `app/google-services.json`) under **Settings → Secrets and variables → Actions**. Then push to `main` (or trigger **Build Android APK** manually from the **Actions** tab) and download `city-go-publish-apk` from the workflow **Artifacts**.

