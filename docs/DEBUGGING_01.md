# Debugging 01 — Verified Android APK

- Branch: `feature/custom-harness-agents-toolchains`
- Commit: `0cc9f183e427e18745f7a36067c91af8b0329371`
- GitHub Actions run: https://github.com/sabbir-ahamed-sardar/Mobile-Harness/actions/runs/50763732906
- Result: **SUCCESS** (unit tests, debug APK build, artifact upload)
- Artifact: `mobile-harness-custom-debug` (ZIP containing `app-online-debug.apk`)
- APK SHA-256: `a7ad7585e466539c08d5954494b488bc8ec2f977577755cd73a8571c2b18f730`
- APK size: 66,448,175 bytes
- GitHub artifact download: open the successful run and select the artifact under **Artifacts**.

## Manual device checks
1. Install the APK on an Android phone; confirm the app opens.
2. Check existing Claude Code, DeepSeek Harness and Antigravity screens.
3. On Agent screen, locate **OpenCode CLI** and test the install button on a device with the Ubuntu runtime installed.
4. Record installation errors, permission prompts and crashes.

## Known unfinished functionality
OpenCode is **not yet selectable as a working chat agent**. Chat bridge, CLI authentication UI, model selection and integration tests are outstanding. Rust and Flutter installers are not yet exposed as verified one-click Android UI flows. A successful CI build is not a substitute for device testing.

## Next debugging round
Wire OpenCode session runtime and selector, run GitHub CI, download the next APK and compare on-device results.
