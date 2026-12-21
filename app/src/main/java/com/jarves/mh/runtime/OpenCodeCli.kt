package com.jarves.mh.runtime

/**
 * OpenCode CLI launch configuration. This deliberately does not modify the existing
 * Claude, DeepSeek or Antigravity drivers until the installer and session bridge are wired.
 *
 * OpenCode is a separate CLI: OpenCode Zen/Go API gateway profiles are not equivalent
 * to installing the OpenCode agent.
 */
internal object OpenCodeCli {
    const val executable = "/root/.local/bin/opencode"

    /** Argument arrays avoid shell interpolation of user-controlled workspace/model text. */
    fun versionCommand(): List<String> = listOf(executable, "--version")

    fun modelsCommand(provider: String? = null): List<String> =
        listOf(executable, "models") + listOfNotNull(provider?.trim()?.takeIf { it.isNotEmpty() })

    fun loginCommand(): List<String> = listOf(executable, "auth", "login")

    fun authListCommand(): List<String> = listOf(executable, "auth", "list")

    /** Structured event output for the future OpenCode session bridge. */
    fun runJsonCommand(prompt: String, model: String? = null): List<String> {
        val command = runCommand(prompt, model)
        return command.take(2) + listOf("--format", "json") + command.drop(2)
    }

    fun runCommand(prompt: String, model: String? = null): List<String> {
        require(prompt.isNotBlank()) { "Prompt cannot be blank" }
        val selectedModel = model?.trim()?.takeIf(String::isNotEmpty)
        return listOf(executable, "run") +
            (selectedModel?.let { listOf("--model", it) } ?: emptyList()) +
            listOf(if (prompt.startsWith("-")) " $prompt" else prompt)
    }
}
