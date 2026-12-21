package com.jarves.mh.runtime

import java.io.File

/** Runs read-only OpenCode account and model discovery in the installed guest. */
internal class OpenCodeAccountService(
    private val launcher: OpenCodeProotLauncher,
) {
    suspend fun authenticatedProviders(workspace: File): List<String> =
        capture(workspace, OpenCodeCli.authListCommand())

    suspend fun availableModels(workspace: File, provider: String? = null): List<String> =
        OpenCodeModelCatalog.parse(capture(workspace, OpenCodeCli.modelsCommand(provider)))

    private suspend fun capture(workspace: File, command: List<String>): List<String> {
        require(workspace.isDirectory) { "Workspace directory is missing" }
        val lines = mutableListOf<String>()
        val exitCode = launcher.run(
            RuntimeLaunchConfig(command.first(), command.drop(1), emptyMap()),
            workspace,
        ) { line -> if (line.isNotBlank()) lines += line.trim() }
        check(exitCode == 0) { "OpenCode command exited with code $exitCode" }
        return lines
    }
}
