package com.jarves.mh.runtime

import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import java.io.ByteArrayOutputStream

// NativeSpawnProcess redirects stdout/stderr to a growing file. EOF is temporary
// until the guest exits. Decode only whole lines, including split UTF-8 sequences.
internal suspend fun followOpenCodeOutput(
    file: File, alive: () -> Boolean, onLine: suspend (String) -> Unit,
) {
    val bytes = ByteArray(16384)
    val line = ByteArrayOutputStream()
    while (!file.exists()) {
        if (!alive() && !file.exists()) error("Missing OpenCode output")
        delay(50)
    }
    file.inputStream().use { input ->
        while (true) {
            currentCoroutineContext().ensureActive()
            val running = alive()
            val count = input.read(bytes)
            if (count < 0) {
                if (!running) break
                delay(50)
                continue
            }
            for (index in 0 until count) {
                if (bytes[index] == 10.toByte()) {
                    onLine(line.toString("UTF-8").trimEnd('\r'))
                    line.reset()
                } else {
                    check(line.size() < 8 * 1024 * 1024) { "OpenCode event too large" }
                    line.write(bytes[index].toInt())
                }
            }
        }
        if (line.size() > 0) onLine(line.toString("UTF-8"))
    }
}

/**
 * Launches OpenCode inside the installed Ubuntu guest using the same PRoot
 * process infrastructure as existing agents. Never executes guest binaries
 * directly in Android's host namespace.
 */
internal class OpenCodeProotLauncher(private val installer: RuntimeInstaller, private val binds: List<Pair<File, String>> = emptyList()) {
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
            extraBinds = binds,
        )
        val output = (process as NativeSpawnProcess).outputFile
        try {
            process.outputStream.close()
            followOpenCodeOutput(output, { process.isAlive }, onLine)
            process.waitFor()
        } finally {
            if (process.isAlive) {
                process.destroyForcibly()
                process.waitFor()
            }
            output.delete()
        }
    }

    fun session(): OpenCodeChatSession =
        OpenCodeChatSession { config, workspace, onLine -> run(config, workspace, onLine) }
}
