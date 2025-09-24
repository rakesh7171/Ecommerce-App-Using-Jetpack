package com.example.ecommerceapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ecommerceapp.pages.CategoryProductsPage
import com.example.ecommerceapp.pages.CheckoutPage
import com.example.ecommerceapp.pages.ProductDetailsPage
import com.example.ecommerceapp.screen.AuthScreen
import com.example.ecommerceapp.screen.HomeScreen
import com.example.ecommerceapp.screen.LoginScreen
import com.example.ecommerceapp.screen.SignupScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    GlobalNavigation.navController = navController
    val isLoggedIn= Firebase.auth.currentUser != null
    val firstPage = if (isLoggedIn) "home" else "auth"


    NavHost(navController = navController, startDestination = firstPage) {
        composable(route = "auth") {
            AuthScreen(modifier, navController)
        }
        composable(route = "login") {
            LoginScreen(modifier, navController)
        }
        composable(route = "signup") {
            SignupScreen(modifier, navController)
        }
        composable(route = "home") {
            HomeScreen(modifier, navController)
        }
        composable(route = "category-products/{categoryId}") {
            var categoryId = it.arguments?.getString("categoryId")
            CategoryProductsPage(modifier,categoryId?:"")
        }
        composable(route = "product-details/{productId}") { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: return@composable
            ProductDetailsPage(modifier, productId)
        }
        composable (route="checkout"){
            CheckoutPage(modifier)
        }


    }

}
object GlobalNavigation{
    lateinit var navController: NavHostController
}
