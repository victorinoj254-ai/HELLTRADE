package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MarketAsset
import com.example.ui.HellTradeUiState
import com.example.ui.components.CitrineCompanionCard
import com.example.ui.theme.CrimsonLoss
import com.example.ui.theme.EmeraldProfit

@Composable
fun NewsCalendarScreen(
    state: HellTradeUiState,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var impactFilter by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Notícias & Calendário Econômico", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Calendário (UTC)") },
                    modifier = Modifier.testTag("news_tab_calendar")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Notícias de Mercado") },
                    modifier = Modifier.testTag("news_tab_feed")
                )
            }
        }

        if (selectedTab == 0) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null to "Todos", "High" to "Alto Impacto", "Medium" to "Médio").forEach { (key, label) ->
                        FilterChip(
                            selected = impactFilter == key,
                            onClick = { impactFilter = key },
                            label = { Text(label) }
                        )
                    }
                }
            }
            val events = state.economicEvents.filter { impactFilter == null || it.impact == impactFilter }
            items(events, key = { it.id }) { ev ->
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = ev.currency,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "• ${ev.impact}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ev.impact == "High") CrimsonLoss else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(ev.event, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${ev.date} às ${ev.timeUtc} UTC • ${ev.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Prev: ${ev.forecast}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        } else {
            items(state.marketNews, key = { it.id }) { news ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${news.asset} • ${news.source}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = news.time,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(news.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = news.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnalysisScreen(
    state: HellTradeUiState,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var onlyBookmarks by remember { mutableStateOf(false) }
    val posts = state.analysisPosts.filter { !onlyBookmarks || it.id in state.preferences.bookmarkedPostIds }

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
                Text("Análises Estruturais", style = MaterialTheme.typography.headlineSmall)
                FilterChip(
                    selected = onlyBookmarks,
                    onClick = { onlyBookmarks = !onlyBookmarks },
                    label = { Text("Salvos") }
                )
            }
        }

        if (posts.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "Nenhuma análise salva ainda.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(posts, key = { it.id }) { post ->
                val isSaved = post.id in state.preferences.bookmarkedPostIds
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${post.asset} • ${post.timeframe} • ${post.date}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onToggleBookmark(post.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("bookmark_post_${post.id}")
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = if (isSaved) "Remover dos salvos" else "Salvar análise",
                                    tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = post.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(post.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun AcademyScreen(
    state: HellTradeUiState,
    onToggleLessonComplete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalLessons = state.courses.sumOf { c -> c.modules.sumOf { m -> m.lessons.size } }
    val completedCount = state.preferences.completedLessonIds.size
    val progress = if (totalLessons > 0) completedCount.toFloat() / totalLessons.toFloat() else 0f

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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Academia HELL TRADE", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "$completedCount de $totalLessons aulas concluídas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        items(state.courses, key = { it.id }) { course ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${course.level} • ${course.access}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(course.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = course.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    course.modules.forEach { module ->
                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        module.lessons.forEach { lesson ->
                            val done = lesson.id in state.preferences.completedLessonIds
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${lesson.title} (${lesson.duration})",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = lesson.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleLessonComplete(lesson.id) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("lesson_toggle_${lesson.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = if (done) "Aula concluída" else "Marcar aula como concluída",
                                            tint = if (done) EmeraldProfit else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CitrineScreen(
    state: HellTradeUiState,
    onSelectAsset: (MarketAsset) -> Unit,
    onSendMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    val suggestions = remember {
        listOf(
            "Qual a leitura macro/micro?",
            "O que pode mover hoje?",
            "Como gerir risco nesse ativo?"
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CitrineCompanionCard(
                    pageLabel = "Central da Citrine",
                    activeAsset = state.selectedAsset,
                    scenario = state.activeScenario,
                    messages = state.citrineMessages,
                    isResponding = state.isCitrineResponding,
                    onSelectAsset = onSelectAsset,
                    onSendMessage = onSendMessage,
                    onOpenFullCitrine = null
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { prompt ->
                        OutlinedButton(
                            onClick = { onSendMessage(prompt) },
                            enabled = !state.isCitrineResponding
                        ) {
                            Text(prompt, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            items(state.citrineMessages, key = { it.id }) { msg ->
                val bgColor = when {
                    msg.isUser -> MaterialTheme.colorScheme.primary
                    msg.isError -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val fgColor = when {
                    msg.isUser -> MaterialTheme.colorScheme.onPrimary
                    msg.isError -> MaterialTheme.colorScheme.onErrorContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = when {
                            msg.isUser -> null
                            msg.isError -> BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                            else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            if (!msg.isUser) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_citrine_avatar),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = fgColor
                            )
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Pergunte à Citrine sobre ${state.selectedAsset.symbol}...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("citrine_full_input")
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendMessage(input)
                            input = ""
                        }
                    },
                    enabled = !state.isCitrineResponding,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("citrine_full_send")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar pergunta",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun WorkspaceCmsScreen(
    state: HellTradeUiState,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onUpdateHeroCopy: (String, String) -> Unit,
    onPublishPost: (title: String, asset: String, timeframe: String, content: String) -> Boolean,
    onDeletePost: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var traderName by remember(state.preferences.localTraderName) {
        mutableStateOf(state.preferences.localTraderName)
    }
    var heroTitle by remember(state.preferences.heroTitle) {
        mutableStateOf(state.preferences.heroTitle)
    }
    var heroSubtitle by remember(state.preferences.heroSubtitle) {
        mutableStateOf(state.preferences.heroSubtitle)
    }
    var newPostTitle by remember { mutableStateOf("") }
    var newPostAsset by remember { mutableStateOf("EUR/USD") }
    var newPostTimeframe by remember { mutableStateOf("H4 / M15") }
    var newPostContent by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Conta Google & Painel CMS", style = MaterialTheme.typography.headlineSmall)
        }

        // Cloud Sync Status & Sign-Out Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = EmeraldProfit
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.preferences.localTraderName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.currentUserEmail ?: "Conta Google conectada",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "Diário, Favoritos, Análises CMS e Citrine IA (Gemini) ativos e sincronizados via Firebase.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onSignOut,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("sign_out_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sair da Conta")
                    }
                }
            }
        }

        // Appearance & Cloud Profile
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Tema Escuro Institucional", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Obsidian #111318 & Ouro #F5C400",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.preferences.darkMode,
                            onCheckedChange = onToggleDarkMode,
                            modifier = Modifier.testTag("theme_dark_switch")
                        )
                    }

                    OutlinedTextField(
                        value = traderName,
                        onValueChange = { traderName = it },
                        label = { Text("Nome no Terminal") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onUpdateProfile(traderName, state.preferences.localWorkspaceRole) },
                        modifier = Modifier.testTag("save_profile_btn")
                    ) {
                        Text("Salvar Perfil")
                    }
                }
            }
        }

        // CMS Hero Texts
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Textos Principais da Home (CMS)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = heroTitle,
                        onValueChange = { heroTitle = it },
                        label = { Text("Título Hero") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = heroSubtitle,
                        onValueChange = { heroSubtitle = it },
                        label = { Text("Subtítulo Hero") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onUpdateHeroCopy(heroTitle, heroSubtitle) },
                        modifier = Modifier.testTag("save_cms_hero_btn")
                    ) {
                        Text("Atualizar Home")
                    }
                }
            }
        }

        // Publish New Analysis
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Publicar Nova Análise", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = newPostTitle,
                        onValueChange = { newPostTitle = it },
                        label = { Text("Título da Análise") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newPostAsset,
                            onValueChange = { newPostAsset = it },
                            label = { Text("Ativo") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newPostTimeframe,
                            onValueChange = { newPostTimeframe = it },
                            label = { Text("Timeframe") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = newPostContent,
                        onValueChange = { newPostContent = it },
                        label = { Text("Conteúdo Estrutural") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (onPublishPost(newPostTitle, newPostAsset, newPostTimeframe, newPostContent)) {
                                newPostTitle = ""
                                newPostContent = ""
                            }
                        },
                        modifier = Modifier.testTag("publish_analysis_btn")
                    ) {
                        Text("Publicar Análise")
                    }
                }
            }
        }

        // Manage existing posts
        items(state.analysisPosts, key = { it.id }) { post ->
            val canDelete = post.id in state.userPostIds
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(post.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${post.asset} • ${post.date}" + if (canDelete) " • Seu CMS" else " • Editorial",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = { onDeletePost(post.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remover análise",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
