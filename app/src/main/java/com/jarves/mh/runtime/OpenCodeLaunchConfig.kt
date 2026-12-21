package com.jarves.mh.runtime

/**
 * OpenCode has its own CLI and authentication, so never reuse Claude-specific
 * environment variables or the Claude launch configuration.
 */
internal object OpenCodeLaunchConfig {
    fun chat(prompt: String, model: String? = null): RuntimeLaunchConfig {
        val command = OpenCodeCli.runJsonCommand(prompt, model)
        return RuntimeLaunchConfig(
            executable = command.first(),
            arguments = command.drop(1),
            environment = mapOf("DO_NOT_TRACK" to "1"),
        )
    }

    fun models(provider: String? = null): RuntimeLaunchConfig {
        val command = OpenCodeCli.modelsCommand(provider)
        return RuntimeLaunchConfig(command.first(), command.drop(1), emptyMap())
    }

    fun login(): RuntimeLaunchConfig {
        val command = OpenCodeCli.loginCommand()
        return RuntimeLaunchConfig(command.first(), command.drop(1), emptyMap())
    }
}
