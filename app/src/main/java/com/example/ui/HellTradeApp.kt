package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.ai.FirebaseAiRepository
import com.example.data.firebase.FirestoreWorkspaceRepository
import com.example.data.remote.MarketRepository
import com.example.ui.components.LiveTickerStrip
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.AssetDetailScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.ChartsScreen
import com.example.ui.screens.CitrineScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.MarketsScreen
import com.example.ui.screens.NewsCalendarScreen
import com.example.ui.screens.WorkspaceCmsScreen
import com.example.ui.screens.signOutWithCleanup
import com.example.ui.theme.HellTradeTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

object HellTradeRoutes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val MARKETS = "markets"
    const val JOURNAL = "journal"
    const val CITRINE = "citrine"
    const val CHARTS = "charts"
    const val ASSET_DETAIL = "asset_detail"
    const val NEWS = "news"
    const val ANALYSIS = "analysis"
    const val ACADEMY = "academy"
    const val CALCULATORS = "calculators"
    const val WORKSPACE = "workspace"
}

private data class PrimaryNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private data class DrawerMenuItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun HellTradeRoot(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        HellTradeTheme(darkTheme = true) {
            AuthScreen(onAuthSuccess = {})
        }
    } else {
        val context = LocalContext.current
        val credentialManager = remember(context) { CredentialManager.create(context) }
        val scope = rememberCoroutineScope()

        key(user.uid) {
            val viewModel: HellTradeViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        HellTradeViewModel(
                            currentUserId = user.uid,
                            currentUserEmail = user.email,
                            initialDisplayName = user.displayName ?: "Trader",
                            firestoreRepo = FirestoreWorkspaceRepository(db),
                            marketRepository = MarketRepository(),
                            aiRepository = FirebaseAiRepository()
                        )
                    }
                }
            )
            HellTradeApp(
                viewModel = viewModel,
                onSignOut = {
                    signOutWithCleanup(
                        credentialManager = credentialManager,
                        scope = scope
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HellTradeApp(
    viewModel: HellTradeViewModel,
    onSignOut: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: HellTradeRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val primaryNavItems = remember {
        listOf(
            PrimaryNavItem(HellTradeRoutes.HOME, "Início", Icons.Filled.Home, Icons.Outlined.Home),
            PrimaryNavItem(HellTradeRoutes.FAVORITES, "Favoritos", Icons.Filled.Star, Icons.Outlined.StarBorder),
            PrimaryNavItem(HellTradeRoutes.MARKETS, "Mercados", Icons.AutoMirrored.Filled.ShowChart, Icons.Outlined.ShowChart),
            PrimaryNavItem(HellTradeRoutes.JOURNAL, "Diário", Icons.Filled.Book, Icons.Outlined.Book),
            PrimaryNavItem(HellTradeRoutes.CITRINE, "Citrine", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
        )
    }

    val allMenuItems = remember {
        listOf(
            DrawerMenuItem(HellTradeRoutes.HOME, "Início", Icons.Filled.Home),
            DrawerMenuItem(HellTradeRoutes.FAVORITES, "Ativos Favoritos", Icons.Filled.Star),
            DrawerMenuItem(HellTradeRoutes.MARKETS, "Mercados", Icons.AutoMirrored.Filled.ShowChart),
            DrawerMenuItem(HellTradeRoutes.CHARTS, "Terminal de Gráficos", Icons.Filled.CandlestickChart),
            DrawerMenuItem(HellTradeRoutes.NEWS, "Notícias & Calendário", Icons.Filled.Event),
            DrawerMenuItem(HellTradeRoutes.ANALYSIS, "Análises", Icons.Filled.Article),
            DrawerMenuItem(HellTradeRoutes.ACADEMY, "Academia", Icons.Filled.School),
            DrawerMenuItem(HellTradeRoutes.JOURNAL, "Diário de Trading", Icons.Filled.Book),
            DrawerMenuItem(HellTradeRoutes.CALCULATORS, "Calculadoras", Icons.Filled.Calculate),
            DrawerMenuItem(HellTradeRoutes.CITRINE, "Citrine IA", Icons.Filled.AutoAwesome),
            DrawerMenuItem(HellTradeRoutes.WORKSPACE, "Conta & Painel CMS", Icons.Filled.Settings)
        )
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    HellTradeTheme(darkTheme = state.preferences.darkMode) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "HT",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text("HELL TRADE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = state.preferences.localTraderName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!state.currentUserEmail.isNullOrBlank()) {
                                    Text(
                                        text = state.currentUserEmail!!,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        allMenuItems.forEach { item ->
                            NavigationDrawerItem(
                                label = { Text(item.label) },
                                selected = currentRoute == item.route,
                                icon = { Icon(item.icon, contentDescription = null) },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navigateTopLevel(item.route)
                                },
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 2.dp)
                                    .testTag("drawer_item_${item.route}")
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        NavigationDrawerItem(
                            label = { Text("Sair da Conta", color = MaterialTheme.colorScheme.error) },
                            selected = false,
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                scope.launch { drawerState.close() }
                                onSignOut()
                            },
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("drawer_item_sign_out")
                        )
                    }
                }
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpanded = maxWidth >= 840.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        Column {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    titleContentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("topbar_menu_btn")
                                    ) {
                                        Icon(Icons.Default.Menu, contentDescription = "Abrir menu de módulos")
                                    }
                                },
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Text(
                                                text = "HT",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = "HELL TRADE",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = { viewModel.toggleDarkMode(!state.preferences.darkMode) },
                                        modifier = Modifier.testTag("topbar_theme_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (state.preferences.darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                            contentDescription = "Alternar tema claro/escuro"
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier
                                            .padding(end = 10.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { navigateTopLevel(HellTradeRoutes.WORKSPACE) }
                                            .testTag("topbar_workspace_pill")
                                    ) {
                                        Text(
                                            text = "CMS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            )
                            LiveTickerStrip(
                                selectedAsset = state.selectedAsset,
                                liveQuotes = state.liveQuotes,
                                onSelectAsset = { asset ->
                                    viewModel.selectAsset(asset)
                                    navController.navigate(HellTradeRoutes.ASSET_DETAIL)
                                }
                            )
                            if (!state.cloudErrorMessage.isNullOrBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Erro na sincronização Firebase: ${state.cloudErrorMessage}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    },
                    bottomBar = {
                        if (!isExpanded) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                primaryNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label, maxLines = 1) },
                                        modifier = Modifier.testTag("bottom_nav_${item.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isExpanded) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                Spacer(modifier = Modifier.padding(top = 8.dp))
                                primaryNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag("rail_nav_${item.route}")
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = HellTradeRoutes.HOME,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(HellTradeRoutes.HOME) {
                                HomeScreen(
                                    state = state,
                                    onSelectAsset = viewModel::selectAsset,
                                    onSelectInterval = viewModel::selectChartInterval,
                                    onOpenFavorites = { navigateTopLevel(HellTradeRoutes.FAVORITES) },
                                    onOpenCharts = { navigateTopLevel(HellTradeRoutes.CHARTS) },
                                    onOpenAssetDetail = { asset ->
                                        viewModel.selectAsset(asset)
                                        navController.navigate(HellTradeRoutes.ASSET_DETAIL)
                                    },
                                    onOpenCitrine = { navigateTopLevel(HellTradeRoutes.CITRINE) },
                                    onNavigateRoute = { route -> navigateTopLevel(route) },
                                    onSendCitrineMessage = { msg -> viewModel.sendCitrineMessage(msg, "Início") }
                                )
                            }

                            composable(HellTradeRoutes.FAVORITES) {
                                FavoritesScreen(
                                    state = state,
                                    onSelectAsset = viewModel::selectAsset,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onOpenAssetDetail = { asset ->
                                        viewModel.selectAsset(asset)
                                        navController.navigate(HellTradeRoutes.ASSET_DETAIL)
                                    },
                                    onOpenCitrine = { navigateTopLevel(HellTradeRoutes.CITRINE) },
                                    onSendCitrineMessage = { msg -> viewModel.sendCitrineMessage(msg, "Favoritos") }
                                )
                            }

                            composable(HellTradeRoutes.MARKETS) {
                                MarketsScreen(
                                    state = state,
                                    onRefreshQuotes = viewModel::refreshQuotes,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onOpenAssetDetail = { asset ->
                                        viewModel.selectAsset(asset)
                                        navController.navigate(HellTradeRoutes.ASSET_DETAIL)
                                    }
                                )
                            }

                            composable(HellTradeRoutes.ASSET_DETAIL) {
                                AssetDetailScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onSelectAsset = viewModel::selectAsset,
                                    onSelectInterval = viewModel::selectChartInterval,
                                    onOpenCitrine = { navigateTopLevel(HellTradeRoutes.CITRINE) },
                                    onSendCitrineMessage = { msg ->
                                        viewModel.sendCitrineMessage(msg, state.selectedAsset.symbol)
                                    }
                                )
                            }

                            composable(HellTradeRoutes.CHARTS) {
                                ChartsScreen(
                                    state = state,
                                    onSelectAsset = viewModel::selectAsset,
                                    onSelectInterval = viewModel::selectChartInterval
                                )
                            }

                            composable(HellTradeRoutes.NEWS) {
                                NewsCalendarScreen(state = state)
                            }

                            composable(HellTradeRoutes.ANALYSIS) {
                                AnalysisScreen(
                                    state = state,
                                    onToggleBookmark = viewModel::toggleBookmark
                                )
                            }

                            composable(HellTradeRoutes.ACADEMY) {
                                AcademyScreen(
                                    state = state,
                                    onToggleLessonComplete = viewModel::toggleLessonComplete
                                )
                            }

                            composable(HellTradeRoutes.JOURNAL) {
                                JournalScreen(
                                    state = state,
                                    onAddTrade = viewModel::addTrade,
                                    onDeleteTrade = viewModel::deleteTrade
                                )
                            }

                            composable(HellTradeRoutes.CALCULATORS) {
                                CalculatorsScreen(
                                    state = state,
                                    onUpdateCalculator = viewModel::updateCalculator
                                )
                            }

                            composable(HellTradeRoutes.CITRINE) {
                                CitrineScreen(
                                    state = state,
                                    onSelectAsset = viewModel::selectAsset,
                                    onSendMessage = { msg -> viewModel.sendCitrineMessage(msg, "Central Citrine") }
                                )
                            }

                            composable(HellTradeRoutes.WORKSPACE) {
                                WorkspaceCmsScreen(
                                    state = state,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onUpdateProfile = viewModel::updateLocalProfile,
                                    onUpdateHeroCopy = viewModel::updateHeroCopy,
                                    onPublishPost = viewModel::publishAnalysisPost,
                                    onDeletePost = viewModel::deleteAnalysisPost,
                                    onSignOut = onSignOut
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
