package com.example.model

data class AnalysisPost(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val asset: String,
    val timeframe: String,
    val author: String,
    val date: String,
    val tags: List<String>,
    val content: String
)

data class AcademyLesson(
    val id: String,
    val title: String,
    val duration: String,
    val type: String,
    val summary: String
)

data class AcademyModule(
    val id: String,
    val title: String,
    val lessons: List<AcademyLesson>
)

data class AcademyCourse(
    val id: String,
    val title: String,
    val category: String,
    val level: String,
    val access: String,
    val description: String,
    val modules: List<AcademyModule>
)

data class EconomicEvent(
    val id: String,
    val date: String,
    val timeUtc: String,
    val currency: String,
    val impact: String,
    val category: String,
    val event: String,
    val previous: String,
    val forecast: String,
    val actual: String
)

data class MarketNewsItem(
    val id: String,
    val asset: String,
    val category: String,
    val currency: String,
    val source: String,
    val time: String,
    val title: String,
    val summary: String
)

object EditorialCatalog {
    val initialPosts = listOf(
        AnalysisPost(
            id = "an-1",
            title = "Estrutura de Liquidez Institucional no EUR/USD e Mapeamento de PD Arrays",
            subtitle = "Leitura macro em H4/D1, zonas de prêmio e desconto e confirmação de fluxo no micro.",
            category = "SMC",
            asset = "EUR/USD",
            timeframe = "H4 / M15",
            author = "HELL TRADE Owner",
            date = "2026-12-12",
            tags = listOf("EUR/USD", "Liquidez", "FVG", "Estrutura"),
            content = """
                A leitura de mercado no EUR/USD foca na identificação de liquidez externa acima/abaixo de máximas e mínimas relevantes antes de buscar deslocamento estrutural.

                1. Contexto Macro (D1 / H4)
                Verifique se o preço está operando sobre uma ineficiência (Fair Value Gap) ou Order Block após varredura de liquidez.

                2. Refinamento no Micro (M15 / M5)
                Aguarde quebra de estrutura interna (MSS) e formação de zona de interesse alinhada ao sentido macro. Isto é um cenário de estudo, não recomendação de entrada.
            """.trimIndent()
        ),
        AnalysisPost(
            id = "an-2",
            title = "Ouro (XAU/USD): Expansão, Lateralização e Proteção de Capital",
            subtitle = "Como interpretar dias de alta amplitude vs. dias comprimidos em faixa estreita.",
            category = "Gestão de Risco",
            asset = "XAU/USD",
            timeframe = "D1 / H1",
            author = "HELL TRADE Owner",
            date = "2026-12-11",
            tags = listOf("XAU/USD", "Risco", "Sessões"),
            content = """
                O XAU/USD alterna fases de compressão (onde acumula ordens) com impulsos fortes nas janelas de Londres e Nova Iorque.

                Evite perseguir velas estendidas sem estrutura clara e mantenha o risco fixo por operação alinhado ao seu plano.
            """.trimIndent()
        )
    )

    val courses = listOf(
        AcademyCourse(
            id = "crs-1",
            title = "Estrutura de Mercado, Liquidez e Leitura Multi-Timeframe",
            category = "Market Structure",
            level = "Iniciante / Intermediário",
            access = "Gratuito",
            description = "Conecte o contexto macro (D1/H4) ao refinamento no micro (M15/M5) com disciplina.",
            modules = listOf(
                AcademyModule(
                    id = "mod-1",
                    title = "Módulo 1: Fluxo, Liquidez e Ineficiências",
                    lessons = listOf(
                        AcademyLesson(
                            id = "les-1",
                            title = "1.1 Liquidez Externa e Interna no Preço",
                            duration = "15:00",
                            type = "Guia Estrutural",
                            summary = "Onde o mercado costuma buscar liquidez antes de definir expansão ou reversão."
                        ),
                        AcademyLesson(
                            id = "les-2",
                            title = "1.2 Macro para Micro: Alinhamento de Cenários",
                            duration = "18:20",
                            type = "Checklist",
                            summary = "Como ler o quadro amplo e refinar zonas sem antecipar movimentos."
                        )
                    )
                )
            )
        ),
        AcademyCourse(
            id = "crs-2",
            title = "Gestão de Risco e Controle Emocional",
            category = "Risk Management",
            level = "Todos os Níveis",
            access = "Gratuito",
            description = "Tamanho de posição, expectativa matemática e critérios para não forçar operações.",
            modules = listOf(
                AcademyModule(
                    id = "mod-2",
                    title = "Módulo 1: Sobrevivência e Consistência",
                    lessons = listOf(
                        AcademyLesson(
                            id = "les-3",
                            title = "1.1 Risco Fixo e Proteção contra Drawdown",
                            duration = "16:40",
                            type = "Aula Técnica",
                            summary = "Por que o controle de perda máxima diária sustenta a consistência no longo prazo."
                        ),
                        AcademyLesson(
                            id = "les-4",
                            title = "1.2 Diário de Execução e Revisão Semanal",
                            duration = "14:15",
                            type = "Prática",
                            summary = "Como transformar cada operação registrada em dados acionáveis para evitar erros repetidos."
                        )
                    )
                )
            )
        )
    )

    val economicEvents = listOf(
        EconomicEvent("ev-1", "2026-12-12", "13:30", "USD", "High", "Inflação", "PPI / Core Inflation Release", "0.2%", "0.2%", "Publicado"),
        EconomicEvent("ev-2", "2026-12-12", "15:00", "USD", "Medium", "Sentimento", "Consumer Sentiment Index", "71.8", "72.5", "Publicado"),
        EconomicEvent("ev-3", "2026-12-14", "07:00", "GBP", "Medium", "Emprego", "UK Employment & Wage Indicator", "4.3%", "4.3%", "Pendente"),
        EconomicEvent("ev-4", "2026-12-14", "13:30", "EUR", "High", "Banco Central", "ECB Monetary Policy Commentary", "-", "-", "Pendente"),
        EconomicEvent("ev-5", "2026-12-15", "23:30", "JPY", "High", "Inflação", "BoJ / Tokyo Price Data", "1.9%", "2.0%", "Pendente")
    )

    val marketNews = listOf(
        MarketNewsItem("nw-1", "EUR/USD", "Forex", "EUR", "BCE / Macro", "Hoje", "Expectativas de juros na Zona do Euro e EUA guiam o fluxo do EUR/USD", "Investidores avaliam sinais de inflação e política monetária antes das próximas janelas de liquidez."),
        MarketNewsItem("nw-2", "GBP/USD", "Forex", "GBP", "BoE / Mercados", "Hoje", "Libra reage a dados econômicos do Reino Unido e comportamento do dólar", "Atenção à reação do preço em níveis de liquidez de sessão europeia e americana."),
        MarketNewsItem("nw-3", "XAU/USD", "Commodities", "XAU", "Gold Market", "Hoje", "Ouro monitora rendimentos reais e demanda institucional em zonas técnicas", "Movimentos de expansão e lateralização do XAU/USD seguem sensíveis a dados macro dos EUA."),
        MarketNewsItem("nw-4", "BTC/USD", "Crypto", "BTC", "Crypto Desk", "Hoje", "Bitcoin oscila entre zonas de liquidez e fluxo institucional em ETFs", "Acompanhe estrutura em H4 e comportamento nos horários de maior volume global."),
        MarketNewsItem("nw-5", "NASDAQ 100", "Índices", "USD", "US Equities", "Hoje", "Índices americanos reagem a juros e expectativa de lucros corporativos", "A abertura de Nova Iorque concentra movimentos de varredura e expansão direcional.")
    )
}
