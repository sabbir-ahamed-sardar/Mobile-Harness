package com.jarves.mh.runtime

import org.junit.Assert.assertEquals
import org.junit.Test

class OpenCodeAuthOutputTest {
    @Test
    fun removesAnsiColorAndBlankLines() {
        val result = OpenCodeAuthOutput.clean(
            listOf("\u001B[32mOpenAI\u001B[0m", "   ", "  Anthropic  ")
        )
        assertEquals(listOf("OpenAI", "Anthropic"), result)
    }

    @Test
    fun keepsPlainProviderNames() {
        assertEquals(listOf("OpenCode Zen"), OpenCodeAuthOutput.clean(listOf("OpenCode Zen")))
    }
}
