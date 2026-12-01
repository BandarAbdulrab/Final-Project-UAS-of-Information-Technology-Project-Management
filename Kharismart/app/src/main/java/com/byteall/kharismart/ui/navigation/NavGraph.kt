package com.byteall.kharismart.ui.navigation

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.byteall.kharismart.KharismartApp
import com.byteall.kharismart.R
import com.byteall.kharismart.session.AppSession
import com.byteall.kharismart.session.UserRole
import com.byteall.kharismart.ui.analytics.AnalyticsScreen
import com.byteall.kharismart.ui.backup.BackupScreen
import com.byteall.kharismart.ui.common.KharisHeaderGradient
import com.byteall.kharismart.ui.common.LocalOpenDrawer
import com.byteall.kharismart.ui.common.PlaceholderScreen
import com.byteall.kharismart.ui.debt.DebtListScreen
import com.byteall.kharismart.ui.finance.ManualFinanceScreen
import com.byteall.kharismart.ui.history.HistoryScreen
import com.byteall.kharismart.ui.inventory.ProductListScreen
import com.byteall.kharismart.ui.lock.LockScreen
import com.byteall.kharismart.ui.pos.PosScreen
import com.byteall.kharismart.ui.settings.SettingsScreen
import com.byteall.kharismart.ui.theme.KharisBackground
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisCyanDark
import com.byteall.kharismart.ui.theme.KharisCyanSoft
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.ui.users.UserManagementScreen
import com.byteall.kharismart.util.security.InactivityWatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val MIGRATED_HEADER_ROUTES =
        setOf(
                Routes.POS,
                Routes.INVENTORY,
                Routes.DEBTS,
                Routes.HISTORY,
                Routes.FINANCE,
                Routes.ANALYTICS,
                Routes.USERS,
                Routes.SETTINGS,
                Routes.BACKUP
        )

@Composable
fun KharismartRoot() {
        val currentUser by AppSession.currentUser.collectAsStateWithLifecycle()
        Surface(modifier = Modifier.fillMaxSize(), color = KharisBackground) {
                if (currentUser == null) {
                        LockScreen()
                } else {
                        MainAppShell()
                }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell() {
        val currentUser by AppSession.currentUser.collectAsStateWithLifecycle()
        val currentUserRole = currentUser?.role
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: Routes.POS

        val visibleDestinations =
                APP_DESTINATIONS.filter { destination ->
                        !destination.adminOnly || currentUserRole == UserRole.ADMIN
                }

        val context = LocalContext.current
        val settingsRepository =
                remember(context) {
                        (context.applicationContext as? KharismartApp)
                                ?.container
                                ?.settingsRepository
                }
        val autoLockMinutes by
                remember(settingsRepository) {
                                settingsRepository?.observeSettings()?.map {
                                        it.autoLockMinutes.coerceIn(1, 60)
                                }
                                        ?: flowOf(5)
                        }
                        .collectAsStateWithLifecycle(initialValue = 5)

        LaunchedEffect(currentUser?.userId, autoLockMinutes) {
                InactivityWatcher.recordInteraction()
                val timeoutMs = autoLockMinutes * 60_000L
                while (true) {
                        delay(1_000L)
                        val elapsed =
                                SystemClock.elapsedRealtime() -
                                        InactivityWatcher.lastInteractionElapsedMs
                        if (elapsed >= timeoutMs) {
                                AppSession.signOut()
                                break
                        }
                }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp

                if (isWideScreen) {
                        Row(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .background(KharisBackground)
                                                .safeDrawingPadding()
                        ) {
                                NavigationRail(
                                        containerColor = KharisSurface,
                                        modifier = Modifier.fillMaxHeight()
                                ) {
                                        Column(
                                                modifier =
                                                        Modifier.fillMaxHeight()
                                                                .verticalScroll(
                                                                        rememberScrollState()
                                                                )
                                                                .padding(vertical = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                                visibleDestinations.forEach { dest ->
                                                        NavigationRailItem(
                                                                selected =
                                                                        currentRoute == dest.route,
                                                                onClick = {
                                                                        navigateTopLevel(
                                                                                navController,
                                                                                dest.route
                                                                        )
                                                                },
                                                                icon = {
                                                                        Icon(
                                                                                imageVector =
                                                                                        dest.icon,
                                                                                contentDescription =
                                                                                        stringResource(
                                                                                                dest.labelRes
                                                                                        )
                                                                        )
                                                                },
                                                                label = {
                                                                        Text(
                                                                                text =
                                                                                        stringResource(
                                                                                                dest.labelRes
                                                                                        ),
                                                                                maxLines = 1,
                                                                                overflow =
                                                                                        TextOverflow
                                                                                                .Ellipsis
                                                                        )
                                                                },
                                                                colors =
                                                                        NavigationRailItemDefaults
                                                                                .colors(
                                                                                        selectedIconColor =
                                                                                                KharisCyanDark,
                                                                                        selectedTextColor =
                                                                                                KharisCyanDark,
                                                                                        indicatorColor =
                                                                                                KharisCyanSoft,
                                                                                        unselectedIconColor =
                                                                                                KharisTextSecondary,
                                                                                        unselectedTextColor =
                                                                                                KharisTextSecondary
                                                                                )
                                                        )
                                                }
                                                HorizontalDivider(
                                                        color = KharisBorder,
                                                        modifier =
                                                                Modifier.padding(vertical = 8.dp)
                                                                        .width(48.dp)
                                                )
                                                NavigationRailItem(
                                                        selected = false,
                                                        onClick = { AppSession.signOut() },
                                                        icon = {
                                                                Icon(
                                                                        imageVector =
                                                                                Icons.Default.Lock,
                                                                        contentDescription =
                                                                                stringResource(
                                                                                        R.string
                                                                                                .nav_lock
                                                                                ),
                                                                        tint = KharisRed
                                                                )
                                                        },
                                                        label = {
                                                                Text(
                                                                        text =
                                                                                stringResource(
                                                                                        R.string
                                                                                                .nav_lock
                                                                                ),
                                                                        color = KharisRed,
                                                                        maxLines = 1
                                                                )
                                                        }
                                                )
                                        }
                                }

                                Box(
                                        modifier =
                                                Modifier.width(1.dp)
                                                        .fillMaxHeight()
                                                        .background(KharisBorder)
                                )

                                CompositionLocalProvider(LocalOpenDrawer provides null) {
                                        KharismartNavHost(
                                                navController = navController,
                                                modifier = Modifier.weight(1f)
                                        )
                                }
                        }
                } else {
                        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                        val scope = rememberCoroutineScope()
                        val activeLabelRes =
                                visibleDestinations.find { it.route == currentRoute }?.labelRes
                                        ?: R.string.app_name
                        val screenOwnsHeader = currentRoute in MIGRATED_HEADER_ROUTES

                        ModalNavigationDrawer(
                                drawerState = drawerState,
                                drawerContent = {
                                        ModalDrawerSheet(
                                                drawerContainerColor = KharisSurface,
                                                drawerShape =
                                                        RoundedCornerShape(
                                                                topEnd = 24.dp,
                                                                bottomEnd = 24.dp
                                                        ),
                                                modifier = Modifier.width(290.dp)
                                        ) {
                                                Column(
                                                        modifier =
                                                                Modifier.fillMaxHeight()
                                                                        .verticalScroll(
                                                                                rememberScrollState()
                                                                        )
                                                ) {
                                                        Box(
                                                                modifier =
                                                                        Modifier.fillMaxWidth()
                                                                                .background(
                                                                                        KharisHeaderGradient
                                                                                )
                                                                                .statusBarsPadding()
                                                                                .padding(
                                                                                        horizontal =
                                                                                                20.dp,
                                                                                        vertical =
                                                                                                20.dp
                                                                                )
                                                        ) {
                                                                Column {
                                                                        Text(
                                                                                text =
                                                                                        stringResource(
                                                                                                        R.string
                                                                                                                .app_name
                                                                                                )
                                                                                                .uppercase(),
                                                                                style =
                                                                                        MaterialTheme
                                                                                                .typography
                                                                                                .titleLarge,
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .ExtraBold,
                                                                                color = Color.White
                                                                        )
                                                                        currentUser?.let { user ->
                                                                                Spacer(
                                                                                        modifier =
                                                                                                Modifier.height(
                                                                                                        6.dp
                                                                                                )
                                                                                )
                                                                                Text(
                                                                                        text =
                                                                                                user.name,
                                                                                        style =
                                                                                                MaterialTheme
                                                                                                        .typography
                                                                                                        .titleMedium,
                                                                                        color =
                                                                                                Color.White,
                                                                                        fontWeight =
                                                                                                FontWeight
                                                                                                        .SemiBold
                                                                                )
                                                                                Spacer(
                                                                                        modifier =
                                                                                                Modifier.height(
                                                                                                        4.dp
                                                                                                )
                                                                                )
                                                                                Surface(
                                                                                        shape =
                                                                                                CircleShape,
                                                                                        color =
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.22f
                                                                                                        )
                                                                                ) {
                                                                                        Text(
                                                                                                text =
                                                                                                        stringResource(
                                                                                                                        if (user.role ==
                                                                                                                                        UserRole.ADMIN
                                                                                                                        )
                                                                                                                                R.string
                                                                                                                                        .role_admin
                                                                                                                        else
                                                                                                                                R.string
                                                                                                                                        .role_cashier
                                                                                                                )
                                                                                                                .uppercase(),
                                                                                                style =
                                                                                                        MaterialTheme
                                                                                                                .typography
                                                                                                                .labelSmall,
                                                                                                fontWeight =
                                                                                                        FontWeight
                                                                                                                .Bold,
                                                                                                color =
                                                                                                        Color.White,
                                                                                                modifier =
                                                                                                        Modifier.padding(
                                                                                                                horizontal =
                                                                                                                        10.dp,
                                                                                                                vertical =
                                                                                                                        3.dp
                                                                                                        )
                                                                                        )
                                                                                }
                                                                        }
                                                                }
                                                        }

                                                        Column(
                                                                modifier =
                                                                        Modifier.padding(
                                                                                horizontal = 14.dp,
                                                                                vertical = 14.dp
                                                                        ),
                                                                verticalArrangement =
                                                                        Arrangement.spacedBy(8.dp)
                                                        ) {
                                                                visibleDestinations.forEach { dest
                                                                        ->
                                                                        val isSelected =
                                                                                currentRoute ==
                                                                                        dest.route
                                                                        Surface(
                                                                                onClick = {
                                                                                        scope
                                                                                                .launch {
                                                                                                        drawerState
                                                                                                                .close()
                                                                                                }
                                                                                        navigateTopLevel(
                                                                                                navController,
                                                                                                dest.route
                                                                                        )
                                                                                },
                                                                                shape =
                                                                                        RoundedCornerShape(
                                                                                                12.dp
                                                                                        ),
                                                                                color =
                                                                                        if (isSelected
                                                                                        )
                                                                                                KharisCyanSoft
                                                                                        else
                                                                                                KharisSurface,
                                                                                border =
                                                                                        BorderStroke(
                                                                                                1.dp,
                                                                                                if (isSelected
                                                                                                )
                                                                                                        KharisCyanStart
                                                                                                else
                                                                                                        KharisBorder
                                                                                        ),
                                                                                modifier =
                                                                                        Modifier.fillMaxWidth()
                                                                        ) {
                                                                                Row(
                                                                                        modifier =
                                                                                                Modifier.fillMaxWidth()
                                                                                                        .padding(
                                                                                                                horizontal =
                                                                                                                        14.dp,
                                                                                                                vertical =
                                                                                                                        12.dp
                                                                                                        ),
                                                                                        verticalAlignment =
                                                                                                Alignment
                                                                                                        .CenterVertically,
                                                                                        horizontalArrangement =
                                                                                                Arrangement
                                                                                                        .spacedBy(
                                                                                                                12.dp
                                                                                                        )
                                                                                ) {
                                                                                        Icon(
                                                                                                imageVector =
                                                                                                        dest.icon,
                                                                                                contentDescription =
                                                                                                        null,
                                                                                                tint =
                                                                                                        if (isSelected
                                                                                                        )
                                                                                                                KharisCyanDark
                                                                                                        else
                                                                                                                KharisTextSecondary,
                                                                                                modifier =
                                                                                                        Modifier.size(
                                                                                                                20.dp
                                                                                                        )
                                                                                        )
                                                                                        Text(
                                                                                                text =
                                                                                                        stringResource(
                                                                                                                dest.labelRes
                                                                                                        ),
                                                                                                style =
                                                                                                        MaterialTheme
                                                                                                                .typography
                                                                                                                .bodyLarge,
                                                                                                fontWeight =
                                                                                                        if (isSelected
                                                                                                        )
                                                                                                                FontWeight
                                                                                                                        .Bold
                                                                                                        else
                                                                                                                FontWeight
                                                                                                                        .Medium,
                                                                                                color =
                                                                                                        if (isSelected
                                                                                                        )
                                                                                                                KharisCyanDark
                                                                                                        else
                                                                                                                KharisTextPrimary
                                                                                        )
                                                                                }
                                                                        }
                                                                }

                                                                HorizontalDivider(
                                                                        color = KharisBorder,
                                                                        modifier =
                                                                                Modifier.padding(
                                                                                        vertical =
                                                                                                6.dp
                                                                                )
                                                                )

                                                                Surface(
                                                                        onClick = {
                                                                                scope.launch {
                                                                                        drawerState
                                                                                                .close()
                                                                                }
                                                                                AppSession.signOut()
                                                                        },
                                                                        shape =
                                                                                RoundedCornerShape(
                                                                                        12.dp
                                                                                ),
                                                                        color =
                                                                                KharisRedContainer
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.55f
                                                                                        ),
                                                                        border =
                                                                                BorderStroke(
                                                                                        1.dp,
                                                                                        KharisRed
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.35f
                                                                                                )
                                                                                ),
                                                                        modifier =
                                                                                Modifier.fillMaxWidth()
                                                                ) {
                                                                        Row(
                                                                                modifier =
                                                                                        Modifier.fillMaxWidth()
                                                                                                .padding(
                                                                                                        horizontal =
                                                                                                                14.dp,
                                                                                                        vertical =
                                                                                                                12.dp
                                                                                                ),
                                                                                verticalAlignment =
                                                                                        Alignment
                                                                                                .CenterVertically,
                                                                                horizontalArrangement =
                                                                                        Arrangement
                                                                                                .spacedBy(
                                                                                                        12.dp
                                                                                                )
                                                                        ) {
                                                                                Icon(
                                                                                        imageVector =
                                                                                                Icons.Default
                                                                                                        .Lock,
                                                                                        contentDescription =
                                                                                                null,
                                                                                        tint =
                                                                                                KharisRed,
                                                                                        modifier =
                                                                                                Modifier.size(
                                                                                                        20.dp
                                                                                                )
                                                                                )
                                                                                Text(
                                                                                        text =
                                                                                                stringResource(
                                                                                                        R.string
                                                                                                                .nav_lock
                                                                                                ),
                                                                                        style =
                                                                                                MaterialTheme
                                                                                                        .typography
                                                                                                        .bodyLarge,
                                                                                        fontWeight =
                                                                                                FontWeight
                                                                                                        .Bold,
                                                                                        color =
                                                                                                KharisRed
                                                                                )
                                                                        }
                                                                }
                                                        }
                                                }
                                        }
                                }
                        ) {
                                val openDrawerAction: () -> Unit = {
                                        scope.launch { drawerState.open() }
                                }
                                CompositionLocalProvider(
                                        LocalOpenDrawer provides openDrawerAction
                                ) {
                                        if (screenOwnsHeader) {
                                                KharismartNavHost(
                                                        navController = navController,
                                                        modifier = Modifier.fillMaxSize()
                                                )
                                        } else {
                                                Scaffold(
                                                        containerColor = KharisBackground,
                                                        topBar = {
                                                                TopAppBar(
                                                                        title = {
                                                                                Text(
                                                                                        text =
                                                                                                stringResource(
                                                                                                        activeLabelRes
                                                                                                ),
                                                                                        fontWeight =
                                                                                                FontWeight
                                                                                                        .Bold,
                                                                                        color =
                                                                                                Color.White
                                                                                )
                                                                        },
                                                                        navigationIcon = {
                                                                                IconButton(
                                                                                        onClick =
                                                                                                openDrawerAction
                                                                                ) {
                                                                                        Icon(
                                                                                                imageVector =
                                                                                                        Icons.Default
                                                                                                                .Menu,
                                                                                                contentDescription =
                                                                                                        stringResource(
                                                                                                                R.string
                                                                                                                        .nav_open_drawer_cd
                                                                                                        ),
                                                                                                tint =
                                                                                                        Color.White
                                                                                        )
                                                                                }
                                                                        },
                                                                        colors =
                                                                                TopAppBarDefaults
                                                                                        .topAppBarColors(
                                                                                                containerColor =
                                                                                                        KharisCyanStart,
                                                                                                titleContentColor =
                                                                                                        Color.White,
                                                                                                navigationIconContentColor =
                                                                                                        Color.White
                                                                                        )
                                                                )
                                                        }
                                                ) { innerPadding ->
                                                        KharismartNavHost(
                                                                navController = navController,
                                                                modifier =
                                                                        Modifier.padding(
                                                                                innerPadding
                                                                        )
                                                        )
                                                }
                                        }
                                }
                        }
                }
        }
}

@Composable
private fun KharismartNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
        NavHost(
                navController = navController,
                startDestination = Routes.POS,
                modifier = modifier.fillMaxSize()
        ) {
                APP_DESTINATIONS.forEach { dest ->
                        composable(dest.route) { RenderScreenContent(route = dest.route) }
                }
        }
}

@Composable
fun RenderScreenContent(route: String) {
        val currentUser by AppSession.currentUser.collectAsStateWithLifecycle()
        val currentUserRole = currentUser?.role
        if (!Routes.isRouteAllowed(route, currentUserRole)) {
                PlaceholderScreen(
                        title = stringResource(R.string.access_denied_title),
                        subtitle = stringResource(R.string.access_denied_message)
                )
        } else {
                when (route) {
                        Routes.POS -> PosScreen()
                        Routes.HISTORY -> HistoryScreen()
                        Routes.INVENTORY -> ProductListScreen()
                        Routes.DEBTS -> DebtListScreen()
                        Routes.FINANCE -> ManualFinanceScreen()
                        Routes.ANALYTICS -> AnalyticsScreen()
                        Routes.USERS -> UserManagementScreen()
                        Routes.SETTINGS -> SettingsScreen()
                        Routes.BACKUP -> BackupScreen()
                        else -> {
                                val currentDest = APP_DESTINATIONS.find { it.route == route }
                                val title =
                                        if (currentDest != null)
                                                stringResource(currentDest.labelRes)
                                        else route
                                PlaceholderScreen(
                                        title = title,
                                        subtitle =
                                                stringResource(
                                                        R.string.placeholder_under_construction
                                                )
                                )
                        }
                }
        }
}

private fun navigateTopLevel(navController: NavHostController, route: String) {
        AppSession.touch()
        navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
        }
}
