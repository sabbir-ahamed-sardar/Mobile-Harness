# OpenCode CLI integration — implementation contract

This branch is reserved for the **OpenCode CLI executable**, not the OpenCode Go API provider.

## Required integration
- Add `AgentKind.OPENCODE_CLI` and a registered `AgentDriver`.
- Add a dedicated `OpenCodeRuntimeBridge` using the same on-device proot execution and workspace isolation as the existing agents.
- Provide installer, installation state, version/update, and actionable error output. Do not mark installed merely because an API provider exists.
- Agent UI: select OpenCode CLI, install, start, resume, login/authenticate, list/select providers and models, and run in the active project workspace.
- Preserve Claude Code, DeepSeek Harness, and Antigravity behavior; do not change the Debugging 02 release workflow.
- Test launch-command construction, missing binary, install failure, auth cancellation, model selection, and workspace path handling.
- Validate on Android arm64 device and CI before shipping an APK.

## Status
Scoping only. No implementation or device validation is claimed by this document.
