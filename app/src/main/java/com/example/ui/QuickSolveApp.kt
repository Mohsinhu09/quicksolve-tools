package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.InfoPage
import com.example.model.ToolCatalog
import com.example.model.ToolId
import com.example.ui.components.ToolTopBar
import com.example.ui.screens.AgeCalculatorScreen
import com.example.ui.screens.BmiCalculatorScreen
import com.example.ui.screens.CharacterCounterScreen
import com.example.ui.screens.DateCalculatorScreen
import com.example.ui.screens.DiscountCalculatorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoPagesScreen
import com.example.ui.screens.LoanCalculatorScreen
import com.example.ui.screens.PercentageCalculatorScreen
import com.example.ui.screens.TipCalculatorScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.screens.WordCounterScreen
import com.example.ui.theme.Navy900
import com.example.ui.theme.Sky100

sealed interface AppScreen {
    data object Home : AppScreen
    data class Tool(val toolId: ToolId) : AppScreen
    data class Info(val page: InfoPage) : AppScreen
}

@Composable
fun QuickSolveApp() {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }

    if (currentScreen !is AppScreen.Home) {
        BackHandler {
            currentScreen = AppScreen.Home
        }
    }

    val isTopLevel = currentScreen is AppScreen.Home || currentScreen is AppScreen.Info

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            when (val screen = currentScreen) {
                is AppScreen.Home -> Unit
                is AppScreen.Tool -> {
                    val tool = remember(screen.toolId) { ToolCatalog.getById(screen.toolId) }
                    ToolTopBar(
                        title = tool.title,
                        subtitle = tool.category.label,
                        onBack = { currentScreen = AppScreen.Home },
                    )
                }
                is AppScreen.Info -> {
                    ToolTopBar(
                        title = screen.page.title,
                        subtitle = "QuickSolve Tools",
                        onBack = { currentScreen = AppScreen.Home },
                    )
                }
            }
        },
        bottomBar = {
            if (isTopLevel) {
                QuickSolveBottomBar(
                    currentScreen = currentScreen,
                    onNavigate = { currentScreen = it },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (val screen = currentScreen) {
                is AppScreen.Home -> {
                    HomeScreen(
                        onSelectTool = { toolId -> currentScreen = AppScreen.Tool(toolId) },
                        onOpenInfoPage = { page -> currentScreen = AppScreen.Info(page) },
                    )
                }

                is AppScreen.Info -> {
                    InfoPagesScreen(
                        currentPage = screen.page,
                        onSelectPage = { page -> currentScreen = AppScreen.Info(page) },
                    )
                }

                is AppScreen.Tool -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .imePadding()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        when (screen.toolId) {
                            ToolId.AGE -> AgeCalculatorScreen()
                            ToolId.PERCENTAGE -> PercentageCalculatorScreen()
                            ToolId.BMI -> BmiCalculatorScreen()
                            ToolId.WORD_COUNTER -> WordCounterScreen()
                            ToolId.CHARACTER_COUNTER -> CharacterCounterScreen()
                            ToolId.DATE -> DateCalculatorScreen()
                            ToolId.LOAN -> LoanCalculatorScreen()
                            ToolId.DISCOUNT -> DiscountCalculatorScreen()
                            ToolId.UNIT_CONVERTER -> UnitConverterScreen()
                            ToolId.TIP -> TipCalculatorScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSolveBottomBar(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
) {
    val activeInfoPage = (currentScreen as? AppScreen.Info)?.page
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        val navColors = NavigationBarItemDefaults.colors(
            selectedIconColor = Navy900,
            selectedTextColor = Navy900,
            indicatorColor = Sky100,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        NavigationBarItem(
            selected = currentScreen is AppScreen.Home,
            onClick = { onNavigate(AppScreen.Home) },
            icon = {
                Icon(
                    imageVector = if (currentScreen is AppScreen.Home) Icons.Rounded.Calculate else Icons.Outlined.Calculate,
                    contentDescription = "Tools",
                )
            },
            label = { Text("Tools") },
            colors = navColors,
            modifier = Modifier.testTag("nav_tools"),
        )

        NavigationBarItem(
            selected = activeInfoPage == InfoPage.ABOUT_US,
            onClick = { onNavigate(AppScreen.Info(InfoPage.ABOUT_US)) },
            icon = {
                Icon(
                    imageVector = if (activeInfoPage == InfoPage.ABOUT_US) Icons.Rounded.Info else Icons.Outlined.Info,
                    contentDescription = "About Us",
                )
            },
            label = { Text("About") },
            colors = navColors,
            modifier = Modifier.testTag("nav_about"),
        )

        NavigationBarItem(
            selected = activeInfoPage == InfoPage.CONTACT_US,
            onClick = { onNavigate(AppScreen.Info(InfoPage.CONTACT_US)) },
            icon = {
                Icon(
                    imageVector = if (activeInfoPage == InfoPage.CONTACT_US) Icons.Rounded.Mail else Icons.Outlined.MailOutline,
                    contentDescription = "Contact Us",
                )
            },
            label = { Text("Contact") },
            colors = navColors,
            modifier = Modifier.testTag("nav_contact"),
        )

        val isLegal = activeInfoPage == InfoPage.PRIVACY_POLICY || activeInfoPage == InfoPage.TERMS_OF_SERVICE
        NavigationBarItem(
            selected = isLegal,
            onClick = { onNavigate(AppScreen.Info(InfoPage.PRIVACY_POLICY)) },
            icon = {
                Icon(
                    imageVector = if (isLegal) Icons.Rounded.Policy else Icons.Outlined.Policy,
                    contentDescription = "Privacy and Terms",
                )
            },
            label = { Text("Legal") },
            colors = navColors,
            modifier = Modifier.testTag("nav_legal"),
        )
    }
}
