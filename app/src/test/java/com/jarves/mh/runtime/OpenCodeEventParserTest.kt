package com.jarves.mh.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenCodeEventParserTest {
    @Test fun extractsTextPartsFromNdjson() {
        val output = """
            {"type":"step_start","part":{"type":"step-start"}}
            {"type":"text","part":{"type":"text","text":"Hello "}}
            {"type":"text","part":{"type":"text","text":"world"}}
            {"type":"step_finish","part":{"type":"step-finish"}}
        """.trimIndent()
        assertEquals("Hello world", OpenCodeEventParser.textFromOutput(output))
    }

    @Test fun ignoresMalformedAndNonTextEvents() {
        assertNull(OpenCodeEventParser.textFromLine("not json"))
        assertNull(OpenCodeEventParser.textFromLine("""{"type":"tool_use","part":{"type":"text","text":"hidden"}}"""))
        assertNull(OpenCodeEventParser.textFromLine("""{"type":"text","part":{"type":"tool","text":"hidden"}}"""))
    }

    @Test fun ignoresEmptyText() {
        assertNull(OpenCodeEventParser.textFromLine("""{"type":"text","part":{"type":"text","text":""}}"""))
    }
}
