package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.MarketAsset
import com.example.model.MarketCatalog
import com.example.model.MarketCategory
import com.example.model.formatAssetPrice
import com.example.ui.HellTradeUiState
import com.example.ui.components.CitrineCompanionCard
import com.example.ui.components.TradingViewChartCard
import com.example.ui.theme.CrimsonLoss
import com.example.ui.theme.EmeraldProfit
import java.util.Locale

@Composable
fun MarketsScreen(
    state: HellTradeUiState,
    onRefreshQuotes: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenAssetDetail: (MarketAsset) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<MarketCategory?>(null) }

    val filteredAssets = remember(searchQuery, selectedCategory) {
        MarketCatalog.assets.filter { asset ->
            val matchesCat = selectedCategory == null || asset.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                asset.symbol.contains(searchQuery, ignoreCase = true) ||
                asset.name.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesSearch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mercados", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Atualização: ${state.lastUpdatedText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onRefreshQuotes,
                    enabled = !state.isRefreshingQuotes,
                    modifier = Modifier.testTag("markets_refresh_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.isRefreshingQuotes) "Atualizando" else "Atualizar")
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar EUR/USD, Ouro, Bitcoin...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("markets_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("Todos") }
                )
                MarketCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label) }
                    )
                }
            }
        }

        items(filteredAssets, key = { it.id }) { asset ->
            val quote = state.liveQuotes[asset.id]
            val isFav = asset.id in state.preferences.favoriteAssetIds
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenAssetDetail(asset) }
                    .testTag("market_row_${asset.id}"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = asset.symbol,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = asset.category.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${asset.name} • ${asset.regime}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatAssetPrice(asset, quote),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            val pct = quote?.changePct
                            if (pct != null) {
                                Text(
                                    text = String.format(Locale.US, "%+.2f%%", pct),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (pct >= 0) EmeraldProfit else CrimsonLoss,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text(
                                    text = quote?.status ?: "TradingView",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleFavorite(asset.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("market_fav_btn_${asset.id}")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = if (isFav) "Remover dos favoritos" else "Adicionar aos favoritos",
                                tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AssetDetailScreen(
    state: HellTradeUiState,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectAsset: (MarketAsset) -> Unit,
    onSelectInterval: (String) -> Unit,
    onOpenCitrine: () -> Unit,
    onSendCitrineMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val asset = state.selectedAsset
    val quote = state.liveQuotes[asset.id]
    val isFav = asset.id in state.preferences.favoriteAssetIds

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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = onBack,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.testTag("asset_detail_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Voltar para Mercados")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.symbol, style = MaterialTheme.typography.headlineMedium)
                            Text(
                                text = "${asset.name} • ${asset.regime}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Símbolo TV: ${asset.tvSymbol}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatAssetPrice(asset, quote),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = { onToggleFavorite(asset.id) },
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .testTag("asset_detail_fav_btn")
                            ) {
                                Text(if (isFav) "Nos Favoritos" else "Favoritar")
                            }
                        }
                    }
                }
            }
        }

        item {
            TradingViewChartCard(
                asset = asset,
                interval = state.chartInterval,
                isDarkTheme = state.preferences.darkMode,
                onSelectAsset = onSelectAsset,
                onSelectInterval = onSelectInterval,
                chartHeight = 420.dp
            )
        }

        item {
            CitrineCompanionCard(
                pageLabel = asset.symbol,
                activeAsset = asset,
                scenario = state.activeScenario,
                messages = state.citrineMessages,
                isResponding = state.isCitrineResponding,
                onSelectAsset = onSelectAsset,
                onSendMessage = onSendCitrineMessage,
                onOpenFullCitrine = onOpenCitrine
            )
        }
    }
}

@Composable
fun ChartsScreen(
    state: HellTradeUiState,
    onSelectAsset: (MarketAsset) -> Unit,
    onSelectInterval: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text("Terminal de Gráficos", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Arraste para esquerda/direita para ver o histórico e use dois dedos para zoom.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TradingViewChartCard(
            asset = state.selectedAsset,
            interval = state.chartInterval,
            isDarkTheme = state.preferences.darkMode,
            onSelectAsset = onSelectAsset,
            onSelectInterval = onSelectInterval,
            chartHeight = androidx.compose.ui.unit.Dp.Unspecified,
            modifier = Modifier.weight(1f)
        )
    }
}
