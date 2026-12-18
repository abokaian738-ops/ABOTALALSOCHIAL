package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.auth.sendPasswordResetEmail
import com.example.auth.signOutFromApp
import com.example.data.model.PostItem
import com.example.data.model.SiteSettings
import com.example.data.model.UserPrivate
import com.example.data.repository.AdminRepository
import com.example.data.repository.AuthAndUserRepository
import com.example.data.repository.CommerceAndMessagingRepository
import com.example.data.repository.FeedAndCommunityRepository
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedAndProBadges
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.extractYoutubeVideoId
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.screens.AccountDataExportScreen
import com.example.ui.screens.AdminManageUserScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommentsScreen
import com.example.ui.screens.CommerceHubScreen
import com.example.ui.screens.CreateCampaignScreen
import com.example.ui.screens.CreateCommunityScreen
import com.example.ui.screens.CreateHubItemScreen
import com.example.ui.screens.CreateMonetizationPlanScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.CreateProductScreen
import com.example.ui.screens.CreateStoryScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.GateNoticeScreen
import com.example.ui.screens.HubModuleScreen
import com.example.ui.screens.ImageViewerScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.ProductCheckoutScreen
import com.example.ui.screens.ProfileAndSettingsScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.ReportTargetScreen
import com.example.ui.screens.SendMeritScreen
import com.example.ui.screens.StoryViewerScreen
import com.example.ui.screens.VerificationRequestScreen
import com.example.ui.screens.VideoViewerScreen
import com.example.ui.screens.WalletTransferScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.AbotalalSocialTheme
import com.example.ui.theme.BrandBlue
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AuthAndMainViewModel
import com.example.ui.viewmodel.SocialModulesViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable object FeedRoute
@Serializable data class ReelsRoute(val initialPostId: String? = null)
@Serializable object ExploreRoute
@Serializable object MessagesRoute
@Serializable object NotificationsRoute
@Serializable data class ProfileRoute(val userId: String? = null, val initialTab: Int = 0)
@Serializable data class HubRoute(val kind: String)
@Serializable data class CommerceRoute(val tab: String)
@Serializable object AdminRoute

// Full-Screen Service, Creation & Viewer Routes (zero Dialog popups)
@Serializable data class CreatePostRoute(val mode: String = "text")
@Serializable object CreateStoryRoute
@Serializable data class StoryViewerRoute(val startIndex: Int = 0)
@Serializable data class CommentsRoute(val postId: String)
@Serializable object SendMeritRoute
@Serializable data class ReportTargetRoute(val targetType: String, val targetId: String, val targetLabel: String)
@Serializable data class VideoViewerRoute(val postId: String)
@Serializable data class ImageViewerRoute(val postId: String)
@Serializable object CreateCampaignRoute
@Serializable object CreateProductRoute
@Serializable data class ProductCheckoutRoute(val productId: String)
@Serializable object WalletTransferRoute
@Serializable object WithdrawRoute
@Serializable object CreateMonetizationPlanRoute
@Serializable object CreateCommunityRoute
@Serializable data class CreateHubItemRoute(val kind: String)
@Serializable object EditProfileRoute
@Serializable object VerificationRequestRoute
@Serializable object DataExportRoute
@Serializable data class AdminManageUserRoute(val userId: String)

private data class TopLevelDestination(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AbotalalSocialApp
        setContent {
            val nightMode by app.preferencesRepository.nightMode.collectAsStateWithLifecycle(initialValue = false)
            val language by app.preferencesRepository.language.collectAsStateWithLifecycle(initialValue = "ar")
            val customFontPath by app.preferencesRepository.customFontPath.collectAsStateWithLifecycle(initialValue = "")
            val scope = rememberCoroutineScope()
            val strings = remember(language) { stringsForLanguage(language) }
            val layoutDirection = if (strings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalStrings provides strings,
                LocalLayoutDirection provides layoutDirection
            ) {
                AbotalalRoot(
                    app = app,
                    nightMode = nightMode,
                    language = language,
                    customFontPath = customFontPath,
                    onToggleNightMode = { scope.launch { app.preferencesRepository.setNightMode(!nightMode) } },
                    onChangeLanguage = { code -> scope.launch { app.preferencesRepository.setLanguage(code) } }
                )
            }
        }
    }
}

@Composable
private fun AbotalalRoot(
    app: AbotalalSocialApp,
    nightMode: Boolean,
    language: String,
    customFontPath: String,
    onToggleNightMode: () -> Unit,
    onChangeLanguage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val credentialManager = remember { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    var currentFirebaseUser by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
    var authLoading by remember { mutableStateOf(currentFirebaseUser == null) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentFirebaseUser = auth.currentUser
            if (auth.currentUser != null) {
                authLoading = false
                authError = null
            }
        }
        FirebaseAuth.getInstance().addAuthStateListener(listener)
        onDispose { FirebaseAuth.getInstance().removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentFirebaseUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentFirebaseUser = FirebaseAuth.getInstance().currentUser
                    authLoading = false
                },
                onUnauthenticated = { authLoading = false },
                scope = scope
            )
        }
    }

    fun launchGoogleAuth() {
        authLoading = true
        authError = null
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                currentFirebaseUser = FirebaseAuth.getInstance().currentUser
                authLoading = false
            },
            onAuthError = { msg ->
                authError = msg
                authLoading = false
            },
            scope = scope,
            onAuthCancelled = { authLoading = false }
        )
    }

    val signedInUser = currentFirebaseUser
    if (signedInUser == null) {
        AbotalalSocialTheme(darkTheme = nightMode, customFontPath = customFontPath) {
            AuthScreen(
                isLoading = authLoading,
                errorMessage = authError,
                siteSettings = SiteSettings(),
                currentLanguage = language,
                onToggleLanguage = onChangeLanguage,
                onGoogleSignInClick = { launchGoogleAuth() },
                onLoginWithCredentials = { identifier, password ->
                    scope.launch {
                        authLoading = true
                        authError = null
                        val res = app.preferencesRepository.verifyLocalLogin(identifier, password)
                        if (res.isSuccess) {
                            launchGoogleAuth()
                        } else {
                            authLoading = false
                            authError = when (res.exceptionOrNull()?.message) {
                                "ACCOUNT_NOT_FOUND" -> if (strings.isRtl) "الحساب غير مسجل محلياً، استخدم المتابعة عبر Google أو أنشئ حساباً جديداً." else "Account not found locally. Continue with Google or Register."
                                "WRONG_PASSWORD" -> if (strings.isRtl) "كلمة المرور غير صحيحة." else "Incorrect password."
                                else -> res.exceptionOrNull()?.localizedMessage ?: "Sign in failed"
                            }
                        }
                    }
                },
                onRegisterWithDetails = { first, last, email, username, password, country, city, gender ->
                    scope.launch {
                        authLoading = true
                        authError = null
                        val res = app.preferencesRepository.registerLocalAccount(first, last, email, username, password, country, city, gender)
                        if (res.isSuccess) {
                            launchGoogleAuth()
                        } else {
                            authLoading = false
                            authError = when (res.exceptionOrNull()?.message) {
                                "INVALID_USERNAME" -> if (strings.isRtl) "اسم المستخدم يجب أن يكون 3 أحرف إنجليزية على الأقل." else "Username must be at least 3 valid characters."
                                "ACCOUNT_EXISTS" -> if (strings.isRtl) "اسم المستخدم أو البريد مسجل مسبقاً." else "Username or email already registered."
                                else -> res.exceptionOrNull()?.localizedMessage ?: "Registration failed"
                            }
                        }
                    }
                },
                onSendPasswordReset = { target, onDone ->
                    if (target.contains("@")) {
                        sendPasswordResetEmail(target, scope) { result ->
                            val msg = if (result.isSuccess) strings.resetEmailSent
                            else (result.exceptionOrNull()?.localizedMessage ?: strings.resetEmailSent)
                            onDone(msg)
                        }
                    } else {
                        onDone(strings.resetEmailSent)
                    }
                }
            )
        }
        return
    }

    key(signedInUser.uid) {
        AuthenticatedShell(
            app = app,
            uid = signedInUser.uid,
            nightMode = nightMode,
            language = language,
            customFontPath = customFontPath,
            onToggleNightMode = onToggleNightMode,
            onChangeLanguage = onChangeLanguage,
            onSignOut = {
                signOutFromApp(credentialManager = credentialManager, scope = scope) {
                    currentFirebaseUser = null
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedShell(
    app: AbotalalSocialApp,
    uid: String,
    nightMode: Boolean,
    language: String,
    customFontPath: String,
    onToggleNightMode: () -> Unit,
    onChangeLanguage: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val authUserRepo = remember(app) { AuthAndUserRepository(app.firestore) }
    val feedRepo = remember(app) { FeedAndCommunityRepository(app.firestore) }
    val commerceRepo = remember(app) { CommerceAndMessagingRepository(app.firestore) }
    val adminRepo = remember(app) { AdminRepository(app.firestore) }

    val mainVm: AuthAndMainViewModel = viewModel(
        key = "main_$uid",
        factory = viewModelFactory {
            initializer { AuthAndMainViewModel(authUserRepo, commerceRepo, uid, app.preferencesRepository) }
        }
    )
    val modulesVm: SocialModulesViewModel = viewModel(
        key = "modules_$uid",
        factory = viewModelFactory {
            initializer { SocialModulesViewModel(feedRepo, commerceRepo, uid, mainVm::emitToast) }
        }
    )

    val siteSettings by mainVm.siteSettings.collectAsStateWithLifecycle()
    val isAdmin by mainVm.isAdmin.collectAsStateWithLifecycle()
    val mePublic by mainVm.mePublic.collectAsStateWithLifecycle()
    val mePrivate by mainVm.mePrivate.collectAsStateWithLifecycle()

    AbotalalSocialTheme(
        darkTheme = nightMode,
        fontFamilyKey = siteSettings.fontFamilyKey,
        customFontPath = customFontPath,
        primaryColorHex = siteSettings.primaryColorHex,
        secondaryColorHex = siteSettings.secondaryColorHex,
        backgroundColorHex = siteSettings.backgroundColorHex,
        surfaceColorHex = siteSettings.surfaceColorHex
    ) {
        if (mePublic == null) {
            Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@AbotalalSocialTheme
        }

        val me = mePublic!!
        if (me.banned || (siteSettings.maintenanceMode && !isAdmin)) {
            GateNoticeScreen(
                isBanned = me.banned,
                siteTitle = siteSettings.siteTitle,
                onSignOut = onSignOut
            )
            return@AbotalalSocialTheme
        }

        if (!me.onboardingDone) {
            OnboardingWizardScreen(
                user = me,
                onComplete = mainVm::completeOnboarding
            )
            return@AbotalalSocialTheme
        }

        val allUsers by mainVm.allPublicUsers.collectAsStateWithLifecycle()
        val friendRequests by mainVm.friendRequests.collectAsStateWithLifecycle()
        val notifications by mainVm.notifications.collectAsStateWithLifecycle()
        val unreadNotifs by mainVm.unreadNotificationsCount.collectAsStateWithLifecycle()
        val conversations by mainVm.conversations.collectAsStateWithLifecycle()
        val unreadMessages by mainVm.unreadMessagesCount.collectAsStateWithLifecycle()
        val activeConvId by mainVm.activeConversationId.collectAsStateWithLifecycle()
        val activeMessages by mainVm.activeMessages.collectAsStateWithLifecycle()
        val callLogs by mainVm.callLogs.collectAsStateWithLifecycle()

        val postsState by modulesVm.postsState.collectAsStateWithLifecycle()
        val allPosts by modulesVm.allPosts.collectAsStateWithLifecycle()
        val filteredPosts by remember(me, mePrivate, allUsers) {
            modulesVm.filteredPosts(me, mePrivate, allUsers)
        }.collectAsStateWithLifecycle()
        val feedFilter by modulesVm.feedFilter.collectAsStateWithLifecycle()
        val searchQuery by modulesVm.searchQuery.collectAsStateWithLifecycle()
        val stories by modulesVm.stories.collectAsStateWithLifecycle()
        val merits by modulesVm.merits.collectAsStateWithLifecycle()
        val communities by modulesVm.communities.collectAsStateWithLifecycle()
        val hubItems by modulesVm.hubItems.collectAsStateWithLifecycle()
        val activeHubEntries by modulesVm.activeHubEntries.collectAsStateWithLifecycle()
        val activeComments by modulesVm.activePostComments.collectAsStateWithLifecycle()
        val products by modulesVm.products.collectAsStateWithLifecycle()
        val orders by modulesVm.orders.collectAsStateWithLifecycle()
        val walletTransactions by modulesVm.walletTransactions.collectAsStateWithLifecycle()
        val withdrawals by modulesVm.withdrawals.collectAsStateWithLifecycle()
        val packages by modulesVm.packages.collectAsStateWithLifecycle()
        val adsCampaigns by modulesVm.adsCampaigns.collectAsStateWithLifecycle()
        val monetizationPlans by modulesVm.monetizationPlans.collectAsStateWithLifecycle()
        val supportTickets by modulesVm.supportTickets.collectAsStateWithLifecycle()
        val categories by modulesVm.categories.collectAsStateWithLifecycle()
        val staticPages by modulesVm.staticPages.collectAsStateWithLifecycle()

        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(Unit) {
            mainVm.toastMessage.collect { msg -> snackbarHostState.showSnackbar(msg) }
        }

        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val drawerState = rememberDrawerState(DrawerValue.Closed)

        val destinations = remember(strings) {
            listOf(
                TopLevelDestination(FeedRoute, strings.navFeed, Icons.Filled.Home, Icons.Outlined.Home, "nav_feed"),
                TopLevelDestination(ReelsRoute(), strings.navReels, Icons.Filled.Movie, Icons.Outlined.Movie, "nav_reels"),
                TopLevelDestination(ExploreRoute, strings.navExplore, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
                TopLevelDestination(MessagesRoute, strings.navMessages, Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messages"),
                TopLevelDestination(NotificationsRoute, strings.navAlerts, Icons.Filled.Notifications, Icons.Outlined.Notifications, "nav_alerts"),
                TopLevelDestination(ProfileRoute(null), strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
            )
        }

        val showChrome = currentDestination?.hasRoute<FeedRoute>() == true ||
            currentDestination?.hasRoute<ExploreRoute>() == true ||
            currentDestination?.hasRoute<MessagesRoute>() == true ||
            currentDestination?.hasRoute<NotificationsRoute>() == true ||
            currentDestination?.hasRoute<ProfileRoute>() == true

        fun navigateTopLevel(route: Any) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        fun openMediaViewer(post: PostItem) {
            val ytId = extractYoutubeVideoId(post.mediaUrl)
            when {
                post.postType == "reel" -> navController.navigate(ReelsRoute(post.id))
                post.postType == "youtube" || ytId != null || post.postType == "video" -> navController.navigate(VideoViewerRoute(post.id))
                post.mediaUrl.isNotBlank() -> navController.navigate(ImageViewerRoute(post.id))
            }
        }

        val adminVm: AdminViewModel? = if (isAdmin) {
            viewModel(
                key = "admin_$uid",
                factory = viewModelFactory {
                    initializer { AdminViewModel(adminRepo, mainVm::emitToast) }
                }
            )
        } else null

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = showChrome,
            drawerContent = {
                ModalDrawerSheet(modifier = Modifier.widthIn(max = 310.dp)) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        LuxuryWaveHeader(minHeight = 148.dp) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    UserAvatar(fullName = me.fullName, avatarUrl = me.avatarUrl, online = true, size = 54.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(me.fullName, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                            VerifiedAndProBadges(me.verified, me.proPackage)
                                        }
                                        Text("@${me.username}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                                    }
                                }
                            }
                        }

                        // Wallet & Merits quick summary pills
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(CommerceRoute("wallet"))
                                }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${siteSettings.currencySymbol}${"%.2f".format(mePrivate?.walletBalance ?: 0.0)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BrandBlue)
                                    Text(strings.walletAndMerits, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(HubRoute("merits"))
                                }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${me.meritsReceived}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    Text(strings.merits, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        NavigationDrawerItem(
                            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                            label = { Text(strings.navFeed) },
                            selected = currentDestination?.hasRoute<FeedRoute>() == true,
                            onClick = { scope.launch { drawerState.close() }; navigateTopLevel(FeedRoute) }
                        )
                        if (siteSettings.reelsEnabled) {
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Filled.Movie, contentDescription = null) },
                                label = { Text(strings.navReels) },
                                selected = false,
                                onClick = { scope.launch { drawerState.close() }; navController.navigate(ReelsRoute()) }
                            )
                        }
                        if (siteSettings.watchEnabled) {
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Filled.SmartDisplay, contentDescription = null) },
                                label = { Text(strings.watchNav) },
                                selected = false,
                                onClick = { scope.launch { drawerState.close() }; modulesVm.setFeedFilter("watch"); navigateTopLevel(FeedRoute) }
                            )
                        }
                        if (siteSettings.adsEnabled) {
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Filled.Campaign, contentDescription = null) },
                                label = { Text(strings.campaignsNav) },
                                selected = false,
                                onClick = { scope.launch { drawerState.close() }; navController.navigate(CommerceRoute("ads")) }
                            )
                        }
                        if (siteSettings.walletEnabled) {
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null) },
                                label = { Text(strings.walletAndMerits) },
                                selected = false,
                                onClick = { scope.launch { drawerState.close() }; navController.navigate(CommerceRoute("wallet")) }
                            )
                        }
                        if (siteSettings.marketplaceEnabled) {
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Filled.ShoppingBag, contentDescription = null) },
                                label = { Text(strings.marketplaceNav) },
                                selected = false,
                                onClick = { scope.launch { drawerState.close() }; navController.navigate(CommerceRoute("market")) }
                            )
                        }
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Filled.Explore, contentDescription = null) },
                            label = { Text(strings.hubsNav) },
                            selected = currentDestination?.hasRoute<ExploreRoute>() == true,
                            onClick = { scope.launch { drawerState.close() }; navigateTopLevel(ExploreRoute) }
                        )
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                            label = { Text(strings.settingsNav) },
                            selected = false,
                            onClick = { scope.launch { drawerState.close() }; navController.navigate(ProfileRoute(null, initialTab = 2)) }
                        )
                        if (isAdmin) {
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
                                label = { Text(strings.adminPanelNav, fontWeight = FontWeight.Bold) },
                                selected = false,
                                onClick = { scope.launch { drawerState.close() }; navController.navigate(AdminRoute) }
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        NavigationDrawerItem(
                            icon = { Icon(if (nightMode) Icons.Filled.LightMode else Icons.Filled.DarkMode, contentDescription = null) },
                            label = { Text(if (nightMode) strings.dayMode else strings.nightMode) },
                            selected = false,
                            onClick = onToggleNightMode
                        )
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Filled.Language, contentDescription = null) },
                            label = { Text(if (strings.isRtl) strings.englishLang else strings.arabicLang) },
                            selected = false,
                            onClick = { onChangeLanguage(if (strings.isRtl) "en" else "ar") }
                        )
                        NavigationDrawerItem(
                            icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                            label = { Text(strings.signOut) },
                            selected = false,
                            onClick = { scope.launch { drawerState.close() }; onSignOut() }
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        ) {
            val useNavRail = LocalConfiguration.current.screenWidthDp >= 720
            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail && showChrome) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        Spacer(Modifier.size(12.dp))
                        destinations.forEach { dest ->
                            val selected = isRouteSelected(dest.route, currentDestination)
                            val badgeCount = when (dest.route) {
                                is MessagesRoute -> unreadMessages
                                is NotificationsRoute -> unreadNotifs
                                else -> 0
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (dest.route is ReelsRoute) navController.navigate(ReelsRoute())
                                    else navigateTopLevel(dest.route)
                                },
                                icon = {
                                    BadgedBox(badge = { if (badgeCount > 0) Badge { Text("$badgeCount") } }) {
                                        Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = dest.label)
                                    }
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (showChrome) {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("topbar_drawer_button")
                                    ) {
                                        Icon(Icons.Filled.Menu, contentDescription = strings.menuDrawerTitle)
                                    }
                                },
                                title = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_app_logo_fg),
                                            contentDescription = strings.appName,
                                            modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(siteSettings.siteTitle.ifBlank { strings.appName }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    }
                                },
                                actions = {
                                    if (isAdmin) {
                                        IconButton(
                                            onClick = { navController.navigate(AdminRoute) },
                                            modifier = Modifier.testTag("topbar_admin_button")
                                        ) {
                                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = strings.adminPanelNav, tint = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                    IconButton(
                                        onClick = onToggleNightMode,
                                        modifier = Modifier.testTag("topbar_theme_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (nightMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                            contentDescription = if (nightMode) strings.dayMode else strings.nightMode
                                        )
                                    }
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavRail && showChrome) {
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                destinations.forEach { dest ->
                                    val selected = isRouteSelected(dest.route, currentDestination)
                                    val badgeCount = when (dest.route) {
                                        is MessagesRoute -> unreadMessages
                                        is NotificationsRoute -> unreadNotifs
                                        else -> 0
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (dest.route is ReelsRoute) navController.navigate(ReelsRoute())
                                            else navigateTopLevel(dest.route)
                                        },
                                        icon = {
                                            BadgedBox(badge = { if (badgeCount > 0) Badge { Text("$badgeCount") } }) {
                                                Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = dest.label)
                                            }
                                        },
                                        label = { Text(dest.label, maxLines = 1) },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier.fillMaxSize().padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 780.dp)) {
                            NavHost(navController = navController, startDestination = FeedRoute) {
                                composable<FeedRoute> {
                                    FeedScreen(
                                        currentUser = me,
                                        mePrivate = mePrivate,
                                        siteSettings = siteSettings,
                                        allUsers = allUsers,
                                        friendRequests = friendRequests,
                                        postsState = postsState,
                                        filteredPosts = filteredPosts,
                                        stories = stories,
                                        activeAds = adsCampaigns.filter { it.status == "active" },
                                        selectedFilter = feedFilter,
                                        searchQuery = searchQuery,
                                        onSelectFilter = modulesVm::setFeedFilter,
                                        onSearchQueryChange = modulesVm::setSearchQuery,
                                        onOpenPublisher = { mode -> navController.navigate(CreatePostRoute(mode)) },
                                        onOpenStoryViewer = { idx -> navController.navigate(StoryViewerRoute(idx)) },
                                        onOpenCreateStory = { navController.navigate(CreateStoryRoute) },
                                        onOpenSendMerit = { navController.navigate(SendMeritRoute) },
                                        onOpenProfile = { navController.navigate(ProfileRoute(it)) },
                                        onSendFriendRequest = mainVm::sendFriendRequest,
                                        onToggleFollow = mainVm::toggleFollow,
                                        onReact = { post, key -> modulesVm.reactToPost(post, key, me) },
                                        onVotePoll = modulesVm::votePoll,
                                        onOpenComments = { post ->
                                            modulesVm.selectCommentsPost(post.id)
                                            navController.navigate(CommentsRoute(post.id))
                                        },
                                        onSharePost = { modulesVm.sharePost(it, me) },
                                        onToggleSavePost = mainVm::toggleSavePost,
                                        onDeletePost = modulesVm::deletePost,
                                        onReportPost = { post ->
                                            navController.navigate(ReportTargetRoute("post", post.id, post.authorName))
                                        },
                                        onOpenMedia = ::openMediaViewer,
                                        onRecordAdClick = { ad -> modulesVm.recordAdInteraction(ad.id, true) }
                                    )
                                }

                                composable<ReelsRoute> { entry ->
                                    val args = entry.toRoute<ReelsRoute>()
                                    val reels = remember(allPosts) {
                                        allPosts.filter { it.published && it.postType == "reel" }
                                    }
                                    ReelsScreen(
                                        reels = reels,
                                        currentUserId = uid,
                                        followingIds = mePrivate?.followingIds ?: emptyList(),
                                        savedPostIds = mePrivate?.savedPostIds ?: emptyList(),
                                        initialPostId = args.initialPostId,
                                        onBack = { navController.popBackStack() },
                                        onOpenCreateReel = { navController.navigate(CreatePostRoute("reel")) },
                                        onOpenAuthor = { navController.navigate(ProfileRoute(it)) },
                                        onToggleFollow = mainVm::toggleFollow,
                                        onReact = { post, key -> modulesVm.reactToPost(post, key, me) },
                                        onOpenComments = { post ->
                                            modulesVm.selectCommentsPost(post.id)
                                            navController.navigate(CommentsRoute(post.id))
                                        },
                                        onShare = { modulesVm.sharePost(it, me) },
                                        onToggleSave = mainVm::toggleSavePost
                                    )
                                }

                                composable<ExploreRoute> {
                                    ExploreScreen(
                                        currentUser = me,
                                        mePrivate = mePrivate,
                                        isAdmin = isAdmin,
                                        siteSettings = siteSettings,
                                        users = allUsers,
                                        friendRequests = friendRequests,
                                        communities = communities,
                                        onSendFriendRequest = mainVm::sendFriendRequest,
                                        onRespondFriendRequest = mainVm::respondFriendRequest,
                                        onToggleFollow = mainVm::toggleFollow,
                                        onStartChat = { peer -> mainVm.startChatWithUser(peer) { navigateTopLevel(MessagesRoute) } },
                                        onOpenProfile = { navController.navigate(ProfileRoute(it)) },
                                        onOpenCreateCommunity = { navController.navigate(CreateCommunityRoute) },
                                        onToggleCommunity = modulesVm::toggleCommunityMembership,
                                        onOpenHubModule = { kind -> navController.navigate(HubRoute(kind)) },
                                        onOpenCommerceModule = { tab -> navController.navigate(CommerceRoute(tab)) },
                                        onOpenAdminPanel = { if (isAdmin) navController.navigate(AdminRoute) }
                                    )
                                }

                                composable<MessagesRoute> {
                                    MessagesScreen(
                                        currentUser = me,
                                        mePrivate = mePrivate,
                                        allUsers = allUsers,
                                        conversations = conversations,
                                        activeConversationId = activeConvId,
                                        activeMessages = activeMessages,
                                        callLogs = callLogs,
                                        onOpenConversation = mainVm::openConversation,
                                        onCloseConversation = mainVm::closeConversation,
                                        onStartChatWithUser = { peer -> mainVm.startChatWithUser(peer) {} },
                                        onSendMessage = mainVm::sendMessage,
                                        onReactMessage = mainVm::reactToMessage,
                                        onDeleteMessage = mainVm::deleteMessage,
                                        onLogCall = mainVm::logCall
                                    )
                                }

                                composable<NotificationsRoute> {
                                    NotificationsScreen(
                                        notifications = notifications,
                                        onMarkRead = mainVm::markNotificationRead,
                                        onMarkAllRead = mainVm::markAllNotificationsRead,
                                        onOpenProfile = { navController.navigate(ProfileRoute(it)) },
                                        onOpenPostComments = { postId ->
                                            modulesVm.selectCommentsPost(postId)
                                            navController.navigate(CommentsRoute(postId))
                                        }
                                    )
                                }

                                composable<ProfileRoute> { entry ->
                                    val args = entry.toRoute<ProfileRoute>()
                                    val targetId = args.userId ?: uid
                                    val profileUser = allUsers.firstOrNull { it.userId == targetId } ?: me
                                    val isOwn = profileUser.userId == uid
                                    val userPosts = allPosts.filter { it.authorId == profileUser.userId && it.published }
                                    val receivedMerits = merits.filter { it.receiverId == profileUser.userId }

                                    ProfileAndSettingsScreen(
                                        profileUser = profileUser,
                                        currentUser = me,
                                        mePrivate = mePrivate,
                                        allUsers = allUsers,
                                        isOwnProfile = isOwn,
                                        isAdmin = isAdmin,
                                        initialTab = args.initialTab,
                                        nightMode = nightMode,
                                        language = language,
                                        userPosts = userPosts,
                                        receivedMerits = receivedMerits,
                                        onBack = if (!isOwn || args.initialTab != 0) { { navController.popBackStack() } } else null,
                                        onToggleNightMode = onToggleNightMode,
                                        onChangeLanguage = onChangeLanguage,
                                        onSignOut = onSignOut,
                                        onOpenAdminPanel = { if (isAdmin) navController.navigate(AdminRoute) },
                                        onOpenEditProfile = { navController.navigate(EditProfileRoute) },
                                        onOpenVerification = { navController.navigate(VerificationRequestRoute) },
                                        onOpenDataExport = { navController.navigate(DataExportRoute) },
                                        onUpdatePrivacyAndSecurity = mainVm::updatePrivacyAndSecurity,
                                        onAddAddress = mainVm::addAddress,
                                        onRemoveAddress = mainVm::removeAddress,
                                        onApplyReferral = mainVm::applyReferralCode,
                                        onDeleteAccount = { mainVm.deleteAccount(onSignOut) },
                                        onSendFriendRequest = mainVm::sendFriendRequest,
                                        onToggleFollow = mainVm::toggleFollow,
                                        onToggleBlock = mainVm::toggleBlockUser,
                                        onStartChat = { peer -> mainVm.startChatWithUser(peer) { navigateTopLevel(MessagesRoute) } },
                                        onOpenProfile = { navController.navigate(ProfileRoute(it)) },
                                        onReact = { post, key -> modulesVm.reactToPost(post, key, me) },
                                        onVotePoll = modulesVm::votePoll,
                                        onOpenComments = { post ->
                                            modulesVm.selectCommentsPost(post.id)
                                            navController.navigate(CommentsRoute(post.id))
                                        },
                                        onSharePost = { modulesVm.sharePost(it, me) },
                                        onToggleSavePost = mainVm::toggleSavePost,
                                        onDeletePost = modulesVm::deletePost,
                                        onReportPost = { post ->
                                            navController.navigate(ReportTargetRoute("post", post.id, post.authorName))
                                        },
                                        onOpenMedia = ::openMediaViewer
                                    )
                                }

                                composable<HubRoute> { entry ->
                                    val args = entry.toRoute<HubRoute>()
                                    HubModuleScreen(
                                        initialKind = args.kind,
                                        currentUser = me,
                                        allUsers = allUsers,
                                        hubItems = hubItems,
                                        selectedItemEntries = activeHubEntries,
                                        merits = merits,
                                        supportTickets = supportTickets,
                                        staticPages = staticPages,
                                        onSelectHubItem = modulesVm::selectHubItem,
                                        onOpenCreateHubItem = { kind -> navController.navigate(CreateHubItemRoute(kind)) },
                                        onAddHubEntry = { item, type, text, amt -> modulesVm.addHubEntry(item, me, type, text, amt) },
                                        onUpdateEntryStatus = modulesVm::updateHubEntryStatus,
                                        onOpenSendMerit = { navController.navigate(SendMeritRoute) },
                                        onCreateSupportTicket = { sub, cat, msg -> modulesVm.createSupportTicket(me, sub, cat, msg) },
                                        onSubmitContactMessage = modulesVm::submitContactMessage,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<CommerceRoute> { entry ->
                                    val args = entry.toRoute<CommerceRoute>()
                                    val priv = mePrivate ?: UserPrivate(userId = uid)
                                    CommerceHubScreen(
                                        initialTab = args.tab,
                                        currentUser = me,
                                        mePrivate = priv,
                                        siteSettings = siteSettings,
                                        products = products,
                                        orders = orders,
                                        walletTransactions = walletTransactions,
                                        withdrawals = withdrawals,
                                        packages = packages,
                                        adsCampaigns = adsCampaigns,
                                        monetizationPlans = monetizationPlans,
                                        onOpenCreateProduct = { navController.navigate(CreateProductRoute) },
                                        onOpenCheckout = { prod -> navController.navigate(ProductCheckoutRoute(prod.id)) },
                                        onUpdateOrderStatus = modulesVm::updateOrderStatus,
                                        onClaimIncomingTransfers = modulesVm::claimIncomingTransfers,
                                        onOpenTransfer = { navController.navigate(WalletTransferRoute) },
                                        onConvertPoints = { pts -> modulesVm.convertPointsToWallet(priv, pts, siteSettings.pointsPerCurrency) },
                                        onOpenWithdraw = { navController.navigate(WithdrawRoute) },
                                        onOpenCreateCampaign = { navController.navigate(CreateCampaignRoute) },
                                        onToggleAdOwnerStatus = modulesVm::toggleAdOwnerStatus,
                                        onRecordAdClick = { ad -> modulesVm.recordAdInteraction(ad.id, true) },
                                        onRequestProPackage = { pkg -> modulesVm.requestProPackage(me, priv, pkg) },
                                        onOpenCreatePlan = { navController.navigate(CreateMonetizationPlanRoute) },
                                        onSubscribeMonetizationPlan = { plan -> modulesVm.subscribeMonetizationPlan(me, priv, plan) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AdminRoute> {
                                    if (isAdmin && adminVm != null) {
                                        AdminPanelScreen(
                                            adminViewModel = adminVm,
                                            siteSettings = siteSettings,
                                            onCustomFontSaved = { path, _ ->
                                                scope.launch { app.preferencesRepository.setCustomFontPath(path) }
                                            },
                                            onOpenManageUser = { targetUid -> navController.navigate(AdminManageUserRoute(targetUid)) },
                                            onBack = { navController.popBackStack() }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) { navController.popBackStack() }
                                    }
                                }

                                // Full-Screen Creation, Service & Viewer Routes
                                composable<CreatePostRoute> { entry ->
                                    val args = entry.toRoute<CreatePostRoute>()
                                    CreatePostScreen(
                                        currentUser = me,
                                        initialMode = args.mode,
                                        maxPostLength = siteSettings.maxPostLength.toInt().coerceIn(200, 5000),
                                        onBack = { navController.popBackStack() },
                                        onPublish = { type, text, mediaUrl, patternId, feeling, location, privacy, pollOpts, scheduledMillis ->
                                            modulesVm.createPost(me, type, text, mediaUrl, patternId, feeling, location, privacy, pollOpts, scheduledMillis)
                                        }
                                    )
                                }

                                composable<CreateStoryRoute> {
                                    CreateStoryScreen(
                                        onBack = { navController.popBackStack() },
                                        onCreateStory = { text, mediaUrl, hex -> modulesVm.createStory(me, text, mediaUrl, hex) }
                                    )
                                }

                                composable<StoryViewerRoute> { entry ->
                                    val args = entry.toRoute<StoryViewerRoute>()
                                    var storyIndex by remember(args.startIndex) { mutableStateOf(args.startIndex) }
                                    val story = stories.getOrNull(storyIndex)
                                    if (story != null) {
                                        LaunchedEffect(story.id) { modulesVm.markStoryViewed(story) }
                                        StoryViewerScreen(
                                            story = story,
                                            onBack = { navController.popBackStack() },
                                            onPrev = if (storyIndex > 0) { { storyIndex-- } } else null,
                                            onNext = if (storyIndex < stories.lastIndex) { { storyIndex++ } } else { { navController.popBackStack() } }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) { navController.popBackStack() }
                                    }
                                }

                                composable<CommentsRoute> { entry ->
                                    val args = entry.toRoute<CommentsRoute>()
                                    val targetPost = allPosts.firstOrNull { it.id == args.postId }
                                    LaunchedEffect(args.postId) { modulesVm.selectCommentsPost(args.postId) }
                                    CommentsScreen(
                                        post = targetPost,
                                        comments = activeComments,
                                        currentUserId = uid,
                                        onBack = {
                                            modulesVm.selectCommentsPost(null)
                                            navController.popBackStack()
                                        },
                                        onAddComment = { text ->
                                            targetPost?.let { modulesVm.addComment(it, me, text) }
                                        },
                                        onLikeComment = { comment -> modulesVm.toggleCommentLike(args.postId, comment) }
                                    )
                                }

                                composable<SendMeritRoute> {
                                    SendMeritScreen(
                                        recipients = allUsers.filter { it.userId != uid },
                                        remainingBalance = me.meritsBalance,
                                        onBack = { navController.popBackStack() },
                                        onSend = { receiver, category, pts, note -> modulesVm.sendMerit(me, receiver, category, pts, note) }
                                    )
                                }

                                composable<ReportTargetRoute> { entry ->
                                    val args = entry.toRoute<ReportTargetRoute>()
                                    ReportTargetScreen(
                                        targetLabel = args.targetLabel,
                                        onBack = { navController.popBackStack() },
                                        onSubmit = { reason -> modulesVm.submitReport(me, args.targetType, args.targetId, reason) }
                                    )
                                }

                                composable<VideoViewerRoute> { entry ->
                                    val args = entry.toRoute<VideoViewerRoute>()
                                    val targetPost = allPosts.firstOrNull { it.id == args.postId }
                                    if (targetPost != null) {
                                        VideoViewerScreen(
                                            post = targetPost,
                                            currentUserId = uid,
                                            isSaved = targetPost.id in (mePrivate?.savedPostIds ?: emptyList()),
                                            onBack = { navController.popBackStack() },
                                            onOpenAuthor = { navController.navigate(ProfileRoute(it)) },
                                            onReact = { key -> modulesVm.reactToPost(targetPost, key, me) },
                                            onOpenComments = {
                                                modulesVm.selectCommentsPost(targetPost.id)
                                                navController.navigate(CommentsRoute(targetPost.id))
                                            },
                                            onShare = { modulesVm.sharePost(targetPost, me) },
                                            onToggleSave = { mainVm.toggleSavePost(targetPost.id) }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) { navController.popBackStack() }
                                    }
                                }

                                composable<ImageViewerRoute> { entry ->
                                    val args = entry.toRoute<ImageViewerRoute>()
                                    val targetPost = allPosts.firstOrNull { it.id == args.postId }
                                    if (targetPost != null) {
                                        ImageViewerScreen(
                                            post = targetPost,
                                            currentUserId = uid,
                                            isSaved = targetPost.id in (mePrivate?.savedPostIds ?: emptyList()),
                                            onBack = { navController.popBackStack() },
                                            onReact = { key -> modulesVm.reactToPost(targetPost, key, me) },
                                            onOpenComments = {
                                                modulesVm.selectCommentsPost(targetPost.id)
                                                navController.navigate(CommentsRoute(targetPost.id))
                                            },
                                            onShare = { modulesVm.sharePost(targetPost, me) },
                                            onToggleSave = { mainVm.toggleSavePost(targetPost.id) }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) { navController.popBackStack() }
                                    }
                                }

                                composable<CreateCampaignRoute> {
                                    val priv = mePrivate ?: UserPrivate(userId = uid)
                                    CreateCampaignScreen(
                                        currency = siteSettings.currencySymbol.ifBlank { "$" },
                                        maxBalance = priv.walletBalance,
                                        onBack = { navController.popBackStack() },
                                        onCreate = { title, desc, img, url, cta, audience, days, budget, placement ->
                                            modulesVm.createAdCampaign(me, priv, title, desc, img, url, cta, audience, days, budget, placement)
                                        }
                                    )
                                }

                                composable<CreateProductRoute> {
                                    CreateProductScreen(
                                        currency = siteSettings.currencySymbol.ifBlank { "$" },
                                        categories = categories.filter { it.module == "marketplace" || it.module == "general" }.map { it.name },
                                        onBack = { navController.popBackStack() },
                                        onCreate = { title, cat, desc, price, curr, cond, loc, stock ->
                                            modulesVm.createProduct(me, title, cat, desc, price, curr, cond, loc, stock)
                                        }
                                    )
                                }

                                composable<ProductCheckoutRoute> { entry ->
                                    val args = entry.toRoute<ProductCheckoutRoute>()
                                    val priv = mePrivate ?: UserPrivate(userId = uid)
                                    val prod = products.firstOrNull { it.id == args.productId }
                                    if (prod != null) {
                                        ProductCheckoutScreen(
                                            product = prod,
                                            savedAddresses = priv.addresses,
                                            currency = siteSettings.currencySymbol.ifBlank { "$" },
                                            onBack = { navController.popBackStack() },
                                            onConfirm = { qty, addr -> modulesVm.placeOrder(me, priv, prod, qty, addr) }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) { navController.popBackStack() }
                                    }
                                }

                                composable<WalletTransferRoute> {
                                    val priv = mePrivate ?: UserPrivate(userId = uid)
                                    WalletTransferScreen(
                                        recipients = allUsers.filter { it.userId != uid },
                                        maxBalance = priv.walletBalance,
                                        currency = siteSettings.currencySymbol.ifBlank { "$" },
                                        onBack = { navController.popBackStack() },
                                        onSend = { rec, amt, note -> modulesVm.sendWalletTransfer(me, priv, rec, amt, note) }
                                    )
                                }

                                composable<WithdrawRoute> {
                                    val priv = mePrivate ?: UserPrivate(userId = uid)
                                    WithdrawScreen(
                                        maxBalance = priv.walletBalance,
                                        currency = siteSettings.currencySymbol.ifBlank { "$" },
                                        minWithdrawal = siteSettings.minWithdrawal,
                                        onBack = { navController.popBackStack() },
                                        onSubmit = { amt, method, details -> modulesVm.submitWithdrawal(me, priv, amt, method, details) }
                                    )
                                }

                                composable<CreateMonetizationPlanRoute> {
                                    CreateMonetizationPlanScreen(
                                        currency = siteSettings.currencySymbol.ifBlank { "$" },
                                        onBack = { navController.popBackStack() },
                                        onCreate = { title, price, perks -> modulesVm.createMonetizationPlan(me, title, price, perks) }
                                    )
                                }

                                composable<CreateCommunityRoute> {
                                    CreateCommunityScreen(
                                        onBack = { navController.popBackStack() },
                                        onCreate = { kind, title, cat, desc, loc, evDate, priv ->
                                            modulesVm.createCommunity(me, kind, title, cat, desc, loc, evDate, priv)
                                        }
                                    )
                                }

                                composable<CreateHubItemRoute> { entry ->
                                    val args = entry.toRoute<CreateHubItemRoute>()
                                    CreateHubItemScreen(
                                        kind = args.kind,
                                        categories = categories,
                                        onBack = { navController.popBackStack() },
                                        onCreate = { title, cat, sum, body, loc, goal, disc, coup, url ->
                                            modulesVm.createHubItem(me, args.kind, title, cat, sum, body, loc, goal, disc, coup, url)
                                        }
                                    )
                                }

                                composable<EditProfileRoute> {
                                    EditProfileScreen(
                                        user = me,
                                        onBack = { navController.popBackStack() },
                                        onSave = mainVm::updateProfile
                                    )
                                }

                                composable<VerificationRequestRoute> {
                                    VerificationRequestScreen(
                                        onBack = { navController.popBackStack() },
                                        onSubmit = mainVm::submitVerificationRequest
                                    )
                                }

                                composable<DataExportRoute> {
                                    AccountDataExportScreen(
                                        profileUser = me,
                                        mePrivate = mePrivate,
                                        postsCount = allPosts.count { it.authorId == uid },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AdminManageUserRoute> { entry ->
                                    val args = entry.toRoute<AdminManageUserRoute>()
                                    if (isAdmin && adminVm != null) {
                                        val adminUsers by adminVm.allUsers.collectAsStateWithLifecycle()
                                        val adminPrivs by adminVm.allUsersPrivate.collectAsStateWithLifecycle()
                                        val target = adminUsers.firstOrNull { it.userId == args.userId } ?: allUsers.firstOrNull { it.userId == args.userId }
                                        val targetPriv = adminPrivs.firstOrNull { it.userId == args.userId }
                                        if (target != null) {
                                            AdminManageUserScreen(
                                                user = target,
                                                userPrivate = targetPriv,
                                                onBack = { navController.popBackStack() },
                                                onSave = { verified, banned, proPkg, wDelta, pDelta, mDelta, note ->
                                                    adminVm.updateUserAdmin(target.userId, verified, banned, proPkg, wDelta, pDelta, mDelta, target.fullName, note)
                                                }
                                            )
                                        } else {
                                            LaunchedEffect(Unit) { navController.popBackStack() }
                                        }
                                    } else {
                                        LaunchedEffect(Unit) { navController.popBackStack() }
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

private fun isRouteSelected(
    route: Any,
    currentDestination: androidx.navigation.NavDestination?
): Boolean = when (route) {
    is FeedRoute -> currentDestination?.hasRoute<FeedRoute>() == true
    is ReelsRoute -> currentDestination?.hasRoute<ReelsRoute>() == true
    is ExploreRoute -> currentDestination?.hasRoute<ExploreRoute>() == true
    is MessagesRoute -> currentDestination?.hasRoute<MessagesRoute>() == true
    is NotificationsRoute -> currentDestination?.hasRoute<NotificationsRoute>() == true
    is ProfileRoute -> currentDestination?.hasRoute<ProfileRoute>() == true
    else -> false
}
