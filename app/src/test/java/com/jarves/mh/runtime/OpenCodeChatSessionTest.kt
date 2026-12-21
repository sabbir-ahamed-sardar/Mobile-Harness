package com.jarves.mh.runtime

import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class OpenCodeChatSessionTest {
    @Test fun forwardsTextEventsFromLauncher() = runBlocking {
        val workspace = Files.createTempDirectory("opencode-test").toFile()
        try {
            val received = mutableListOf<String>()
            val session = OpenCodeChatSession { config, dir, onLine ->
                assertEquals(workspace, dir)
                assertEquals("/root/.local/bin/opencode", config.executable)
                onLine("""{"type":"text","part":{"type":"text","text":"Hello"}}""")
                onLine("""{"type":"step_finish","part":{"type":"step-finish"}}""")
                0
            }
            session.run(workspace, "Say hello", onText = { received.add(it) })
            assertEquals(listOf("Hello"), received)
        } finally {
            workspace.deleteRecursively()
        }
    }

    @Test fun nonzeroExitFailsSession() = runBlocking {
        val workspace = Files.createTempDirectory("opencode-test").toFile()
        try {
            val session = OpenCodeChatSession { _, _, _ -> 2 }
            try {
                session.run(workspace, "Hello", onText = {})
                throw AssertionError("Expected nonzero exit to fail")
            } catch (expected: IllegalStateException) {
                assertEquals("OpenCode exited with code 2", expected.message)
            }
        } finally {
            workspace.deleteRecursively()
        }
    }
}
