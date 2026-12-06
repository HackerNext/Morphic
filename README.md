# Morphic — Interactive UI/UX & Motion Architect (Android)

Native Kotlin + Jetpack Compose (Material 3) Android studio for generating live interactive mobile UI mockups, inspecting and hot-patching individual DOM elements in real time, and compiling production-ready AI engineering prompts.

## Features
- **16 UI/UX Design Presets** with live Compose Canvas mini-previews and optional secondary style blending.
- **30 Motion & Micro-Interaction Presets** across 7 functional categories with Auto-Match.
- **Live 60/120fps Hardware-Accelerated WebView Sandbox** with `INTERACT` and `INSPECT & EDIT` tap-to-patch modes, demo overlay triggers (`Dialog`, `Toast`, `Loading`, `Replay Open`), and variant history (`v1`, `v2`, `v3`).
- **Gemini REST API (`gemini-4-neon` default)** with AES-256 `EncryptedSharedPreferences` key storage + resilient **Offline Procedural Engine** fallback.
- **Master AI Prompt Compiler** with one-tap `COPY PROMPT` and `EXPORT .MD` share sheet.

## GitHub Actions APK Build
Pushing to `main` automatically triggers `.github/workflows/build-apk.yml` and publishes `Morphic-debug-apk` (`app/build/outputs/apk/debug/app-debug.apk`) under the repository **Actions** tab.
