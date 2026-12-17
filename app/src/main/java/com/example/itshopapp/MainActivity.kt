package com.example.itshopapp

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.itshopapp.data.ITShopRepository
import com.example.itshopapp.data.User
import com.example.itshopapp.data.UserRole
import com.example.itshopapp.ui.AdminDashboardScreen
import com.example.itshopapp.ui.HomeScreen
import com.example.itshopapp.ui.LoginScreen
import com.example.itshopapp.ui.SellerDashboardScreen
import com.example.itshopapp.ui.theme.ITShopAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
        )
        setContent {
            ITShopAppTheme {
                ITShopAppRoot()
            }
        }
    }
}

private enum class ActiveScreen {
    HOME,
    LOGIN,
    SELLER,
    ADMIN,
}

@Composable
private fun ITShopAppRoot() {
    var currentUser by remember { mutableStateOf<User?>(null) }
    var showLoginScreen by remember { mutableStateOf(false) }
    var loginInfoMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = showLoginScreen) {
        showLoginScreen = false
        loginInfoMessage = null
    }

    val activeScreen = when {
        showLoginScreen -> ActiveScreen.LOGIN
        currentUser?.role == UserRole.SELLER -> ActiveScreen.SELLER
        currentUser?.role == UserRole.ADMIN -> ActiveScreen.ADMIN
        else -> ActiveScreen.HOME
    }

    val handleLogout: () -> Unit = {
        currentUser = null
        showLoginScreen = false
        loginInfoMessage = null
    }

    Crossfade(
        targetState = activeScreen,
        label = "AppNavigation",
    ) { screen ->
        when (screen) {
            ActiveScreen.HOME -> HomeScreen(
                products = ITShopRepository.products,
                cartQuantities = ITShopRepository.cartQuantities,
                currentUser = currentUser,
                onLoginClick = {
                    loginInfoMessage = null
                    showLoginScreen = true
                },
                onLogout = handleLogout,
                onRequireLoginForCheckout = {
                    loginInfoMessage = "กรุณาเข้าสู่ระบบก่อนทำการสั่งซื้อ"
                    showLoginScreen = true
                },
            )

            ActiveScreen.LOGIN -> LoginScreen(
                infoMessage = loginInfoMessage,
                onBackClick = {
                    showLoginScreen = false
                    loginInfoMessage = null
                },
                onLoginSuccess = { loggedInUser ->
                    currentUser = loggedInUser
                    showLoginScreen = false
                    loginInfoMessage = null
                },
            )

            ActiveScreen.SELLER -> SellerDashboardScreen(
                currentUserEmail = currentUser?.email.orEmpty(),
                onLogout = handleLogout,
            )

            ActiveScreen.ADMIN -> AdminDashboardScreen(
                currentUserEmail = currentUser?.email.orEmpty(),
                onLogout = handleLogout,
            )
        }
    }
}
