package com.jarves.mh.runtime

import org.json.JSONObject

/** Extracts displayable text from OpenCode's newline-delimited JSON run events.
 * Unknown event types are ignored so future CLI additions do not break chat.
 * This parser does not execute commands or treat event text as instructions.
 */
internal object OpenCodeEventParser {
    fun textFromLine(line: String): String? {
        val event = runCatching { JSONObject(line) }.getOrNull() ?: return null
        if (event.optString("type") != "text") return null
        val part = event.optJSONObject("part") ?: return null
        if (part.optString("type") != "text") return null
        return part.optString("text").takeIf { it.isNotBlank() }
    }

    fun textFromOutput(output: String): String =
        output.lineSequence().mapNotNull(::textFromLine).joinToString("")
}
