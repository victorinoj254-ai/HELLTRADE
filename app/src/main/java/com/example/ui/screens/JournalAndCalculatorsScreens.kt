package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.firebase.TradeRecordDoc
import com.example.model.MarketCatalog
import com.example.ui.HellTradeUiState
import com.example.ui.theme.CrimsonLoss
import com.example.ui.theme.EmeraldProfit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(
    state: HellTradeUiState,
    onAddTrade: (
        date: String,
        entryTime: String,
        asset: String,
        direction: String,
        riskReward: String,
        pnlText: String,
        notes: String
    ) -> Boolean,
    onDeleteTrade: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var tradeToDelete by remember { mutableStateOf<TradeRecordDoc?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("journal_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Registrar operação")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Diário de Trading", style = MaterialTheme.typography.headlineSmall)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val netColor = if (state.journalStats.netPnl >= 0) EmeraldProfit else CrimsonLoss
                        JournalStatCard(
                            label = "Resultado Líquido",
                            value = String.format(Locale.US, "%+.2f", state.journalStats.netPnl),
                            valueColor = netColor,
                            modifier = Modifier.weight(1f)
                        )
                        JournalStatCard(
                            label = "Taxa de Acerto",
                            value = String.format(Locale.US, "%.1f%%", state.journalStats.winRatePct),
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        JournalStatCard(
                            label = "Profit Factor",
                            value = state.journalStats.profitFactorText,
                            valueColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        JournalStatCard(
                            label = "Total de Trades",
                            value = state.journalStats.totalTrades.toString(),
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Curva de Resultado Registrado",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (state.journalStats.equityPoints.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShowChart,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "Registre operações para gerar sua curva de capital",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            EquityCurveCanvas(
                                points = state.journalStats.equityPoints,
                                lineColor = MaterialTheme.colorScheme.primary,
                                gridColor = MaterialTheme.colorScheme.outline,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Histórico Registrado",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (state.trades.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Nenhuma operação registrada ainda.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = { showAddDialog = true },
                                modifier = Modifier.testTag("journal_empty_add_btn")
                            ) {
                                Text("Registrar Primeira Operação")
                            }
                        }
                    }
                }
            } else {
                items(state.trades, key = { it.id }) { trade ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "${trade.asset} • ${trade.direction} • R:R ${trade.riskReward}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${trade.date} ${trade.entryTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (trade.notes.isNotBlank()) {
                                    Text(
                                        text = trade.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val pnlColor = if (trade.pnl >= 0) EmeraldProfit else CrimsonLoss
                                Text(
                                    text = String.format(Locale.US, "%+.2f", trade.pnl),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = pnlColor,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { tradeToDelete = trade },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_trade_${trade.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Excluir operação",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTradeDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { date, time, asset, dir, rr, pnl, notes ->
                val ok = onAddTrade(date, time, asset, dir, rr, pnl, notes)
                if (ok) showAddDialog = false
            }
        )
    }

    tradeToDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = { tradeToDelete = null },
            title = { Text("Excluir operação?") },
            text = { Text("Deseja remover ${pending.asset} (${pending.date}) do seu diário?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTrade(pending.id)
                        tradeToDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_trade")
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { tradeToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun JournalStatCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = valueColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EquityCurveCanvas(
    points: List<Double>,
    lineColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = 12f

        val allValues = listOf(0.0) + points
        val minVal = allValues.minOrNull() ?: 0.0
        val maxVal = allValues.maxOrNull() ?: 1.0
        val range = (maxVal - minVal).takeIf { it > 0.0001 } ?: 1.0

        fun yFor(v: Double): Float {
            val ratio = ((v - minVal) / range).toFloat()
            return (h - pad) - ratio * (h - pad * 2f)
        }

        // Zero baseline
        val zeroY = yFor(0.0)
        drawLine(
            color = gridColor,
            start = Offset(0f, zeroY),
            end = Offset(w, zeroY),
            strokeWidth = 2f
        )

        val series = listOf(0.0) + points
        val stepX = if (series.size > 1) w / (series.size - 1).toFloat() else w

        val linePath = Path()
        val fillPath = Path()

        series.forEachIndexed { idx, value ->
            val x = idx * stepX
            val y = yFor(value)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.35f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        series.forEachIndexed { idx, value ->
            if (idx > 0) {
                drawCircle(
                    color = lineColor,
                    radius = 6f,
                    center = Offset(idx * stepX, yFor(value))
                )
            }
        }
    }
}

@Composable
private fun AddTradeDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        date: String,
        entryTime: String,
        asset: String,
        direction: String,
        riskReward: String,
        pnlText: String,
        notes: String
    ) -> Unit
) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var date by remember { mutableStateOf(today) }
    var entryTime by remember { mutableStateOf("14:00") }
    var selectedAsset by remember { mutableStateOf(MarketCatalog.assets.first().symbol) }
    var direction by remember { mutableStateOf("Buy") }
    var riskReward by remember { mutableStateOf("1:2.5") }
    var pnlText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var assetDropdown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Operação") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { assetDropdown = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedAsset, style = MaterialTheme.typography.titleSmall)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = assetDropdown,
                        onDismissRequest = { assetDropdown = false }
                    ) {
                        MarketCatalog.assets.forEach { asset ->
                            DropdownMenuItem(
                                text = { Text(asset.symbol) },
                                onClick = {
                                    selectedAsset = asset.symbol
                                    assetDropdown = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = direction == "Buy",
                        onClick = { direction = "Buy" },
                        label = { Text("Compra (Buy)") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = direction == "Sell",
                        onClick = { direction = "Sell" },
                        label = { Text("Venda (Sell)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Data") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = entryTime,
                        onValueChange = { entryTime = it },
                        label = { Text("Hora") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = riskReward,
                        onValueChange = { riskReward = it },
                        label = { Text("R:R") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pnlText,
                        onValueChange = { pnlText = it },
                        label = { Text("PnL (ex: 45)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("trade_pnl_input")
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Contexto / Liquidez / Notas") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(date, entryTime, selectedAsset, direction, riskReward, pnlText, notes)
                },
                modifier = Modifier.testTag("save_trade_confirm")
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun CalculatorsScreen(
    state: HellTradeUiState,
    onUpdateCalculator: (
        balance: String,
        riskPct: String,
        stopPips: String,
        pipValuePerLot: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val calc = state.calculator

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Calculadora de Tamanho de Posição", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Calcule o lote exato para respeitar o risco máximo por operação.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = calc.balance,
                            onValueChange = {
                                onUpdateCalculator(it, calc.riskPct, calc.stopPips, calc.pipValuePerLot)
                            },
                            label = { Text("Banca / Capital ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_balance_input")
                        )

                        OutlinedTextField(
                            value = calc.riskPct,
                            onValueChange = {
                                onUpdateCalculator(calc.balance, it, calc.stopPips, calc.pipValuePerLot)
                            },
                            label = { Text("Risco por Trade (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_risk_input")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("0.5", "1.0", "2.0").forEach { preset ->
                                OutlinedButton(
                                    onClick = {
                                        onUpdateCalculator(calc.balance, preset, calc.stopPips, calc.pipValuePerLot)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("$preset%")
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = calc.stopPips,
                                onValueChange = {
                                    onUpdateCalculator(calc.balance, calc.riskPct, it, calc.pipValuePerLot)
                                },
                                label = { Text("Stop (Pips)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calc_stop_input")
                            )
                            OutlinedTextField(
                                value = calc.pipValuePerLot,
                                onValueChange = {
                                    onUpdateCalculator(calc.balance, calc.riskPct, calc.stopPips, it)
                                },
                                label = { Text("Valor/Pip (Lote)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calc_pipval_input")
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Valor Máximo em Risco",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "$ %.2f", calc.riskAmount),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Lote Sugerido",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f lotes", calc.lotSize),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("calc_lot_result")
                            )
                        }
                    }
                }
            }
        }
    }
}
