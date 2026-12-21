package com.jarves.mh.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenCodeModelSelectionTest {
    @Test fun savedSelectionWins() {
        assertEquals("openrouter/free:free",
            OpenCodeModelSelection.resolve(" openrouter/free:free ", "openai/fallback"))
    }

    @Test fun invalidSavedSelectionFallsBackSafely() {
        assertEquals("openai/fallback",
            OpenCodeModelSelection.resolve("--bad model", "openai/fallback"))
    }

    @Test fun invalidFallbackIsNeverPassedToCli() {
        assertNull(OpenCodeModelSelection.resolve(null, "../invalid"))
        assertNull(OpenCodeModelSelection.resolve("", "not-qualified"))
    }
}
