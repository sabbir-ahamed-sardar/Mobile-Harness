package com.jarves.mh.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class OpenCodeLaunchConfigTest {
    @Test fun chatUsesOpenCodeJsonCliNotClaude() {
        val config = OpenCodeLaunchConfig.chat("Hello", "openai/gpt-4.1")
        assertEquals("/root/.local/bin/opencode", config.executable)
        assertEquals(listOf("run", "--format", "json", "--model", "openai/gpt-4.1", "Hello"), config.arguments)
        assertFalse(config.environment.containsKey("ANTHROPIC_API_KEY"))
    }

    @Test fun loginAndModelsHaveSeparateCommands() {
        assertEquals(listOf("auth", "login"), OpenCodeLaunchConfig.login().arguments)
        assertEquals(listOf("models", "openai"), OpenCodeLaunchConfig.models("openai").arguments)
    }
}
