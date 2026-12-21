# Debugging 02 acceptance

Use a disposable ARM64 Android device or emulator. Keep an existing Debugging 01 installation intact. Compare the signing SHA-256 in the Android checks summary with Debugging 01 (`a2a6951fe8b17c4cbea1a95e989c7ebde9f76de8063f2d50576923691e7f2513`). A mismatch prevents an in-place update. Never uninstall or clear storage to work around this.

1. Install the online debug APK on the clean device. Launch Mobile Harness Custom and choose OpenCode on first setup. Also switch away and back under Agent. Check that existing Claude, DeepSeek and Antigravity panels still open.
2. In Agent → OpenCode, refresh without a key. Confirm Free, Paid and Unknown filters, expand the list and select an explicitly free OpenCode model. Reopen the app and check the selection in Chat. Offline refresh must not invent prices.
3. On a test account, enter the provider ID and API key locally. Refresh and verify the provider remains after restart. Attempt a duplicate and check the original is intact. Listed accounts indicate local credentials only. For OAuth use Ubuntu Terminal, run `/root/.local/bin/opencode auth login`, then refresh. Do not share keys or raw logs.
4. In a blank project ask the selected free model to reply with a unique phrase. Confirm streamed text, final completion and cancellation. Verify the model ID in the CLI session locally. Test an invalid synthetic model on a local fixture and verify a visible failure. Never test a paid model.
5. Enable a test skill whose SKILL.md specifies a unique reply. Pick it in Chat and verify that reply. Enable a harmless local MCP server for OpenCode and check tool discovery and a read-only call, then disable it. Repeat with a controlled remote endpoint. Confirm no session files remain and original config is unchanged.
6. Reopen the project, inspect previous messages and verify settings. Only on a matching signer, repeat over a disposable Debugging 01 installation with a seeded project to confirm data retention.

The Linux CLI fixture used OpenCode 1.19.6 with isolated HOME, a synthetic API credential, an OpenAI-compatible loopback server and a local stdio MCP server. It exercised model selection, credential forwarding, the skill path in the prompt, MCP initialization and tool discovery, and JSON text output. It does not establish Android PRoot or real account behavior.
