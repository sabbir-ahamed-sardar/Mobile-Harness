package com.jarves.mh.runtime

import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Process-level adapter for OpenCode JSON chat. The caller supplies a guest
 * process launcher (PRoot) rather than executing guest paths on Android.
 * Session/UI wiring is deliberately separate.
 */
internal class OpenCodeChatSession(
    private val launch: suspend (RuntimeLaunchConfig, File, suspend (String) -> Unit) -> Int,
) {
    suspend fun run(
        workspace: File,
        prompt: String,
        model: String? = null,
        onText: suspend (String) -> Unit,
    ) {
        require(workspace.isDirectory) { "Workspace directory is missing" }
        val config = OpenCodeLaunchConfig.chat(prompt, model)
        val exitCode = launch(config, workspace) { line ->
            OpenCodeEventParser.textFromLine(line)?.let { onText(it) }
        }
        check(exitCode == 0) { "OpenCode exited with code $exitCode" }
    }
}
