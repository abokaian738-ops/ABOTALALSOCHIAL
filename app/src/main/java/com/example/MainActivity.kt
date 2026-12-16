package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.auth.signOutFromApp
import com.example.data.model.PostItem
import com.example.data.model.UserPrivate
import com.example.data.repository.AdminRepository
import com.example.data.repository.AuthAndUserRepository
import com.example.data.repository.CommerceAndMessagingRepository
import com.example.data.repository.FeedAndCommunityRepository
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.CreateStorySheet
import com.example.ui.components.PostPublisherSheet
import com.example.ui.components.ReportDialog
import com.example.ui.components.SendMeritDialog
import com.example.ui.components.StoryViewerDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommerceHubScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.GateNoticeScreen
import com.example.ui.screens.HubModuleScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.ProfileAndSettingsScreen
import com.example.ui.theme.AbotalalSocialTheme
import com.example.ui.theme.BrandIndigo
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AuthAndMainViewModel
import com.example.ui.viewmodel.SocialModulesViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable object FeedRoute
@Serializable object ExploreRoute
@Serializable object MessagesRoute
@Serializable object NotificationsRoute
@Serializable data class ProfileRoute(val userId: String? = null)
@Serializable data class HubRoute(val kind: String)
@Serializable data class CommerceRoute(val tab: String)
@Serializable object AdminRoute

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
            val language by app.preferencesRepository.language.collectAsStateWithLifecycle(initialValue = "system")
            val scope = rememberCoroutineScope()

            AbotalalSocialTheme(darkTheme = nightMode) {
                AbotalalRoot(
                    app = app,
                    nightMode = nightMode,
                    language = language,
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
    onToggleNightMode: () -> Unit,
    onChangeLanguage: (String) -> Unit
) {
    val context = LocalContext.current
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

    val signedInUser = currentFirebaseUser
    if (signedInUser == null) {
        AuthScreen(
            isLoading = authLoading,
            errorMessage = authError,
            onGoogleSignInClick = {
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
        )
        return
    }

    key(signedInUser.uid) {
        AuthenticatedShell(
            app = app,
            uid = signedInUser.uid,
            nightMode = nightMode,
            language = language,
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
    onToggleNightMode: () -> Unit,
    onChangeLanguage: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val authUserRepo = remember(app) { AuthAndUserRepository(app.firestore) }
    val feedRepo = remember(app) { FeedAndCommunityRepository(app.firestore) }
    val commerceRepo = remember(app) { CommerceAndMessagingRepository(app.firestore) }
    val adminRepo = remember(app) { AdminRepository(app.firestore) }

    val mainVm: AuthAndMainViewModel = viewModel(
        key = "main_$uid",
        factory = viewModelFactory {
            initializer { AuthAndMainViewModel(authUserRepo, commerceRepo, uid) }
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

    if (mePublic == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val me = mePublic!!
    if (me.banned || (siteSettings.maintenanceMode && !isAdmin)) {
        GateNoticeScreen(
            isBanned = me.banned,
            siteTitle = siteSettings.siteTitle,
            onSignOut = onSignOut
        )
        return
    }

    if (!me.onboardingDone) {
        OnboardingWizardScreen(
            user = me,
            onComplete = mainVm::completeOnboarding
        )
        return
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
    val filteredPosts by remember(mePrivate) { modulesVm.filteredPosts(mePrivate) }.collectAsStateWithLifecycle()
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

    var publisherMode by remember { mutableStateOf<String?>(null) }
    var commentsPost by remember { mutableStateOf<PostItem?>(null) }
    var reportPost by remember { mutableStateOf<PostItem?>(null) }
    var storyViewerIndex by remember { mutableStateOf<Int?>(null) }
    var showCreateStory by remember { mutableStateOf(false) }
    var showSendMerit by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        mainVm.toastMessage.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val destinations = remember {
        listOf(
            TopLevelDestination(FeedRoute, "Feed", Icons.Filled.Home, Icons.Outlined.Home, "nav_feed"),
            TopLevelDestination(ExploreRoute, "Explore", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
            TopLevelDestination(MessagesRoute, "Messages", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messages"),
            TopLevelDestination(NotificationsRoute, "Alerts", Icons.Filled.Notifications, Icons.Outlined.Notifications, "nav_alerts"),
            TopLevelDestination(ProfileRoute(null), "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    val useNavRail = LocalConfiguration.current.screenWidthDp >= 720
    val isFullScreenSubRoute = currentDestination?.hasRoute<HubRoute>() == true ||
        currentDestination?.hasRoute<CommerceRoute>() == true ||
        currentDestination?.hasRoute<AdminRoute>() == true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        if (useNavRail && !isFullScreenSubRoute) {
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
                        onClick = { navigateTopLevel(dest.route) },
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
                if (!isFullScreenSubRoute) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_app_logo_fg),
                                    contentDescription = "Abotalal Social",
                                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(siteSettings.siteTitle.ifBlank { "Abotalal Social" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        },
                        actions = {
                            if (isAdmin) {
                                IconButton(
                                    onClick = { navController.navigate(AdminRoute) },
                                    modifier = Modifier.testTag("topbar_admin_button")
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Admin Control Panel", tint = BrandIndigo)
                                }
                            }
                            IconButton(
                                onClick = onToggleNightMode,
                                modifier = Modifier.testTag("topbar_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (nightMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = if (nightMode) "Switch to Day Mode" else "Switch to Night Mode"
                                )
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!useNavRail && !isFullScreenSubRoute) {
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
                                onClick = { navigateTopLevel(dest.route) },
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
                Box(modifier = Modifier.widthIn(max = 760.dp)) {
                    NavHost(navController = navController, startDestination = FeedRoute) {
                        composable<FeedRoute> {
                            FeedScreen(
                                currentUser = me,
                                mePrivate = mePrivate,
                                siteSettings = siteSettings,
                                postsState = postsState,
                                filteredPosts = filteredPosts,
                                stories = stories,
                                activeAds = adsCampaigns.filter { it.status == "active" },
                                selectedFilter = feedFilter,
                                searchQuery = searchQuery,
                                onSelectFilter = modulesVm::setFeedFilter,
                                onSearchQueryChange = modulesVm::setSearchQuery,
                                onOpenPublisher = { publisherMode = it },
                                onOpenStoryViewer = { storyViewerIndex = it },
                                onOpenCreateStory = { showCreateStory = true },
                                onOpenSendMerit = { showSendMerit = true },
                                onOpenProfile = { navController.navigate(ProfileRoute(it)) },
                                onReact = { post, key -> modulesVm.reactToPost(post, key, me) },
                                onVotePoll = modulesVm::votePoll,
                                onOpenComments = { post ->
                                    modulesVm.selectCommentsPost(post.id)
                                    commentsPost = post
                                },
                                onSharePost = { modulesVm.sharePost(it, me) },
                                onToggleSavePost = mainVm::toggleSavePost,
                                onDeletePost = modulesVm::deletePost,
                                onReportPost = { reportPost = it }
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
                                onStartChat = { peer ->
                                    mainVm.startChatWithUser(peer) { navigateTopLevel(MessagesRoute) }
                                },
                                onOpenProfile = { navController.navigate(ProfileRoute(it)) },
                                onCreateCommunity = { kind, title, cat, desc, loc, evDate, priv ->
                                    modulesVm.createCommunity(me, kind, title, cat, desc, loc, evDate, priv)
                                },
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
                                onOpenProfile = { navController.navigate(ProfileRoute(it)) }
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
                                nightMode = nightMode,
                                language = language,
                                userPosts = userPosts,
                                receivedMerits = receivedMerits,
                                onBack = if (!isOwn) { { navController.popBackStack() } } else null,
                                onToggleNightMode = onToggleNightMode,
                                onChangeLanguage = onChangeLanguage,
                                onSignOut = onSignOut,
                                onOpenAdminPanel = { if (isAdmin) navController.navigate(AdminRoute) },
                                onUpdateProfile = mainVm::updateProfile,
                                onUpdatePrivacyAndSecurity = mainVm::updatePrivacyAndSecurity,
                                onAddAddress = mainVm::addAddress,
                                onRemoveAddress = mainVm::removeAddress,
                                onApplyReferral = mainVm::applyReferralCode,
                                onSubmitVerification = mainVm::submitVerificationRequest,
                                onDeleteAccount = { mainVm.deleteAccount(onSignOut) },
                                onSendFriendRequest = mainVm::sendFriendRequest,
                                onToggleFollow = mainVm::toggleFollow,
                                onToggleBlock = mainVm::toggleBlockUser,
                                onStartChat = { peer ->
                                    mainVm.startChatWithUser(peer) { navigateTopLevel(MessagesRoute) }
                                },
                                onOpenProfile = { navController.navigate(ProfileRoute(it)) },
                                onReact = { post, key -> modulesVm.reactToPost(post, key, me) },
                                onVotePoll = modulesVm::votePoll,
                                onOpenComments = { post ->
                                    modulesVm.selectCommentsPost(post.id)
                                    commentsPost = post
                                },
                                onSharePost = { modulesVm.sharePost(it, me) },
                                onToggleSavePost = mainVm::toggleSavePost,
                                onDeletePost = modulesVm::deletePost,
                                onReportPost = { reportPost = it }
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
                                categories = categories,
                                staticPages = staticPages,
                                onSelectHubItem = modulesVm::selectHubItem,
                                onCreateHubItem = { kind, title, cat, sum, body, loc, goal, disc, coup, url ->
                                    modulesVm.createHubItem(me, kind, title, cat, sum, body, loc, goal, disc, coup, url)
                                },
                                onAddHubEntry = { item, type, text, amt ->
                                    modulesVm.addHubEntry(item, me, type, text, amt)
                                },
                                onUpdateEntryStatus = modulesVm::updateHubEntryStatus,
                                onOpenSendMerit = { showSendMerit = true },
                                onCreateSupportTicket = { sub, cat, msg ->
                                    modulesVm.createSupportTicket(me, sub, cat, msg)
                                },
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
                                allUsers = allUsers,
                                products = products,
                                orders = orders,
                                walletTransactions = walletTransactions,
                                withdrawals = withdrawals,
                                packages = packages,
                                adsCampaigns = adsCampaigns,
                                monetizationPlans = monetizationPlans,
                                categories = categories,
                                onCreateProduct = { title, cat, desc, price, curr, cond, loc, stock ->
                                    modulesVm.createProduct(me, title, cat, desc, price, curr, cond, loc, stock)
                                },
                                onPlaceOrder = { prod, qty, addr ->
                                    modulesVm.placeOrder(me, priv, prod, qty, addr)
                                },
                                onUpdateOrderStatus = modulesVm::updateOrderStatus,
                                onClaimIncomingTransfers = modulesVm::claimIncomingTransfers,
                                onSendWalletTransfer = { rec, amt, note ->
                                    modulesVm.sendWalletTransfer(me, priv, rec, amt, note)
                                },
                                onConvertPoints = { pts -> modulesVm.convertPointsToWallet(priv, pts) },
                                onSubmitWithdrawal = { amt, method, details ->
                                    modulesVm.submitWithdrawal(me, priv, amt, method, details)
                                },
                                onCreateAdCampaign = { title, url, budget, placement ->
                                    modulesVm.createAdCampaign(me, priv, title, url, budget, placement)
                                },
                                onRequestProPackage = { pkg ->
                                    modulesVm.requestProPackage(me, priv, pkg)
                                },
                                onCreateMonetizationPlan = { title, price, perks ->
                                    modulesVm.createMonetizationPlan(me, title, price, perks)
                                },
                                onSubscribeMonetizationPlan = { plan ->
                                    modulesVm.subscribeMonetizationPlan(me, priv, plan)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<AdminRoute> {
                            if (isAdmin) {
                                val adminVm: AdminViewModel = viewModel(
                                    key = "admin_$uid",
                                    factory = viewModelFactory {
                                        initializer { AdminViewModel(adminRepo, mainVm::emitToast) }
                                    }
                                )
                                AdminPanelScreen(
                                    adminViewModel = adminVm,
                                    siteSettings = siteSettings,
                                    onBack = { navController.popBackStack() }
                                )
                            } else {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            }
                        }
                    }
                }
            }
        }
    }

    publisherMode?.let { mode ->
        PostPublisherSheet(
            currentUser = me,
            initialMode = mode,
            maxPostLength = siteSettings.maxPostLength.toInt().coerceIn(200, 5000),
            onDismiss = { publisherMode = null },
            onPublish = { type, text, mediaUrl, patternId, feeling, location, privacy, pollOpts, scheduledMillis ->
                modulesVm.createPost(me, type, text, mediaUrl, patternId, feeling, location, privacy, pollOpts, scheduledMillis)
            }
        )
    }

    commentsPost?.let { post ->
        CommentsBottomSheet(
            post = post,
            comments = activeComments,
            currentUserId = uid,
            onDismiss = {
                commentsPost = null
                modulesVm.selectCommentsPost(null)
            },
            onAddComment = { text -> modulesVm.addComment(post, me, text) },
            onLikeComment = { comment -> modulesVm.toggleCommentLike(post.id, comment) }
        )
    }

    reportPost?.let { post ->
        ReportDialog(
            targetLabel = "Post by ${post.authorName}",
            onDismiss = { reportPost = null },
            onSubmit = { reason -> modulesVm.submitReport(me, "post", post.id, reason) }
        )
    }

    storyViewerIndex?.let { startIdx ->
        if (stories.isNotEmpty()) {
            StoryViewerDialog(
                stories = stories,
                initialIndex = startIdx,
                onViewed = modulesVm::markStoryViewed,
                onDismiss = { storyViewerIndex = null }
            )
        }
    }

    if (showCreateStory) {
        CreateStorySheet(
            onDismiss = { showCreateStory = false },
            onCreateStory = { text, mediaUrl, hex -> modulesVm.createStory(me, text, mediaUrl, hex) }
        )
    }

    if (showSendMerit) {
        SendMeritDialog(
            recipients = allUsers.filter { it.userId != uid },
            remainingBalance = me.meritsBalance,
            onDismiss = { showSendMerit = false },
            onSend = { receiver, category, pts, note -> modulesVm.sendMerit(me, receiver, category, pts, note) }
        )
    }
}

private fun isRouteSelected(
    route: Any,
    currentDestination: androidx.navigation.NavDestination?
): Boolean = when (route) {
    is FeedRoute -> currentDestination?.hasRoute<FeedRoute>() == true
    is ExploreRoute -> currentDestination?.hasRoute<ExploreRoute>() == true
    is MessagesRoute -> currentDestination?.hasRoute<MessagesRoute>() == true
    is NotificationsRoute -> currentDestination?.hasRoute<NotificationsRoute>() == true
    is ProfileRoute -> currentDestination?.hasRoute<ProfileRoute>() == true
    else -> false
}
