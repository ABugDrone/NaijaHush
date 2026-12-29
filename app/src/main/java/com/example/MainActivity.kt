package com.example

import android.app.role.RoleManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.RuleType
import com.example.ui.MainViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CommunitySplashScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.ShieldScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.UnknownCallerLogScreen
import com.example.ui.theme.NaijaHushTheme
import kotlinx.coroutines.launch

private enum class SplashStage {
    BRAND,
    COMMUNITY,
    DONE
}

enum class AppDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    SHIELD(R.string.nav_shield, Icons.Filled.Shield, Icons.Outlined.Shield, "nav_shield"),
    RULES(R.string.nav_rules, Icons.Filled.Rule, Icons.Outlined.Rule, "nav_rules"),
    UNKNOWN(R.string.nav_unknown, Icons.Filled.VisibilityOff, Icons.Outlined.VisibilityOff, "nav_unknown"),
    ABOUT(R.string.nav_about, Icons.Filled.Info, Icons.Outlined.Info, "nav_about")
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        val app = application as NaijaHushApp
        MainViewModel.Factory(app.repository, app.unknownCallerLogRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NaijaHushTheme {
                NaijaHushRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun NaijaHushRoot(viewModel: MainViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var splashStage by rememberSaveable { mutableStateOf(SplashStage.BRAND) }
    var currentTab by rememberSaveable { mutableStateOf(AppDestination.SHIELD) }

    fun refreshRoleState() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            val available = roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true
            val held = roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
            viewModel.updateRoleState(isSupported = available, isHeld = held)
        } else {
            viewModel.updateRoleState(isSupported = false, isHeld = false)
        }
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        refreshRoleState()
    }

    DisposableEffect(lifecycleOwner) {
        refreshRoleState()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshRoleState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (splashStage != SplashStage.DONE) {
        AnimatedContent(
            targetState = splashStage,
            transitionSpec = {
                fadeIn(tween(450)) togetherWith fadeOut(tween(450))
            },
            label = "splash_stage_transition"
        ) { stage ->
            when (stage) {
                SplashStage.BRAND -> SplashScreen(
                    onFinished = { splashStage = SplashStage.COMMUNITY }
                )
                SplashStage.COMMUNITY -> CommunitySplashScreen(
                    onFinished = { splashStage = SplashStage.DONE }
                )
                SplashStage.DONE -> Box(modifier = Modifier.fillMaxSize())
            }
        }
        return
    }

    if (currentTab != AppDestination.SHIELD) {
        BackHandler { currentTab = AppDestination.SHIELD }
    }

    val launchRoleRequest: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                if (roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                    val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                    runCatching { context.startActivity(intent) }
                } else {
                    roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
                }
            }
        }
    }

    val copyPrefixes: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("NaijaHush Rules", viewModel.formatPrefixClipboard()))
        coroutineScope.launch {
            snackbarHostState.showSnackbar(context.getString(R.string.msg_copied))
        }
    }

    val shareList: () -> Unit = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "NaijaHush Offline Blocklist")
            putExtra(Intent.EXTRA_TEXT, viewModel.formatShareableList())
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.btn_share_rules)))
        }
    }

    val openWebsite: () -> Unit = {
        val url = context.getString(R.string.company_website)
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        val launched = runCatching { context.startActivity(browserIntent) }.isSuccess
        if (!launched) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.msg_cannot_open_browser))
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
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
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_transition"
                    ) { tab ->
                        when (tab) {
                            AppDestination.SHIELD -> ShieldScreen(
                                uiState = uiState,
                                onRequestScreeningRole = launchRoleRequest,
                                onToggleRule = viewModel::toggleRule,
                                onOpenRulesTab = { currentTab = AppDestination.RULES },
                                onCopyPrefixes = copyPrefixes,
                                onShareList = shareList
                            )

                            AppDestination.RULES -> RulesScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onFilterChange = viewModel::selectFilter,
                                onToggleRule = viewModel::toggleRule,
                                onAddRule = viewModel::addRule,
                                onUpdateRule = viewModel::updateRule,
                                onDeleteRule = viewModel::deleteRule,
                                onRestoreDefaults = viewModel::restoreDefaults,
                                onTestNumber = viewModel::testNumber
                            )

                            AppDestination.UNKNOWN -> UnknownCallerLogScreen(
                                logs = uiState.unknownCallerLogs,
                                onBlockRevealedNumber = { number, name ->
                                    viewModel.addRule(
                                        pattern = number,
                                        ruleType = RuleType.EXACT,
                                        label = name ?: "Unknown caller",
                                        onError = { err -> viewModel.notifyMessage(err) }
                                    )
                                },
                                onDeleteLog = viewModel::deleteUnknownLog,
                                onClearAll = viewModel::clearUnknownLogs
                            )

                            AppDestination.ABOUT -> AboutScreen(
                                onOpenWebsite = openWebsite
                            )
                        }
                    }
                }
            }
        }
    }
}
