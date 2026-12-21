package com.jarves.mh.runtime

/**
 * OpenCode's 'models' command prints one provider/model identifier per line.
 * Keep only usable identifiers; terminal banners and progress output must not
 * appear as selectable models.
 */
internal object OpenCodeModelCatalog {
    private val identifier = Regex("[A-Za-z0-9][A-Za-z0-9._-]*/[A-Za-z0-9][A-Za-z0-9._:/+-]*")

    fun parse(lines: List<String>): List<String> =
        lines.asSequence()
            .map(String::trim)
            .filter { identifier.matches(it) }
            .distinct()
            .sorted()
            .toList()
}
