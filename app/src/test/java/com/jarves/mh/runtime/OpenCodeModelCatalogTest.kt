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
    fun stripsAnsiColorCodesFromCliModelList() {
        assertEquals(
            listOf("openrouter/example:free"),
            OpenCodeModelCatalog.parse(listOf("\u001B[32mopenrouter/example:free\u001B[0m")),
        )
    }

    @Test
    fun rejectsUnqualifiedAndUnsafeNames() {
        assertEquals(
            emptyList<String>(),
            OpenCodeModelCatalog.parse(listOf("gpt-5", "../model", "a/b c", "--help")),
        )
    }
    @Test
    fun explicitlyFreeModelsAreRecognizedWithoutGuessingPaidStatus() {
        assertEquals(OpenCodeModelCost.FREE, OpenCodeModelPricing.classify("openrouter/example:free"))
        assertEquals(OpenCodeModelCost.FREE, OpenCodeModelPricing.classify("opencode/example-free"))
        assertEquals(OpenCodeModelCost.UNKNOWN, OpenCodeModelPricing.classify("opencode/example"))
        assertEquals(OpenCodeModelCost.PAID, OpenCodeModelPricing.classify("opencode/example", OpenCodeModelCost.PAID))
    }

    @Test
    fun costFilterSupportsFreePaidAndUnknown() {
        val models = listOf("openrouter/example:free", "opencode/paid", "opencode/unspecified")
        val prices = mapOf("opencode/paid" to OpenCodeModelCost.PAID)
        assertEquals(listOf("openrouter/example:free"),
            OpenCodeModelPricing.filter(models, OpenCodeModelCost.FREE, prices))
        assertEquals(listOf("opencode/paid"),
            OpenCodeModelPricing.filter(models, OpenCodeModelCost.PAID, prices))
        assertEquals(listOf("opencode/unspecified"),
            OpenCodeModelPricing.filter(models, OpenCodeModelCost.UNKNOWN, prices))
    }
    @Test
    fun providerRatesRequireCompleteValidData() {
        val model = "opencode/example"
        assertEquals(OpenCodeModelCost.FREE, OpenCodeModelPricing.classifyFromRates(model, 0.0, 0.0))
        assertEquals(OpenCodeModelCost.PAID, OpenCodeModelPricing.classifyFromRates(model, 0.0, 0.00001))
        assertEquals(OpenCodeModelCost.UNKNOWN, OpenCodeModelPricing.classifyFromRates(model, null, 0.0))
        assertEquals(OpenCodeModelCost.UNKNOWN, OpenCodeModelPricing.classifyFromRates(model, -1.0, 0.0))
        assertEquals(OpenCodeModelCost.UNKNOWN, OpenCodeModelPricing.classifyFromRates(model, Double.NaN, 0.0))
        assertEquals(OpenCodeModelCost.FREE, OpenCodeModelPricing.classifyFromRates("openrouter/example:free", null, null))
    }

}
