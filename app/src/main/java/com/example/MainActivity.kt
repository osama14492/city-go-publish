package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutFromFirebase
import com.example.data.FirestoreRepository
import com.example.data.PublishStorage
import com.example.firebase.configureAppCheck
import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.ui.components.CityGoHeader
import com.example.ui.components.PublishQueueSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CityGoBorderTeal
import com.example.ui.theme.CityGoCardTeal
import com.example.ui.theme.CityGoDeepTeal
import com.example.ui.theme.CityGoGold
import com.example.ui.theme.CityGoLagoonTeal
import com.example.ui.theme.CityGoMintMuted
import com.example.ui.theme.CityGoMintWhite
import com.example.ui.theme.CityGoPublishTheme
import com.example.viewmodel.MainTab
import com.example.viewmodel.PublishViewModel
import com.example.viewmodel.UiFeedbackEvent
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#071A1F")),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#0C272E")),
        )

        setContent {
            CityGoPublishTheme {
                AppNavigationRoot()
            }
        }
    }
}

@Composable
private fun AppNavigationRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var authLanguage by remember { mutableStateOf(AppLanguage.AR) }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            language = authLanguage,
            onToggleLanguage = {
                authLanguage = if (authLanguage == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
            },
            onAuthSuccess = {
                // AuthStateListener drives navigation cleanly
            },
        )
    } else {
        key(user.uid) {
            AuthenticatedCityGoApp(
                currentUserId = user.uid,
                userDisplayName = user.displayName,
                userEmail = user.email,
            )
        }
    }
}

@Composable
private fun AuthenticatedCityGoApp(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
) {
    val viewModel: PublishViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PublishViewModel(
                    appContext = app.applicationContext,
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail,
                    storage = PublishStorage(app.applicationContext),
                    firestoreRepository = FirestoreRepository(db),
                )
            }
        },
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.language) { stringsFor(uiState.language) }
    val layoutDirection = if (uiState.language == AppLanguage.AR) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiFeedbackEvent.ShowMessage -> {
                    Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(event.text)
                }
            }
        }
    }

    BackHandler(enabled = uiState.currentTab != MainTab.CREATE && !uiState.isQueueOpen) {
        viewModel.selectTab(MainTab.CREATE)
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CityGoDeepTeal,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CityGoLagoonTeal,
                        contentColor = CityGoMintWhite,
                        actionColor = CityGoGold,
                    )
                }
            },
            topBar = {
                CityGoHeader(
                    tagline = strings.tagline,
                    language = uiState.language,
                    onToggleLanguage = viewModel::toggleLanguage,
                )
            },
            bottomBar = {
                Column {
                    HorizontalDivider(color = CityGoBorderTeal, thickness = 1.dp)
                    NavigationBar(
                        containerColor = CityGoCardTeal,
                        contentColor = CityGoMintWhite,
                    ) {
                        NavigationBarItem(
                            selected = uiState.currentTab == MainTab.CREATE,
                            onClick = { viewModel.selectTab(MainTab.CREATE) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.currentTab == MainTab.CREATE) {
                                        Icons.Rounded.EditNote
                                    } else {
                                        Icons.Outlined.EditNote
                                    },
                                    contentDescription = strings.tabCreate,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            label = { Text(strings.tabCreate) },
                            colors = navBarItemColors(),
                            modifier = Modifier.testTag("nav_create_tab"),
                        )

                        NavigationBarItem(
                            selected = uiState.currentTab == MainTab.HISTORY,
                            onClick = { viewModel.selectTab(MainTab.HISTORY) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.currentTab == MainTab.HISTORY) {
                                        Icons.Rounded.History
                                    } else {
                                        Icons.Outlined.History
                                    },
                                    contentDescription = strings.tabHistory,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            label = { Text(strings.tabHistory) },
                            colors = navBarItemColors(),
                            modifier = Modifier.testTag("nav_history_tab"),
                        )

                        NavigationBarItem(
                            selected = uiState.currentTab == MainTab.SETTINGS,
                            onClick = { viewModel.selectTab(MainTab.SETTINGS) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.currentTab == MainTab.SETTINGS) {
                                        Icons.Rounded.Settings
                                    } else {
                                        Icons.Outlined.Settings
                                    },
                                    contentDescription = strings.tabSettings,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            label = { Text(strings.tabSettings) },
                            colors = navBarItemColors(),
                            modifier = Modifier.testTag("nav_settings_tab"),
                        )
                    }
                }
            },
        ) { innerPadding ->
            when (uiState.currentTab) {
                MainTab.CREATE -> CreateScreen(
                    uiState = uiState,
                    strings = strings,
                    onMediaPicked = viewModel::onMediaPicked,
                    onRemoveMedia = viewModel::removeMedia,
                    onSelectPreset = viewModel::selectPreset,
                    onMasterCaptionChange = viewModel::updateMasterCaption,
                    onAppendPresetFooter = viewModel::appendPresetFooter,
                    onGenerateAiCaptions = viewModel::generateTailoredCaptions,
                    onApplySmartTemplates = viewModel::applySmartTemplates,
                    onTogglePlatform = viewModel::togglePlatform,
                    onSelectAllPlatforms = viewModel::selectAllPlatforms,
                    onClearAllPlatforms = viewModel::clearAllPlatforms,
                    onUpdatePlatformCaption = viewModel::updatePlatformCaption,
                    onCopyOnly = viewModel::copyOnly,
                    onCopyAndShare = viewModel::copyAndShare,
                    onStartQueue = viewModel::startSequentialQueue,
                    onSaveDraft = viewModel::saveCurrentAsDraft,
                    modifier = Modifier.padding(innerPadding),
                )

                MainTab.HISTORY -> HistoryScreen(
                    history = uiState.history,
                    presets = uiState.presets,
                    language = uiState.language,
                    strings = strings,
                    onReuseDraft = viewModel::reuseDraft,
                    onDeleteEntry = viewModel::deleteHistoryEntry,
                    modifier = Modifier.padding(innerPadding),
                )

                MainTab.SETTINGS -> SettingsScreen(
                    language = uiState.language,
                    presets = uiState.presets,
                    userDisplayName = uiState.userDisplayName,
                    userEmail = uiState.userEmail,
                    isCloudSynced = uiState.isCloudSynced,
                    cloudSyncError = uiState.cloudSyncError,
                    strings = strings,
                    onSelectLanguage = viewModel::setLanguage,
                    onSavePresets = viewModel::saveUpdatedPresets,
                    onResetPresets = viewModel::resetDefaultPresets,
                    onSignOut = {
                        signOutFromFirebase(
                            credentialManager = credentialManager,
                            scope = scope,
                        )
                    },
                    modifier = Modifier.padding(innerPadding),
                )
            }

            if (uiState.isQueueOpen && uiState.queueOrder.isNotEmpty()) {
                PublishQueueSheet(
                    language = uiState.language,
                    queueOrder = uiState.queueOrder,
                    queueIndex = uiState.queueIndex,
                    queueStatuses = uiState.queueStatuses,
                    effectiveCaptionProvider = viewModel::effectiveCaptionFor,
                    strings = strings,
                    onCopyAndOpenShare = viewModel::queueCopyAndShareCurrent,
                    onMarkDoneAndNext = viewModel::queueMarkDoneAndNext,
                    onDismiss = viewModel::closeQueue,
                )
            }
        }
    }
}

@Composable
private fun navBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = CityGoGold,
    selectedTextColor = CityGoGold,
    indicatorColor = CityGoLagoonTeal,
    unselectedIconColor = CityGoMintMuted,
    unselectedTextColor = CityGoMintMuted,
)
