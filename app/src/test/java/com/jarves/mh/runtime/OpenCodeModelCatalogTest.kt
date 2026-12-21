package com.jarves.mh.runtime

import org.junit.Assert.assertEquals
import org.junit.Test

class OpenCodeModelCatalogTest {
    @Test
    fun ignoresBannersAndDeduplicatesModelIds() {
        assertEquals(
            listOf("anthropic/claude-sonnet-4", "openai/gpt-5.2"),
            OpenCodeModelCatalog.parse(
                listOf(
                    "Loading models...",
                    " openai/gpt-5.2 ",
                    "anthropic/claude-sonnet-4",
                    "openai/gpt-5.2",
                    "",
                    "No models",
                ),
            ),
        )
    }

    @Test
    fun rejectsUnqualifiedAndUnsafeNames() {
        assertEquals(
            emptyList<String>(),
            OpenCodeModelCatalog.parse(listOf("gpt-5", "../model", "a/b c", "--help")),
        )
    }
}
