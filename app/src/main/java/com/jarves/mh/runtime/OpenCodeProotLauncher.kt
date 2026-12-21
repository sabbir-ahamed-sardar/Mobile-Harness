package com.jarves.mh.runtime

import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.Job

/**
 * Launches OpenCode inside the installed Ubuntu guest using the same PRoot
 * process infrastructure as existing agents. Never executes guest binaries
 * directly in Android's host namespace.
 */
internal class OpenCodeProotLauncher(private val installer: RuntimeInstaller) {
    suspend fun run(
        config: RuntimeLaunchConfig,
        workspace: File,
        onLine: suspend (String) -> Unit,
    ): Int = withContext(Dispatchers.IO) {
        val installed = installer.installedRuntime()
        val process = installer.process(
            proot = installed.proot,
            rootfs = installed.rootfs,
            workspace = workspace,
            environment = config.environment,
            guestCommand = listOf(config.executable) + config.arguments,
            guestWorkspacePath = "/workspace",
        )
        // readLine() blocks in native I/O; cancellation must terminate the guest
        // process to unblock the reader rather than waiting for another line.
        val cancellationHandle = currentCoroutineContext()[Job]?.invokeOnCompletion(
            onCancelling = true,
            invokeImmediately = true,
        ) {
            if (process.isAlive) process.destroyForcibly()
        }
        try {
            process.inputStream.bufferedReader().use { reader ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val line = reader.readLine() ?: break
                    onLine(line)
                }
            }
            process.waitFor()
        } finally {
            cancellationHandle?.dispose()
            if (process.isAlive) process.destroyForcibly()
        }
    }

    fun session(): OpenCodeChatSession =
        OpenCodeChatSession { config, workspace, onLine -> run(config, workspace, onLine) }
}
