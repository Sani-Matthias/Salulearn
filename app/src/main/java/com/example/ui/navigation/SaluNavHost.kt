package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.model.CategoryId
import com.example.ui.components.AppTab
import com.example.ui.components.AuthModalSheet
import com.example.ui.components.CategorySwitcherSheet
import com.example.ui.components.NoHeartsSheet
import com.example.ui.components.OnboardingModalSheet
import com.example.ui.components.PushPermissionSheet
import com.example.ui.components.SaluBottomNavBar
import com.example.ui.components.TopStatsBar
import com.example.ui.screens.BlogScreen
import com.example.ui.screens.ComingSoonScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White
import com.example.viewmodel.OnboardingMode
import com.example.viewmodel.SaluViewModel
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
data class ComingSoonRoute(val categoryKey: String)

@Serializable
data class LessonRoute(val lessonId: String)

@Serializable
object TrainingRoute

@Serializable
object LeaderboardRoute

@Serializable
object ShopRoute

@Serializable
object ProfileRoute

@Serializable
object BlogRoute

@Composable
fun SaluNavHost(viewModel: SaluViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val leagueStatus by viewModel.leagueStatus.collectAsStateWithLifecycle()
    val heartCountdown by viewModel.heartCountdownSeconds.collectAsStateWithLifecycle()
    val showAuthModal by viewModel.showAuthModal.collectAsStateWithLifecycle()
    val onboardingMode by viewModel.onboardingMode.collectAsStateWithLifecycle()
    val showPushModal by viewModel.showPushModal.collectAsStateWithLifecycle()
    val showCategorySheet by viewModel.showCategorySheet.collectAsStateWithLifecycle()
    val showNoHeartsModal by viewModel.showNoHeartsModal.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()

    val palette = LocalSaluPalette.current

    val isLessonOrFullScreen = destination?.hasRoute<LessonRoute>() == true ||
        destination?.hasRoute<TrainingRoute>() == true ||
        destination?.hasRoute<BlogRoute>() == true

    val isHomeRoute = destination?.hasRoute<HomeRoute>() == true
    val isComingSoonRoute = destination?.hasRoute<ComingSoonRoute>() == true
    val isHomeCategoryRoute = isHomeRoute || isComingSoonRoute

    val currentCategoryId = if (isComingSoonRoute) {
        val route = runCatching { backStackEntry?.toRoute<ComingSoonRoute>() }.getOrNull()
        CategoryId.fromKey(route?.categoryKey ?: CategoryId.LERNPFAD.routeKey)
    } else {
        CategoryId.LERNPFAD
    }

    val activeTab = when {
        destination?.hasRoute<TrainingRoute>() == true -> AppTab.TRAINING
        destination?.hasRoute<LeaderboardRoute>() == true -> AppTab.LEADERBOARD
        destination?.hasRoute<ShopRoute>() == true -> AppTab.SHOP
        destination?.hasRoute<ProfileRoute>() == true -> AppTab.PROFILE
        else -> AppTab.HOME
    }

    fun navigateToTab(tab: AppTab) {
        when (tab) {
            AppTab.HOME -> {
                navController.navigate(HomeRoute) {
                    popUpTo(HomeRoute) { inclusive = true }
                    launchSingleTop = true
                }
            }
            AppTab.TRAINING -> {
                if (profile == null) {
                    viewModel.openRegisterOnboarding()
                } else {
                    navController.navigate(TrainingRoute) {
                        launchSingleTop = true
                    }
                }
            }
            AppTab.LEADERBOARD -> {
                navController.navigate(LeaderboardRoute) {
                    popUpTo(HomeRoute) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            AppTab.SHOP -> {
                navController.navigate(ShopRoute) {
                    popUpTo(HomeRoute) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            AppTab.PROFILE -> {
                navController.navigate(ProfileRoute) {
                    popUpTo(HomeRoute) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    // Guard authenticated routes if user logs out or navigates without an account
    val isProtectedRoute = destination?.hasRoute<LessonRoute>() == true ||
        destination?.hasRoute<TrainingRoute>() == true
    LaunchedEffect(isProtectedRoute, profile) {
        if (isProtectedRoute && profile == null) {
            navController.navigate(HomeRoute) {
                popUpTo(HomeRoute) { inclusive = true }
            }
            viewModel.openRegisterOnboarding()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        val useNavigationRail = maxWidth >= 600.dp && !isLessonOrFullScreen

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = palette.background,
            topBar = {
                if (!isLessonOrFullScreen) {
                    TopStatsBar(
                        progress = progress,
                        profile = profile,
                        isHomeCategoryRoute = isHomeCategoryRoute,
                        currentCategoryId = currentCategoryId,
                        heartCountdownSeconds = heartCountdown,
                        onCategoryClick = { viewModel.openCategorySheet() },
                        onProfileClick = { navigateToTab(AppTab.PROFILE) },
                        onLoginClick = { viewModel.openAuth() }
                    )
                }
            },
            bottomBar = {
                if (!isLessonOrFullScreen && !useNavigationRail) {
                    SaluBottomNavBar(
                        activeTab = activeTab,
                        onSelectTab = ::navigateToTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = palette.background,
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = palette.primary,
                                    selectedTextColor = palette.primary,
                                    unselectedIconColor = palette.textMuted,
                                    unselectedTextColor = palette.textMuted,
                                    indicatorColor = palette.primary.copy(alpha = 0.12f)
                                ),
                                modifier = Modifier.testTag("rail_${tab.testTag}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                progress = progress,
                                onStartLesson = { lessonId ->
                                    if (profile == null) {
                                        viewModel.openRegisterOnboarding()
                                    } else if (viewModel.canStartLesson(lessonId)) {
                                        navController.navigate(LessonRoute(lessonId))
                                    }
                                }
                            )
                        }

                        composable<ComingSoonRoute> { entry ->
                            val route = entry.toRoute<ComingSoonRoute>()
                            ComingSoonScreen(
                                categoryId = CategoryId.fromKey(route.categoryKey),
                                onBackHome = {
                                    navController.navigate(HomeRoute) {
                                        popUpTo(HomeRoute) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable<LessonRoute> { entry ->
                            val route = entry.toRoute<LessonRoute>()
                            LessonScreen(
                                lessonId = route.lessonId,
                                progress = progress,
                                onComplete = { id, xp ->
                                    viewModel.completeLesson(id, xp)
                                },
                                onHeartLost = { viewModel.loseHeart() },
                                onExit = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable<TrainingRoute> {
                            TrainingScreen(
                                progress = progress,
                                onXpEarned = { xp -> viewModel.addTrainingXp(xp) },
                                onExit = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable<LeaderboardRoute> {
                            LeaderboardScreen(
                                progress = progress,
                                profile = profile,
                                leagueStatus = leagueStatus,
                                entries = leaderboard
                            )
                        }

                        composable<ShopRoute> {
                            ShopScreen(
                                progress = progress,
                                profile = profile,
                                onProClick = { viewModel.onProUpgradeClicked() },
                                onPurchase = { item -> viewModel.purchaseShopItem(item) },
                                onEquip = { type, id -> viewModel.equipShopItem(type, id) }
                            )
                        }

                        composable<ProfileRoute> {
                            ProfileScreen(
                                progress = progress,
                                profile = profile,
                                onShowAuth = { viewModel.openAuth() },
                                onUpdateName = { newName -> viewModel.updateDisplayName(newName) },
                                onUpdateAvatar = { uri -> viewModel.updateAvatarUri(uri) },
                                onOpenBlog = { navController.navigate(BlogRoute) },
                                onOpenShop = { navigateToTab(AppTab.SHOP) },
                                onLogout = { viewModel.signOut() }
                            )
                        }

                        composable<BlogRoute> {
                            BlogScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }

        // Category Switcher Sheet
        if (showCategorySheet) {
            CategorySwitcherSheet(
                currentCategoryId = currentCategoryId,
                onSelectCategory = { selected ->
                    viewModel.closeCategorySheet()
                    if (selected == CategoryId.LERNPFAD) {
                        navController.navigate(HomeRoute) {
                            popUpTo(HomeRoute) { inclusive = true }
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate(ComingSoonRoute(selected.routeKey)) {
                            popUpTo(HomeRoute) { saveState = false }
                            launchSingleTop = true
                        }
                    }
                },
                onDismiss = { viewModel.closeCategorySheet() }
            )
        }

        // Out of hearts: close automatically once a heart has regenerated
        LaunchedEffect(showNoHeartsModal, progress.hearts) {
            if (showNoHeartsModal && progress.hearts > 0) viewModel.closeNoHeartsModal()
        }

        if (showNoHeartsModal) {
            val inLesson = destination?.hasRoute<LessonRoute>() == true
            NoHeartsSheet(
                countdownSeconds = heartCountdown,
                coins = progress.coins,
                onBuyRefill = { viewModel.buyHeartRefill() },
                onGetPro = {
                    viewModel.closeNoHeartsModal()
                    if (inLesson) navController.popBackStack()
                    navigateToTab(AppTab.SHOP)
                },
                onDismiss = {
                    viewModel.closeNoHeartsModal()
                    // Without hearts the lesson cannot continue
                    if (inLesson && progress.hearts <= 0) navController.popBackStack()
                }
            )
        }

        // Auth Modal Sheet
        if (showAuthModal) {
            AuthModalSheet(
                onDismiss = { viewModel.closeAuth() },
                onLogin = { email -> viewModel.signIn(email) },
                onGoogleSignIn = { viewModel.signInWithGoogle() },
                onSwitchToRegister = { viewModel.openRegisterOnboarding() }
            )
        }

        // Onboarding Wizard Sheet
        onboardingMode?.let { mode ->
            OnboardingModalSheet(
                mode = mode,
                onDismiss = if (mode == OnboardingMode.REGISTER) {
                    { viewModel.closeOnboarding() }
                } else {
                    null
                },
                onRegisterComplete = { email, displayName, experience, source ->
                    viewModel.signUp(
                        email = email,
                        displayName = displayName,
                        experienceLevel = experience,
                        signupSource = source
                    )
                },
                onCompleteExisting = { experience, source ->
                    viewModel.completeOnboarding(experience, source)
                }
            )
        }

        // Push Notification Permission Sheet
        if (showPushModal) {
            PushPermissionSheet(
                onResult = { granted, isLater ->
                    viewModel.updatePushPermission(granted = granted, isLater = isLater)
                }
            )
        }

        // Toast notification overlay
        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
        ) {
            toast?.let { t ->
                Surface(
                    color = if (t.isSuccess) Color(0xFF1F2937) else palette.primaryDark,
                    shadowElevation = 6.dp,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                        Text(
                            text = t.text,
                            color = White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
