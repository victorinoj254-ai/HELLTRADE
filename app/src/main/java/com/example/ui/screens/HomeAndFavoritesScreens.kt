package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MarketAsset
import com.example.model.MarketCatalog
import com.example.model.buildCitrineAssetScenario
import com.example.model.formatAssetPrice
import com.example.ui.HellTradeUiState
import com.example.ui.components.CitrineCompanionCard
import com.example.ui.components.TradingViewChartCard
import com.example.ui.theme.EmeraldProfit
import com.example.ui.theme.Obsidian900
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: HellTradeUiState,
    onSelectAsset: (MarketAsset) -> Unit,
    onSelectInterval: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenCharts: () -> Unit,
    onOpenAssetDetail: (MarketAsset) -> Unit,
    onOpenCitrine: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onSendCitrineMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Institutional Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_terminal),
                        contentDescription = "Banner institucional HELL TRADE",
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Obsidian900.copy(alpha = 0.72f),
                                        Obsidian900.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "HELL TRADE • ANÁLISE & DISCIPLINA",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = state.preferences.heroTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = state.preferences.heroSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenFavorites,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("home_favorites_cta")
                            ) {
                                Text("Ativos Favoritos", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onOpenCharts,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.testTag("home_charts_cta")
                            ) {
                                Text("Gráficos", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 4 KPI Summary Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiTile(
                    label = "Favoritos",
                    value = state.preferences.favoriteAssetIds.size.toString(),
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Trades",
                    value = state.journalStats.totalTrades.toString(),
                    accentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Win Rate",
                    value = String.format(Locale.US, "%.0f%%", state.journalStats.winRatePct),
                    accentColor = EmeraldProfit,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Sync",
                    value = state.lastUpdatedText.take(5),
                    accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick-Access Tools Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Módulos do Terminal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                val shortcuts = listOf(
                    Triple("Gráficos", Icons.Default.CandlestickChart, "charts"),
                    Triple("Notícias", Icons.Default.Event, "news"),
                    Triple("Análises", Icons.Default.Article, "analysis"),
                    Triple("Academia", Icons.Default.School, "academy"),
                    Triple("Calculadora", Icons.Default.Calculate, "calculators"),
                    Triple("Conta & CMS", Icons.Default.Settings, "workspace")
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 3
                ) {
                    shortcuts.forEach { (title, icon, route) ->
                        QuickModuleTile(
                            title = title,
                            icon = icon,
                            onClick = { onNavigateRoute(route) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_module_$route")
                        )
                    }
                }
            }
        }

        // Citrine AI Companion Preview
        item {
            CitrineCompanionCard(
                pageLabel = "Início",
                activeAsset = state.selectedAsset,
                scenario = state.activeScenario,
                messages = state.citrineMessages,
                isResponding = state.isCitrineResponding,
                onSelectAsset = onSelectAsset,
                onSendMessage = onSendCitrineMessage,
                onOpenFullCitrine = onOpenCitrine
            )
        }

        // Interactive TradingView Chart Preview
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Gráfico — ${state.selectedAsset.symbol}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Toque em ferramentas para desenhar e medir liquidez.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = { onOpenAssetDetail(state.selectedAsset) },
                        modifier = Modifier.testTag("home_open_asset_detail")
                    ) {
                        Text("Analisar Ativo")
                    }
                }
                TradingViewChartCard(
                    asset = state.selectedAsset,
                    interval = state.chartInterval,
                    isDarkTheme = state.preferences.darkMode,
                    onSelectAsset = onSelectAsset,
                    onSelectInterval = onSelectInterval,
                    chartHeight = 360.dp
                )
            }
        }
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickModuleTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesScreen(
    state: HellTradeUiState,
    onSelectAsset: (MarketAsset) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenAssetDetail: (MarketAsset) -> Unit,
    onOpenCitrine: () -> Unit,
    onSendCitrineMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editorOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Meus Ativos Favoritos",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Compare movimento vs. lateralização e acompanhe cenários prévios.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { editorOpen = !editorOpen },
                        modifier = Modifier.testTag("favorites_edit_toggle")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (editorOpen) "Fechar" else "Editar")
                    }
                }
            }
        }

        // Editor of Favorites
        item {
            AnimatedVisibility(visible = editorOpen) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Buscar par ou ativo...") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("favorites_search_input")
                        )
                        val filtered = MarketCatalog.assets.filter {
                            it.symbol.contains(searchQuery, ignoreCase = true) ||
                                it.name.contains(searchQuery, ignoreCase = true)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filtered.forEach { asset ->
                                val isFav = asset.id in state.preferences.favoriteAssetIds
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isFav) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onToggleFavorite(asset.id) }
                                        .testTag("fav_chip_${asset.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = asset.symbol,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isFav) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = null,
                                            tint = if (isFav) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Movement vs Sideways comparison
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val mostMoved = state.favoriteComparison.mostMoved
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "MAIOR MOVIMENTO",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldProfit,
                            fontWeight = FontWeight.Bold
                        )
                        if (mostMoved != null) {
                            Text(
                                text = "${mostMoved.first.symbol} • ${formatAssetPrice(mostMoved.first, mostMoved.second)}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            val pct = mostMoved.second?.changePct
                            Text(
                                text = if (pct != null) String.format(Locale.US, "%+.2f%% (24h)", pct) else mostMoved.first.regime,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text("Sem favoritos", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                val sideways = state.favoriteComparison.mostSideways
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "MAIS LATERALIZADO",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        if (sideways != null) {
                            Text(text = sideways.symbol, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = sideways.regime,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text("Sem favoritos", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Citrine Preview
        item {
            CitrineCompanionCard(
                pageLabel = "Favoritos",
                activeAsset = state.selectedAsset,
                scenario = state.activeScenario,
                messages = state.citrineMessages,
                isResponding = state.isCitrineResponding,
                onSelectAsset = onSelectAsset,
                onSendMessage = onSendCitrineMessage,
                onOpenFullCitrine = onOpenCitrine
            )
        }

        // Favorite Asset Cards
        if (state.favoriteComparison.favorites.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text("Nenhum ativo favorito selecionado", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Toque em Editar para adicionar pares de Forex, Ouro, Índices ou Crypto.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(state.favoriteComparison.favorites, key = { it.id }) { asset ->
                val quote = state.liveQuotes[asset.id]
                val scenario = buildCitrineAssetScenario(asset, quote)
                val relatedNews = state.marketNews.filter {
                    it.asset == asset.symbol || it.currency == asset.base || it.currency == asset.quote
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${asset.category.label.uppercase()} • ${asset.regime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = asset.symbol,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = asset.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatAssetPrice(asset, quote),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = quote?.status ?: "Gráfico disponível",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "O que pode mover hoje: ${scenario.catalystsToday}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Cenário prévio: ${scenario.macroReading}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (relatedNews.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Notícias Relativas",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                relatedNews.take(2).forEach { news ->
                                    Text(
                                        text = "• ${news.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onOpenAssetDetail(asset) },
                                modifier = Modifier.testTag("fav_analyze_${asset.id}")
                            ) {
                                Text("Ver Gráfico & Análise")
                            }
                            TextButton(
                                onClick = { onToggleFavorite(asset.id) },
                                modifier = Modifier.testTag("fav_remove_${asset.id}")
                            ) {
                                Text("Remover", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
