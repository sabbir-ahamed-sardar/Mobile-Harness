# Mobile Harness Custom — implementation checkpoints

## Confirmed repository structure
- Android application: `app/build.gradle.kts`; existing namespace `com.jarves.mh`.
- OAuth controller: `app/src/main/java/com/jarves/mh/runtime/AntigravityAuthController.kt`.
- Agent registry: `app/src/main/java/com/jarves/mh/runtime/AgentDriver.kt`.
- Runtime installers: `app/src/main/java/com/jarves/mh/runtime/RuntimeInstaller.kt`.
- Agent UI: `app/src/main/java/com/jarves/mh/ui/AgentScreen.kt`.

## Completed
- Distinct `applicationId = "com.sabbir.mobileharness"` for side-by-side installation.
- App launcher label `Mobile Harness Custom`.
- Preserve Kotlin namespace and source packages so existing code continues to resolve.

## Work remaining (not yet implemented or verified)
1. Antigravity: reproduce login failure, inspect PTY output, Google OAuth URL extraction, code submission, credential detection and UI state; add regression tests; never log tokens.
2. OpenCode: extend AgentKind, registry, runtime bridge, CLI installation and version detection, account/provider/model selection, chat streaming, and UI; avoid changing existing agents' behavior.
3. Rust: one-tap installer, cargo/rustc/rustfmt/clippy/rust-analyzer, Android target and NDK integration; verify ARM64 binaries under PRoot.
4. Flutter: one-tap Dart/Flutter SDK installation, JDK/Gradle/Android SDK compatibility checks, APK/AAB workflow; offer GitHub Actions build fallback if local ARM64 tools are incompatible.
5. Verify all existing providers and tools; run unit tests and Android build, install alongside original, validate login and device builds.

## Safety and compatibility
- Do not commit secrets or OAuth tokens.
- Preserve upstream MIT license notices.
- FileProvider already uses `${applicationId}.files` in AndroidManifest.
- Check any hardcoded package identifiers, callbacks, and update manifest before release.
- No promise of working APK or successful Google OAuth until device-level verification.
