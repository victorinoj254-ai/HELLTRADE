package com.example.model

enum class MarketCategory(val label: String) {
    FOREX("Forex"),
    COMMODITIES("Commodities"),
    INDICES("Índices"),
    CRYPTO("Crypto")
}

data class MarketAsset(
    val id: String,
    val symbol: String,
    val name: String,
    val category: MarketCategory,
    val tvSymbol: String,
    val decimals: Int,
    val pipSize: Double,
    val base: String,
    val quote: String,
    val regime: String,
    val cgId: String? = null
)

object MarketCatalog {
    val assets: List<MarketAsset> = listOf(
        MarketAsset("EURUSD", "EUR/USD", "Euro / Dólar Americano", MarketCategory.FOREX, "FX:EURUSD", 5, 0.0001, "EUR", "USD", "Expansão Direcional"),
        MarketAsset("GBPUSD", "GBP/USD", "Libra Esterlina / Dólar Americano", MarketCategory.FOREX, "FX:GBPUSD", 5, 0.0001, "GBP", "USD", "Teste de Liquidez"),
        MarketAsset("USDJPY", "USD/JPY", "Dólar Americano / Iene Japonês", MarketCategory.FOREX, "FX:USDJPY", 3, 0.01, "USD", "JPY", "Alta Amplitude"),
        MarketAsset("USDCAD", "USD/CAD", "Dólar Americano / Dólar Canadense", MarketCategory.FOREX, "FX:USDCAD", 5, 0.0001, "USD", "CAD", "Lateralização / Faixa"),
        MarketAsset("AUDUSD", "AUD/USD", "Dólar Australiano / Dólar Americano", MarketCategory.FOREX, "FX:AUDUSD", 5, 0.0001, "AUD", "USD", "Consolidação"),
        MarketAsset("NZDUSD", "NZD/USD", "Dólar Neozelandês / Dólar Americano", MarketCategory.FOREX, "FX:NZDUSD", 5, 0.0001, "NZD", "USD", "Lateralização / Faixa"),
        MarketAsset("EURJPY", "EUR/JPY", "Euro / Iene Japonês", MarketCategory.FOREX, "FX:EURJPY", 3, 0.01, "EUR", "JPY", "Expansão Direcional"),
        MarketAsset("GBPJPY", "GBP/JPY", "Libra Esterlina / Iene Japonês", MarketCategory.FOREX, "FX:GBPJPY", 3, 0.01, "GBP", "JPY", "Alta Volatilidade"),
        MarketAsset("XAUUSD", "XAU/USD", "Ouro Spot / Dólar Americano", MarketCategory.COMMODITIES, "OANDA:XAUUSD", 2, 0.1, "XAU", "USD", "Expansão Direcional"),
        MarketAsset("XAGUSD", "XAG/USD", "Prata Spot / Dólar Americano", MarketCategory.COMMODITIES, "OANDA:XAGUSD", 3, 0.01, "XAG", "USD", "Transição Estrutural"),
        MarketAsset("USOIL", "WTI/USD", "Petróleo Bruto WTI", MarketCategory.COMMODITIES, "OANDA:WTICOUSD", 2, 0.01, "WTI", "USD", "Faixa de Liquidez"),
        MarketAsset("US100", "NASDAQ 100", "US Tech 100 CFD", MarketCategory.INDICES, "OANDA:NAS100USD", 2, 1.0, "USD", "USD", "Expansão em Sessão NY"),
        MarketAsset("US500", "S&P 500", "S&P 500 CFD", MarketCategory.INDICES, "OANDA:SPX500USD", 2, 1.0, "USD", "USD", "Fluxo Institucional"),
        MarketAsset("US30", "DOW JONES", "Dow Jones 30 CFD", MarketCategory.INDICES, "OANDA:US30USD", 2, 1.0, "USD", "USD", "Consolidação / Ajuste"),
        MarketAsset("DE40", "DAX 40", "Germany 40 CFD", MarketCategory.INDICES, "OANDA:DE30EUR", 2, 1.0, "EUR", "EUR", "Sessão Europeia"),
        MarketAsset("BTCUSD", "BTC/USD", "Bitcoin / Dólar Americano", MarketCategory.CRYPTO, "BINANCE:BTCUSDT", 2, 1.0, "BTC", "USD", "Volatilidade Contínua", cgId = "bitcoin"),
        MarketAsset("ETHUSD", "ETH/USD", "Ethereum / Dólar Americano", MarketCategory.CRYPTO, "BINANCE:ETHUSDT", 2, 1.0, "ETH", "USD", "Acompanhando BTC", cgId = "ethereum"),
        MarketAsset("SOLUSD", "SOL/USD", "Solana / Dólar Americano", MarketCategory.CRYPTO, "BINANCE:SOLUSDT", 2, 0.1, "SOL", "USD", "Alta Beta", cgId = "solana"),
        MarketAsset("XRPUSD", "XRP/USD", "Ripple / Dólar Americano", MarketCategory.CRYPTO, "BINANCE:XRPUSDT", 4, 0.0001, "XRP", "USD", "Faixa Técnica", cgId = "ripple")
    )

    val defaultFavoriteIds: Set<String> = setOf("EURUSD", "GBPUSD", "EURJPY", "USDJPY", "XAUUSD", "BTCUSD")

    fun findById(id: String): MarketAsset = assets.firstOrNull { it.id == id } ?: assets.first()
}
