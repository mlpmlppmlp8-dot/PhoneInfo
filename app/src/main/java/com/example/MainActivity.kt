package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ShortcutsCatalog
import com.example.model.AppTab
import com.example.model.ShortcutEntry
import com.example.ui.components.PulsingLiveDot
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HardwareLabScreen
import com.example.ui.screens.HardwareScreen
import com.example.ui.screens.SearchOverlayScreen
import com.example.ui.screens.SensorsScreen
import com.example.ui.screens.ShortcutsScreen
import com.example.ui.screens.SystemScreen
import com.example.ui.theme.GeekProbeTheme
import com.example.ui.theme.LocalTelemetryColors
import com.example.viewmodel.DeviceProbeViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: DeviceProbeViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            SideEffect {
                if (state.darkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    )
                }
            }

            GeekProbeTheme(darkTheme = state.darkTheme) {
                GeekProbeRootApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val Destinations = listOf(
    NavDestination(AppTab.DASHBOARD, R.string.nav_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavDestination(AppTab.HARDWARE, R.string.nav_hardware, Icons.Rounded.DeveloperBoard, Icons.Outlined.DeveloperBoard),
    NavDestination(AppTab.SYSTEM, R.string.nav_system, Icons.Rounded.Dns, Icons.Outlined.Dns),
    NavDestination(AppTab.SENSORS, R.string.nav_sensors, Icons.Rounded.Sensors, Icons.Outlined.Sensors),
    NavDestination(AppTab.SHORTCUTS, R.string.nav_shortcuts, Icons.Rounded.RocketLaunch, Icons.Outlined.RocketLaunch)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeekProbeRootApp(viewModel: DeviceProbeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = LocalTelemetryColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.DASHBOARD) }

    fun showToast(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun copySpec(label: String, value: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, "$label: $value"))
        showToast("已复制 $label")
    }

    fun launchShortcut(entry: ShortcutEntry) {
        val result = ShortcutsCatalog.launchShortcut(context, entry)
        result.onSuccess { msg -> showToast(msg) }
            .onFailure { showToast("当前系统 ROM 未开放此入口：${entry.title}") }
    }

    fun exportReport() {
        val report = viewModel.buildFullMarkdownReport()
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("极客探针全机报告", report))
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "极客探针 · ${state.identity.marketingName} 硬件体检报告")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "分享全机硬件体检报告"))
        }.onFailure {
            showToast("完整 Markdown 报告已复制到剪贴板")
        }
    }

    // Full-screen Hardware Self-Test Lab overlay
    if (state.isHardwareLabOpen) {
        HardwareLabScreen(
            onBack = { viewModel.setHardwareLabOpen(false) },
            onShowMessage = ::showToast
        )
        return
    }

    // Full-screen Global Search overlay
    if (state.isSearchOpen) {
        SearchOverlayScreen(
            state = state,
            onQueryChange = viewModel::updateSearchQuery,
            onClose = { viewModel.setSearchOpen(false) },
            onCopySpec = ::copySpec,
            onLaunchShortcut = ::launchShortcut
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.canvasBackground,
                        if (colors.isDark) Color(0xFF0A1020) else Color(0xFFEAF0FA),
                        colors.canvasBackground
                    )
                )
            )
    ) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = colors.cardBackgroundElevated,
                        contentColor = colors.textPrimary
                    )
                }
            },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.canvasBackground.copy(alpha = 0.88f),
                        titleContentColor = colors.textPrimary
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PulsingLiveDot(color = colors.cyan, size = 7.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = state.identity.marketingName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.setSearchOpen(true) },
                            modifier = Modifier.testTag("top_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.action_search),
                                tint = colors.cyan
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.refreshAllSpecs()
                                showToast("已重新采集全机硬件与系统参数")
                            },
                            modifier = Modifier.testTag("top_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = colors.textSecondary
                            )
                        }
                        IconButton(
                            onClick = viewModel::toggleTheme,
                            modifier = Modifier.testTag("top_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = stringResource(R.string.action_toggle_theme),
                                tint = colors.amber
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = colors.cardBackground.copy(alpha = 0.96f),
                        tonalElevation = 0.dp
                    ) {
                        Destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = dest.tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.cyan,
                                    selectedTextColor = colors.cyan,
                                    indicatorColor = colors.cyan.copy(alpha = 0.16f),
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_${dest.tab.route}")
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = colors.cardBackground.copy(alpha = 0.92f),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest.tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.cyan,
                                    selectedTextColor = colors.cyan,
                                    indicatorColor = colors.cyan.copy(alpha = 0.16f),
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (state.isLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = colors.cyan, strokeWidth = 3.dp)
                                Spacer(modifier = Modifier.size(12.dp))
                                Text("正在深度探测硬件参数...", color = colors.textSecondary)
                            }
                        }
                    } else {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tab_content",
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 860.dp)
                        ) { tab ->
                            when (tab) {
                                AppTab.DASHBOARD -> DashboardScreen(
                                    state = state,
                                    onNavigateTab = { currentTab = it },
                                    onLaunchShortcut = ::launchShortcut,
                                    onOpenHardwareLab = { viewModel.setHardwareLabOpen(true) },
                                    onExportReport = ::exportReport
                                )
                                AppTab.HARDWARE -> HardwareScreen(
                                    state = state,
                                    onCopySpec = ::copySpec
                                )
                                AppTab.SYSTEM -> SystemScreen(
                                    state = state,
                                    onCopySpec = ::copySpec
                                )
                                AppTab.SENSORS -> SensorsScreen(
                                    state = state,
                                    onSelectSensor = viewModel::selectSensor
                                )
                                AppTab.SHORTCUTS -> ShortcutsScreen(
                                    state = state,
                                    onLaunchShortcut = ::launchShortcut,
                                    onOpenHardwareLab = { viewModel.setHardwareLabOpen(true) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
