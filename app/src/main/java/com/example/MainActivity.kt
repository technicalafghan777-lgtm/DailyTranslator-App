package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.data.audio.SpeechState
import com.example.data.local.ThemeMode
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguagePickerScreen
import com.example.ui.screens.OfflinePacksScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DailyTranslatorTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.SpeakerSide
import com.example.ui.viewmodel.TranslatorViewModel

private data class NavTab(
    val screen: AppScreen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    NavTab(AppScreen.HOME, "Translate", Icons.Rounded.Translate, Icons.Outlined.Translate, "nav_home"),
    NavTab(AppScreen.CONVERSATION, "Live Chat", Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_conversation"),
    NavTab(AppScreen.HISTORY, "History", Icons.Rounded.History, Icons.Outlined.History, "nav_history"),
    NavTab(AppScreen.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val vm: TranslatorViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            DailyTranslatorTheme(darkTheme = darkTheme) {
                DailyTranslatorApp(vm = vm)
            }
        }
    }
}

@Composable
private fun DailyTranslatorApp(vm: TranslatorViewModel) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
    val inputText by vm.inputText.collectAsStateWithLifecycle()
    val translationState by vm.translationState.collectAsStateWithLifecycle()
    val conversation by vm.conversation.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val downloadedPacks by vm.downloadedPacks.collectAsStateWithLifecycle()
    val activePackDownloads by vm.activePackDownloads.collectAsStateWithLifecycle()
    val speechState by vm.speechState.collectAsStateWithLifecycle()
    val rmsAmplitude by vm.rmsAmplitude.collectAsStateWithLifecycle()
    val speakingItemId by vm.speakingItemId.collectAsStateWithLifecycle()
    val isOnline by vm.isOnline.collectAsStateWithLifecycle()
    val snackbarMsg by vm.snackbarMessage.collectAsStateWithLifecycle()
    val historyFilter by vm.historyFilter.collectAsStateWithLifecycle()
    val historyQuery by vm.historyQuery.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var localToast by remember { mutableStateOf<String?>(null) }
    var pendingMicAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingMicAction?.invoke()
        } else {
            localToast = "Microphone permission is required for voice translation."
            vm.clearSpeechError()
        }
        pendingMicAction = null
    }

    fun requestMicAndRun(action: () -> Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            action()
        } else {
            pendingMicAction = action
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(snackbarMsg) {
        val msg = snackbarMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    LaunchedEffect(localToast) {
        val msg = localToast
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            localToast = null
        }
    }

    val showChrome = currentScreen in setOf(
        AppScreen.HOME,
        AppScreen.CONVERSATION,
        AppScreen.HISTORY,
        AppScreen.SETTINGS
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentScreen == tab.screen
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.navigateTo(tab.screen) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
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
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentScreen == tab.screen
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.navigateTo(tab.screen) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("${tab.testTag}_rail")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "screen_switch"
                    ) { screen ->
                        when (screen) {
                            AppScreen.HOME -> HomeScreen(
                                settings = settings,
                                inputText = inputText,
                                translationState = translationState,
                                speechState = speechState,
                                rmsAmplitude = rmsAmplitude,
                                speakingItemId = speakingItemId,
                                isOnline = isOnline,
                                downloadedPacksCount = downloadedPacks.size,
                                onInputChange = vm::updateInputText,
                                onClearInput = vm::clearInput,
                                onTranslateClick = { vm.translateCurrent() },
                                onTranslateOfflineClick = { vm.translateCurrent(forceOffline = true) },
                                onVoiceMicClick = {
                                    val listening = (speechState is SpeechState.Listening && (speechState as SpeechState.Listening).targetTag == "home") ||
                                        (speechState is SpeechState.Partial && (speechState as SpeechState.Partial).targetTag == "home")
                                    if (listening) {
                                        vm.stopListening()
                                    } else {
                                        requestMicAndRun { vm.startHomeVoiceInput() }
                                    }
                                },
                                onSourceLangClick = { vm.navigateTo(AppScreen.LANGUAGE_PICKER_SOURCE) },
                                onTargetLangClick = { vm.navigateTo(AppScreen.LANGUAGE_PICKER_TARGET) },
                                onSwapLanguages = vm::swapLanguages,
                                onSpeakClick = vm::speakText,
                                onToggleFavorite = vm::toggleResultFavorite,
                                onOpenConversation = { vm.navigateTo(AppScreen.CONVERSATION) },
                                onOpenOfflinePacks = { vm.navigateTo(AppScreen.OFFLINE_PACKS) },
                                onOpenPremium = { vm.navigateTo(AppScreen.PREMIUM) },
                                onToggleVoiceGender = vm::setVoiceGender,
                                onDismissSpeechError = vm::clearSpeechError,
                                onNotify = { localToast = it }
                            )

                            AppScreen.CONVERSATION -> ConversationScreen(
                                settings = settings,
                                messages = conversation,
                                speechState = speechState,
                                rmsAmplitude = rmsAmplitude,
                                speakingItemId = speakingItemId,
                                onBack = { vm.navigateBack() },
                                onSourceLangClick = { vm.navigateTo(AppScreen.LANGUAGE_PICKER_SOURCE) },
                                onTargetLangClick = { vm.navigateTo(AppScreen.LANGUAGE_PICKER_TARGET) },
                                onSwapLanguages = vm::swapLanguages,
                                onMicClick = { side ->
                                    val tag = if (side == SpeakerSide.A) "conv_a" else "conv_b"
                                    val listening = (speechState is SpeechState.Listening && (speechState as SpeechState.Listening).targetTag == tag) ||
                                        (speechState is SpeechState.Partial && (speechState as SpeechState.Partial).targetTag == tag)
                                    if (listening) {
                                        vm.stopListening()
                                    } else {
                                        requestMicAndRun { vm.startConversationVoiceInput(side) }
                                    }
                                },
                                onSendTypedTurn = vm::sendConversationTurn,
                                onSpeakClick = vm::speakText,
                                onClearConversation = vm::clearConversation,
                                onNotify = { localToast = it }
                            )

                            AppScreen.HISTORY -> HistoryScreen(
                                settings = settings,
                                history = history,
                                activeFilter = historyFilter,
                                searchQuery = historyQuery,
                                speakingItemId = speakingItemId,
                                onBack = { vm.navigateBack() },
                                onFilterChange = vm::setHistoryFilter,
                                onSearchQueryChange = vm::setHistoryQuery,
                                onItemClick = vm::openHistoryInHome,
                                onToggleFavorite = vm::toggleHistoryFavorite,
                                onDeleteItem = vm::deleteHistoryItem,
                                onClearAll = vm::clearAllHistory,
                                onSpeakClick = vm::speakText,
                                onNotify = { localToast = it }
                            )

                            AppScreen.SETTINGS -> SettingsScreen(
                                settings = settings,
                                downloadedPacksCount = downloadedPacks.size,
                                onBack = { vm.navigateBack() },
                                onThemeModeChange = vm::setThemeMode,
                                onVoiceGenderChange = vm::setVoiceGender,
                                onPreviewVoice = vm::previewVoice,
                                onSpeechRateChange = vm::setSpeechRate,
                                onAutoSpeakChange = vm::setAutoSpeak,
                                onOfflineOnlyChange = vm::setOfflineModeOnly,
                                onOpenOfflinePacks = { vm.navigateTo(AppScreen.OFFLINE_PACKS) },
                                onOpenPremium = { vm.navigateTo(AppScreen.PREMIUM) },
                                onOpenLanguages = { vm.navigateTo(AppScreen.LANGUAGE_PICKER_TARGET) },
                                onClearHistory = vm::clearAllHistory
                            )

                            AppScreen.LANGUAGE_PICKER_SOURCE -> LanguagePickerScreen(
                                isSource = true,
                                settings = settings,
                                downloadedPacks = downloadedPacks,
                                onSelect = { code -> vm.selectLanguage(true, code) },
                                onBack = { vm.navigateBack() }
                            )

                            AppScreen.LANGUAGE_PICKER_TARGET -> LanguagePickerScreen(
                                isSource = false,
                                settings = settings,
                                downloadedPacks = downloadedPacks,
                                onSelect = { code -> vm.selectLanguage(false, code) },
                                onBack = { vm.navigateBack() }
                            )

                            AppScreen.OFFLINE_PACKS -> OfflinePacksScreen(
                                settings = settings,
                                downloadedPacks = downloadedPacks,
                                activeDownloads = activePackDownloads,
                                onDownload = vm::downloadOfflinePack,
                                onRemove = vm::removeOfflinePack,
                                onBack = { vm.navigateBack() }
                            )

                            AppScreen.PREMIUM -> PremiumScreen(
                                settings = settings,
                                onSelectPlan = vm::selectPlan,
                                onActivatePreview = vm::setPremiumPreview,
                                onBack = { vm.navigateBack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
