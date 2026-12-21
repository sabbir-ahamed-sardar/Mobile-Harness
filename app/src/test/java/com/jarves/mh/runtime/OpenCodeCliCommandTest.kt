package com.jarves.mh.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class OpenCodeCliCommandTest {
    @Test fun runUsesSeparateArgumentsForPromptAndModel() {
        val prompt = "Explain this file; echo 'not a shell command'"
        assertEquals(
            listOf("/root/.local/bin/opencode", "run", "--model", "openai/gpt-4.1", prompt),
            OpenCodeCli.runCommand(prompt, " openai/gpt-4.1 "),
        )
    }

    @Test fun runWithoutModelOmitsModelFlag() {
        assertEquals(
            listOf("/root/.local/bin/opencode", "run", "Hello"),
            OpenCodeCli.runCommand("Hello", "  "),
        )
    }

    @Test fun jsonRunPreservesPromptAndModelArguments() {
        assertEquals(
            listOf("/root/.local/bin/opencode", "run", "--format", "json", "--model", "openai/gpt-4.1", "Hello"),
            OpenCodeCli.runJsonCommand("Hello", "openai/gpt-4.1"),
        )
    }

    @Test fun blankPromptIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            OpenCodeCli.runCommand("  ")
        }
    }

    @Test fun authAndModelCommandsAreExplicit() {
        assertEquals(listOf("/root/.local/bin/opencode", "auth", "login"), OpenCodeCli.loginCommand())
        assertEquals(listOf("/root/.local/bin/opencode", "auth", "list"), OpenCodeCli.authListCommand())
        assertEquals(listOf("/root/.local/bin/opencode", "models", "anthropic"), OpenCodeCli.modelsCommand(" anthropic "))
    }
}
