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

    /**
     * Use provider-supplied per-token USD rates only when both directions are known.
     * Missing, negative or non-finite rates must never be labelled free or paid.
     * An explicit free model identifier remains free without a pricing response.
     */
    fun classifyFromRates(modelId: String, inputUsdPerToken: Double?, outputUsdPerToken: Double?): OpenCodeModelCost {
        if (classify(modelId) == OpenCodeModelCost.FREE) return OpenCodeModelCost.FREE
        if (inputUsdPerToken == null || outputUsdPerToken == null ||
            !inputUsdPerToken.isFinite() || !outputUsdPerToken.isFinite() ||
            inputUsdPerToken < 0.0 || outputUsdPerToken < 0.0
        ) return OpenCodeModelCost.UNKNOWN
        return if (inputUsdPerToken == 0.0 && outputUsdPerToken == 0.0) {
            OpenCodeModelCost.FREE
        } else {
            OpenCodeModelCost.PAID
        }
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
