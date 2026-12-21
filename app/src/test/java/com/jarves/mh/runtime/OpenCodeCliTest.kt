package com.jarves.mh.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class OpenCodeCliTest {
    @Test fun versionAndAuthenticationCommands() {
        assertEquals(listOf("/root/.opencode/bin/opencode", "--version"), OpenCodeCli.versionCommand())
        assertEquals(listOf("/root/.opencode/bin/opencode", "auth", "login"), OpenCodeCli.loginCommand())
        assertEquals(listOf("/root/.opencode/bin/opencode", "auth", "list"), OpenCodeCli.authListCommand())
    }

    @Test fun modelsCanBeFilteredByProvider() {
        assertEquals(listOf("/root/.opencode/bin/opencode", "models"), OpenCodeCli.modelsCommand())
        assertEquals(listOf("/root/.opencode/bin/opencode", "models", "openai"), OpenCodeCli.modelsCommand(" openai "))
    }

    @Test fun runKeepsPromptAsSingleArgument() {
        assertEquals(
            listOf("/root/.opencode/bin/opencode", "run", "--model", "openai/gpt-5", "--", "hello; echo unsafe"),
            OpenCodeCli.runCommand("hello; echo unsafe", " openai/gpt-5 "),
        )
    }

    @Test fun blankPromptIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { OpenCodeCli.runCommand(" ") }
    }
}
