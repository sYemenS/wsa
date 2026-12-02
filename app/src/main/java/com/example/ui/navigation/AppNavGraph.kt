package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.di.AppContainer
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.cards.CardsScreen
import com.example.ui.cards.CardsViewModel
import com.example.ui.chat.ChatScreen
import com.example.ui.chat.ChatViewModel
import com.example.ui.conversations.ConversationsScreen
import com.example.ui.conversations.ConversationsViewModel
import com.example.ui.pairs.PairsScreen
import com.example.ui.pairs.PairsViewModel
import com.example.ui.profile.ProfileScreen
import com.example.ui.profile.ProfileViewModel
import com.example.ui.registration.RegistrationScreen
import com.example.ui.registration.RegistrationViewModel
import com.example.ui.settings.EditProfileScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import com.example.ui.splash.SplashScreen
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VibrantOrange

object AppRoutes {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val REGISTRATION = "registration?email={email}&password={password}"
    const val CARDS = "cards"
    const val PAIRS = "pairs"
    const val CONVERSATIONS = "conversations"
    const val SETTINGS = "settings"
    const val CHAT = "chat/{conversationId}"
    const val PROFILE = "profile/{userId}?showChatFab={showChatFab}"
    const val EDIT_PROFILE = "edit_profile"

    fun registration(email: String, password: String): String =
        "registration?email=${Uri.encode(email)}&password=${Uri.encode(password)}"

    fun chat(conversationId: String): String = "chat/${Uri.encode(conversationId)}"

    fun profile(userId: String, showChatFab: Boolean): String =
        "profile/${Uri.encode(userId)}?showChatFab=$showChatFab"
}

private data class MainNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainTabs = listOf(
    MainNavTab(
        route = AppRoutes.CARDS,
        labelRes = R.string.nav_cards,
        selectedIcon = Icons.Rounded.Style,
        unselectedIcon = Icons.Outlined.Style,
        testTag = "nav_tab_cards"
    ),
    MainNavTab(
        route = AppRoutes.PAIRS,
        labelRes = R.string.nav_pairs,
        selectedIcon = Icons.Rounded.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_tab_pairs"
    ),
    MainNavTab(
        route = AppRoutes.CONVERSATIONS,
        labelRes = R.string.nav_chats,
        selectedIcon = Icons.Rounded.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        testTag = "nav_tab_chats"
    ),
    MainNavTab(
        route = AppRoutes.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings"
    )
)

@Composable
fun AppNavGraph(
    container: AppContainer
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showMainChrome = currentRoute in mainTabs.map { it.route }

    val unreadCount by container.conversationsRepository
        .observeTotalUnreadCount()
        .collectAsStateWithLifecycle(initialValue = 0)

    fun selectMainTab(route: String) {
        navController.navigate(route) {
            popUpTo(AppRoutes.CARDS) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToAuthRoot() {
        navController.navigate(AppRoutes.AUTH) {
            popUpTo(navController.graph.findStartDestination().id) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    fun navigateToMainRoot() {
        navController.navigate(AppRoutes.CARDS) {
            popUpTo(navController.graph.findStartDestination().id) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidian)
    ) {
        val useNavRail = showMainChrome && maxWidth >= 720.dp

        Scaffold(
            containerColor = DeepObsidian,
            contentWindowInsets = if (showMainChrome) WindowInsets.statusBars else WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showMainChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = DarkSurface,
                        tonalElevation = 0.dp
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectMainTab(tab.route) },
                                icon = {
                                    NavTabIcon(
                                        tab = tab,
                                        selected = selected,
                                        unreadCount = unreadCount
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = VibrantOrange,
                                    indicatorColor = ElectricPurple,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = DarkSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectMainTab(tab.route) },
                                icon = {
                                    NavTabIcon(
                                        tab = tab,
                                        selected = selected,
                                        unreadCount = unreadCount
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = VibrantOrange,
                                    indicatorColor = ElectricPurple,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.SPLASH
                    ) {
                        composable(AppRoutes.SPLASH) {
                            SplashScreen(
                                container = container,
                                onNavigateToAuth = ::navigateToAuthRoot,
                                onNavigateToMain = ::navigateToMainRoot
                            )
                        }

                        composable(AppRoutes.AUTH) {
                            val vm: AuthViewModel = viewModel(
                                factory = AuthViewModel.Factory(container.authRepository)
                            )
                            AuthScreen(
                                viewModel = vm,
                                onNavigateToMain = ::navigateToMainRoot,
                                onNavigateToRegistration = { email, password ->
                                    navController.navigate(AppRoutes.registration(email, password))
                                }
                            )
                        }

                        composable(
                            route = AppRoutes.REGISTRATION,
                            arguments = listOf(
                                navArgument("email") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                },
                                navArgument("password") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                }
                            )
                        ) { entry ->
                            val email = Uri.decode(entry.arguments?.getString("email").orEmpty())
                            val password = Uri.decode(entry.arguments?.getString("password").orEmpty())
                            val vm: RegistrationViewModel = viewModel(
                                factory = RegistrationViewModel.Factory(
                                    initialEmail = email,
                                    initialPassword = password,
                                    authRepository = container.authRepository,
                                    settingsRepository = container.settingsRepository
                                )
                            )
                            RegistrationScreen(
                                viewModel = vm,
                                onBackToAuth = { navController.popBackStack() },
                                onRegistrationFinished = ::navigateToMainRoot
                            )
                        }

                        composable(AppRoutes.CARDS) {
                            val vm: CardsViewModel = viewModel(
                                factory = CardsViewModel.Factory(
                                    cardsRepository = container.cardsRepository,
                                    pairsRepository = container.pairsRepository,
                                    authRepository = container.authRepository
                                )
                            )
                            CardsScreen(
                                viewModel = vm,
                                onOpenProfile = { userId ->
                                    navController.navigate(AppRoutes.profile(userId, showChatFab = false))
                                },
                                onOpenChat = { conversationId ->
                                    navController.navigate(AppRoutes.chat(conversationId))
                                }
                            )
                        }

                        composable(AppRoutes.PAIRS) {
                            val vm: PairsViewModel = viewModel(
                                factory = PairsViewModel.Factory(container.pairsRepository)
                            )
                            PairsScreen(
                                viewModel = vm,
                                onOpenPairProfile = { userId ->
                                    navController.navigate(AppRoutes.profile(userId, showChatFab = true))
                                },
                                onOpenChat = { conversationId ->
                                    navController.navigate(AppRoutes.chat(conversationId))
                                }
                            )
                        }

                        composable(AppRoutes.CONVERSATIONS) {
                            val vm: ConversationsViewModel = viewModel(
                                factory = ConversationsViewModel.Factory(
                                    container.conversationsRepository
                                )
                            )
                            ConversationsScreen(
                                viewModel = vm,
                                onOpenChat = { conversationId ->
                                    navController.navigate(AppRoutes.chat(conversationId))
                                }
                            )
                        }

                        composable(AppRoutes.SETTINGS) {
                            val vm: SettingsViewModel = viewModel(
                                factory = SettingsViewModel.Factory(
                                    settingsRepository = container.settingsRepository,
                                    authRepository = container.authRepository
                                )
                            )
                            SettingsScreen(
                                viewModel = vm,
                                onOpenEditProfile = {
                                    navController.navigate(AppRoutes.EDIT_PROFILE)
                                },
                                onSignedOut = ::navigateToAuthRoot
                            )
                        }

                        composable(AppRoutes.EDIT_PROFILE) {
                            val vm: SettingsViewModel = viewModel(
                                factory = SettingsViewModel.Factory(
                                    settingsRepository = container.settingsRepository,
                                    authRepository = container.authRepository
                                )
                            )
                            EditProfileScreen(
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                                onAccountDeleted = ::navigateToAuthRoot
                            )
                        }

                        composable(
                            route = AppRoutes.CHAT,
                            arguments = listOf(
                                navArgument("conversationId") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val conversationId = Uri.decode(
                                entry.arguments?.getString("conversationId").orEmpty()
                            )
                            val vm: ChatViewModel = viewModel(
                                key = "chat_$conversationId",
                                factory = ChatViewModel.Factory(
                                    conversationId = conversationId,
                                    chatRepository = container.chatRepository,
                                    profileRepository = container.profileRepository,
                                    settingsRepository = container.settingsRepository
                                )
                            )
                            ChatScreen(
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                                onOpenPartnerProfile = { partnerId ->
                                    navController.navigate(
                                        AppRoutes.profile(partnerId, showChatFab = false)
                                    )
                                }
                            )
                        }

                        composable(
                            route = AppRoutes.PROFILE,
                            arguments = listOf(
                                navArgument("userId") { type = NavType.StringType },
                                navArgument("showChatFab") {
                                    type = NavType.BoolType
                                    defaultValue = false
                                }
                            )
                        ) { entry ->
                            val userId = Uri.decode(entry.arguments?.getString("userId").orEmpty())
                            val showChatFab = entry.arguments?.getBoolean("showChatFab") ?: false
                            val vm: ProfileViewModel = viewModel(
                                key = "profile_$userId",
                                factory = ProfileViewModel.Factory(
                                    userId = userId,
                                    profileRepository = container.profileRepository,
                                    pairsRepository = container.pairsRepository
                                )
                            )
                            ProfileScreen(
                                viewModel = vm,
                                showChatFab = showChatFab,
                                onBack = { navController.popBackStack() },
                                onOpenChat = { conversationId ->
                                    navController.navigate(AppRoutes.chat(conversationId)) {
                                        popUpTo(AppRoutes.PROFILE) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(
    tab: MainNavTab,
    selected: Boolean,
    unreadCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab.route == AppRoutes.CONVERSATIONS && unreadCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = VibrantOrange,
                    contentColor = Color.White
                ) {
                    Text(
                        text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(tab.labelRes)
            )
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(tab.labelRes)
        )
    }
}
