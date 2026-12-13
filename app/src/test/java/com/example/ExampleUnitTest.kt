package com.example

import com.example.model.LiveQuote
import com.example.model.MarketCatalog
import com.example.model.buildCitrineAssetScenario
import com.example.ui.CalculatorState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun calculatorState_computesRiskAndLotsCorrectly() {
        val state = CalculatorState(
            balance = "1000",
            riskPct = "1.0",
            stopPips = "20",
            pipValuePerLot = "10"
        )
        assertEquals(10.0, state.riskAmount, 0.001)
        assertEquals(0.05, state.lotSize, 0.001)
    }

    @Test
    fun citrineScenario_formatsLiveQuoteAndIncludesDisclaimer() {
        val eurUsd = MarketCatalog.findById("EURUSD")
        val scenario = buildCitrineAssetScenario(
            asset = eurUsd,
            quote = LiveQuote(price = 1.08542, changePct = null, status = "Ref. BCE", source = "Frankfurter")
        )
        assertEquals("EUR/USD", scenario.assetSymbol)
        assertEquals("1.08542", scenario.priceText)
        assertTrue(scenario.disclaimer.contains("estudo"))
    }
}
