package com.jarves.mh.runtime

import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class OpenCodeIntegrationTest {
    @Test fun keepsAccountsAndRejectsReplacement() {
        val root = Files.createTempDirectory("guest").toFile()
        try {
            OpenCodeCredentials.add(root, "sample", "synthetic")
            OpenCodeCredentials.add(root, "second", "fixture")
            assertThrows(IllegalArgumentException::class.java) {
                OpenCodeCredentials.add(root, "sample", "replacement")
            }
            assertEquals(listOf("sample", "second"), OpenCodeCredentials.providers(root))
            assertEquals("synthetic", JSONObject(root.resolve("root/.local/share/opencode/auth.json")
                .readText()).getJSONObject("sample").getString("key"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test fun matchesNestedModelsByExactProvider() {
        val data = JSONObject("""{"p":{"models":{"a/b":{"cost":{"input":0,"output":0}},"x":{"cost":{"input":1,"output":2}}}}}""")
        val ids = listOf("p/a/b", "p/x", "other/x")
        assertEquals(listOf(OpenCodeModelCost.FREE, OpenCodeModelCost.PAID, OpenCodeModelCost.UNKNOWN),
            OpenCodePrices.parse(data, ids).values.toList())
    }

    @Test fun combinesRemoteAndLocalWithoutOverwriting() {
        val servers = mapOf("local" to JSONObject("""{"command":"node","args":["server.js"]}"""),
            "remote" to JSONObject("""{"serverUrl":"https://example.invalid","headers":{"X-Test":"fixture"}}"""))
        val merged = mergeOpenCodeMcpConfigs("""{"theme":"dark"}""", servers)
        val config = JSONObject(merged)
        assertEquals("dark", config.getString("theme"))
        val mcp = config.getJSONObject("mcp")
        assertEquals("server.js", mcp.getJSONObject("local").getJSONArray("command").getString(1))
        assertEquals("fixture", mcp.getJSONObject("remote").getJSONObject("headers").getString("X-Test"))
        assertThrows(IllegalArgumentException::class.java) { mergeOpenCodeMcpConfigs(merged, servers) }
    }

    @Test fun routesSelectionAndFailsOnCliErrorEvenWithZeroExit() = runBlocking {
        val workspace = Files.createTempDirectory("chat").toFile()
        try {
            val model = OpenCodeModelSelection.resolve("p/a/b", "other/default")
            val session = OpenCodeChatSession { config, _, emit ->
                assertEquals(listOf("run", "--format", "json", "--model", "p/a/b", "test"), config.arguments)
                emit("""{"type":"error"}""")
                0
            }
            try {
                session.run(workspace, "test", model) {}
                fail("Expected error")
            } catch (error: IllegalStateException) {
                assertTrue(error.message.orEmpty().contains("OpenCode reported"))
            }
        } finally {
            workspace.deleteRecursively()
        }
    }

    @Test fun readsLateOutputAndSplitUnicodeThroughChat() = runBlocking {
        val dir = Files.createTempDirectory("guest-output").toFile()
        val output = dir.resolve("stdout").apply { createNewFile() }
        try {
            val message = """{"type":"text","part":{"type":"text","text":"বাংলা"}}""".toByteArray()
            val split = message.indexOfFirst { it < 0 } + 1
            var poll = 0
            val session = OpenCodeChatSession { _, _, emit ->
                followOpenCodeOutput(output, {
                    when (++poll) {
                        2 -> output.appendBytes(message.copyOfRange(0, split))
                        4 -> output.appendBytes(message.copyOfRange(split, message.size))
                    }
                    poll < 4
                }, emit)
                0
            }
            val chunks = mutableListOf<String>()
            session.run(dir, "test", "fixture/selected") { chunks.add(it) }
            assertEquals(listOf("বাংলা"), chunks)
        } finally {
            dir.deleteRecursively()
        }
    }
}
