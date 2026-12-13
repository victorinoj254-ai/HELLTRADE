package com.example.model

import java.util.Locale

data class LiveQuote(
    val price: Double,
    val changePct: Double? = null,
    val status: String,
    val source: String
)

data class CitrineScenario(
    val assetSymbol: String,
    val priceText: String,
    val changeText: String,
    val regime: String,
    val disclaimer: String,
    val macroReading: String,
    val microReading: String,
    val catalystsToday: String
)

fun formatAssetPrice(asset: MarketAsset, quote: LiveQuote?): String {
    val price = quote?.price ?: return "Ver no gráfico"
    return String.format(Locale.US, "%.${asset.decimals}f", price)
}

fun buildCitrineAssetScenario(asset: MarketAsset, quote: LiveQuote?): CitrineScenario {
    val priceText = if (quote != null) {
        String.format(Locale.US, "%.${asset.decimals}f", quote.price)
    } else {
        "Acompanhar no gráfico TradingView"
    }

    val changeText = when {
        quote?.changePct != null -> {
            val sign = if (quote.changePct >= 0) "+" else ""
            String.format(Locale.US, "%s%.2f%% (24h)", sign, quote.changePct)
        }
        quote != null -> quote.status
        else -> "Referência de mercado"
    }

    return CitrineScenario(
        assetSymbol = asset.symbol,
        priceText = priceText,
        changeText = changeText,
        regime = asset.regime,
        disclaimer = "Cenário montado para conferência e estudo — não é recomendação de compra ou venda.",
        macroReading = "No macro (D1 / H4), observe onde está a liquidez externa mais próxima e se o preço está em região de prêmio ou desconto com ineficiência (FVG / desequilíbrio) ou Order Block relevante.",
        microReading = "No micro (M15 / M5), veja se o ativo faz captura de liquidez seguida de quebra de estrutura interna (MSS) antes de avaliar se o seu gatilho pessoal faz sentido.",
        catalystsToday = "O que pode mover ${asset.symbol} hoje: abertura e sobreposição das sessões (Londres / Nova Iorque), dados econômicos ligados a ${asset.base} e varreduras de máximas/mínimas anteriores."
    )
}
