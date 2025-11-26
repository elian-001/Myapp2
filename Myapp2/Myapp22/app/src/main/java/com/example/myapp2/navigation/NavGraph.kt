package com.example.myapp2.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapp2.addnews.AddNewsScreen
import com.example.myapp2.home.HomeScreen
import com.example.myapp2.login.LoginScreen
import com.example.myapp2.news.ViewNewsScreen
import com.example.myapp2.recoverpassword.RecoverPasswordScreen
import com.example.myapp2.register.RegisterScreen
import com.example.myapp2.splash.SplashScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("recover_password") { RecoverPasswordScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable(
            route = "view_news/{newsId}",
            arguments = listOf(navArgument("newsId") { type = NavType.StringType })
        ) { backStackEntry ->
            val newsId = backStackEntry.arguments?.getString("newsId") ?: ""
            ViewNewsScreen(navController = navController, newsId = newsId)
        }
        composable("add_news") { AddNewsScreen(navController) }
    }
}
