package com.example.ui.components

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.LiveQuote
import com.example.model.MarketAsset
import com.example.model.MarketCatalog
import com.example.model.formatAssetPrice
import com.example.ui.theme.CrimsonLoss
import com.example.ui.theme.EmeraldProfit
import java.util.Locale

@Composable
fun LiveTickerStrip(
    selectedAsset: MarketAsset,
    liveQuotes: Map<String, LiveQuote>,
    onSelectAsset: (MarketAsset) -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredIds = remember {
        listOf("EURUSD", "GBPUSD", "XAUUSD", "US100", "BTCUSD", "ETHUSD")
    }
    val featuredAssets = remember {
        featuredIds.map { MarketCatalog.findById(it) }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        featuredAssets.forEach { asset ->
            val quote = liveQuotes[asset.id]
            val isSelected = asset.id == selectedAsset.id
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectAsset(asset) }
                    .testTag("ticker_chip_${asset.id}"),
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = asset.symbol,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatAssetPrice(asset, quote),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val pct = quote?.changePct
                    if (pct != null) {
                        val color = if (pct >= 0) EmeraldProfit else CrimsonLoss
                        Text(
                            text = String.format(Locale.US, "%+.2f%%", pct),
                            style = MaterialTheme.typography.labelSmall,
                            color = color,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun TradingViewChartCard(
    asset: MarketAsset,
    interval: String,
    isDarkTheme: Boolean,
    onSelectAsset: (MarketAsset) -> Unit,
    onSelectInterval: (String) -> Unit,
    chartHeight: Dp = 380.dp,
    modifier: Modifier = Modifier
) {
    val timeframes = remember {
        listOf(
            "5m" to "5",
            "15m" to "15",
            "1H" to "60",
            "4H" to "240",
            "1D" to "1D"
        )
    }
    var assetMenuOpen by remember { mutableStateOf(false) }
    var isPageLoading by remember(asset.tvSymbol, interval, isDarkTheme) { mutableStateOf(true) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { assetMenuOpen = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("chart_asset_selector"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = asset.symbol,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Selecionar ativo do gráfico",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownMenu(
                        expanded = assetMenuOpen,
                        onDismissRequest = { assetMenuOpen = false }
                    ) {
                        MarketCatalog.assets.forEach { item ->
                            DropdownMenuItem(
                                text = { Text("${item.symbol} (${item.category.label})") },
                                onClick = {
                                    onSelectAsset(item)
                                    assetMenuOpen = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    timeframes.forEach { (label, value) ->
                        val active = interval == value
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { onSelectInterval(value) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("tf_btn_$value")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            val chartContainerModifier = if (chartHeight == Dp.Unspecified) {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
            } else {
                Modifier
                    .fillMaxWidth()
                    .height(chartHeight)
            }

            Box(
                modifier = chartContainerModifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val htmlContent = remember(asset.tvSymbol, interval, isDarkTheme) {
                    buildTradingViewHtml(
                        tvSymbol = asset.tvSymbol,
                        interval = interval,
                        theme = if (isDarkTheme) "dark" else "light"
                    )
                }

                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            isFocusable = true
                            isFocusableInTouchMode = true
                            overScrollMode = View.OVER_SCROLL_NEVER
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.setSupportZoom(false)
                            settings.builtInZoomControls = false
                            settings.displayZoomControls = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            // Prevent parent LazyColumn/ScrollView from stealing pan & zoom gestures
                            setOnTouchListener { view, event ->
                                when (event.actionMasked) {
                                    MotionEvent.ACTION_DOWN,
                                    MotionEvent.ACTION_MOVE,
                                    MotionEvent.ACTION_POINTER_DOWN -> {
                                        view.parent?.requestDisallowInterceptTouchEvent(true)
                                    }
                                    MotionEvent.ACTION_UP,
                                    MotionEvent.ACTION_CANCEL -> {
                                        view.parent?.requestDisallowInterceptTouchEvent(false)
                                    }
                                }
                                false
                            }
                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isPageLoading = false
                                }
                            }
                            tag = "${asset.tvSymbol}|$interval|$isDarkTheme"
                            loadDataWithBaseURL(
                                "https://www.tradingview.com",
                                htmlContent,
                                "text/html",
                                "UTF-8",
                                null
                            )
                        }
                    },
                    update = { webView ->
                        val signature = "${asset.tvSymbol}|$interval|$isDarkTheme"
                        if (webView.tag != signature) {
                            webView.tag = signature
                            isPageLoading = true
                            webView.loadDataWithBaseURL(
                                "https://www.tradingview.com",
                                htmlContent,
                                "text/html",
                                "UTF-8",
                                null
                            )
                        }
                    }
                )

                if (isPageLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

private fun buildTradingViewHtml(tvSymbol: String, interval: String, theme: String): String {
    val bgHex = if (theme == "dark") "#111318" else "#FFFFFF"
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style>
            html, body {
              margin: 0;
              padding: 0;
              width: 100%;
              height: 100%;
              background: $bgHex;
              overflow: hidden;
              touch-action: none;
            }
            .tradingview-widget-container, .tradingview-widget-container__widget {
              width: 100%;
              height: 100%;
            }
            iframe {
              width: 100% !important;
              height: 100% !important;
              touch-action: auto !important;
            }
          </style>
        </head>
        <body>
          <div class="tradingview-widget-container">
            <div class="tradingview-widget-container__widget"></div>
            <script type="text/javascript" src="https://s3.tradingview.com/external-embedding/embed-widget-advanced-chart.js" async>
            {
              "autosize": true,
              "symbol": "$tvSymbol",
              "interval": "$interval",
              "timezone": "Africa/Luanda",
              "theme": "$theme",
              "style": "1",
              "locale": "pt",
              "withdateranges": true,
              "hide_side_toolbar": false,
              "hide_top_toolbar": false,
              "allow_symbol_change": true,
              "enable_publishing": false,
              "save_image": false,
              "calendar": false,
              "support_host": "https://www.tradingview.com"
            }
            </script>
          </div>
        </body>
        </html>
    """.trimIndent()
}
