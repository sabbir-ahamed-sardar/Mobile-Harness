package com.jarves.mh.runtime

/**
 * OpenCode's 'models' command prints one provider/model identifier per line.
 * Keep only usable identifiers; terminal banners and progress output must not
 * appear as selectable models.
 */
internal object OpenCodeModelCatalog {
    private val identifier = Regex("[A-Za-z0-9][A-Za-z0-9._-]*/[A-Za-z0-9][A-Za-z0-9._:/+-]*")

    private val ansiEscape = Regex("""\u001B\[[0-?]*[ -/]*[@-~]""")

    fun parse(lines: List<String>): List<String> =
        lines.asSequence()
            .map { it.replace(ansiEscape, "").trim() }
            .filter { identifier.matches(it) }
            .distinct()
            .sorted()
            .toList()
}

/** Free is only asserted for explicitly marked free model IDs. Unknown is not paid. */
internal enum class OpenCodeModelCost { FREE, PAID, UNKNOWN }

internal object OpenCodeModelPricing {
    fun classify(modelId: String, explicitCost: OpenCodeModelCost? = null): OpenCodeModelCost {
        if (explicitCost != null) return explicitCost
        val name = modelId.substringAfter('/', missingDelimiterValue = modelId)
        return if (name.endsWith(":free", ignoreCase = true) ||
            name.endsWith("-free", ignoreCase = true)
        ) OpenCodeModelCost.FREE else OpenCodeModelCost.UNKNOWN
    }

    fun filter(
        models: List<String>,
        cost: OpenCodeModelCost?,
        prices: Map<String, OpenCodeModelCost> = emptyMap(),
    ): List<String> = if (cost == null) models else models.filter {
        classify(it, prices[it]) == cost
    }
}

/** Labels used by the model picker. No cost inference from provider names. */
internal fun OpenCodeModelCost.displayLabel(): String = when (this) {
    OpenCodeModelCost.FREE -> "Free"
    OpenCodeModelCost.PAID -> "Paid"
    OpenCodeModelCost.UNKNOWN -> "Price unknown"
}
