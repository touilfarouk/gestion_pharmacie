package com.example.medimateadmin

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.medimateadmin.API.Routes
import com.example.medimateadmin.Dashboard.AddProductScreen
import com.example.medimateadmin.Dashboard.AllProduct
import com.example.medimateadmin.Dashboard.AllUser
import com.example.medimateadmin.Dashboard.DashboardScreen
import com.example.medimateadmin.Dashboard.OrderDetails
import com.example.medimateadmin.Dashboard.PendingOrder
import com.example.medimateadmin.Dashboard.productdetails
import com.example.medimateadmin.Dashboard.UpdateProductScreen


import com.example.medimateadmin.Dashboard.userdetails
import com.example.medimateadmin.viewmodel.AddProductViewModel
import com.example.medimateadmin.viewmodel.AddToAvailableProductsViewModel
import com.example.medimateadmin.viewmodel.GetProductViewModel
import com.example.medimateadmin.viewmodel.GetUserViewModel
import com.example.medimateadmin.viewmodel.PendingOrderViewModel
import com.example.medimateadmin.viewmodel.UpdateAllUsersDetailsViewModel
import com.example.medimateadmin.viewmodel.UpdateOrderViewModel
import com.example.medimateadmin.viewmodel.UpdateProductCertifiedViewModel
import com.example.medimateadmin.viewmodel.UpdateOfProductViewModel

@Composable
fun NavGraph(
    userViewModel: GetUserViewModel,
    productViewModel: GetProductViewModel,
    navController: NavHostController,
    addProductViewModel: AddProductViewModel,
    getProductViewModel: GetProductViewModel,
    pendingOrderViewModel: PendingOrderViewModel,
    updateOrderViewModel: UpdateOrderViewModel,
    updateAllUserViewModel: UpdateAllUsersDetailsViewModel,
    addToAvailableProductsViewModel: AddToAvailableProductsViewModel,
    updateProductCertifiedViewModel: UpdateProductCertifiedViewModel,
    updateOfProductViewModel: UpdateOfProductViewModel,
    applicationContext: Context
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Dashboard
    ) {
        composable(Routes.Dashboard) {
            DashboardScreen(navController, userViewModel)
        }
        composable(
            Routes.UserDetails,
            arguments = listOf(navArgument("userId") {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            userdetails(navController, userViewModel, userId, updateAllUserViewModel, applicationContext)
        }

        composable(
            Routes.ProductDetails,
            arguments = listOf(navArgument("productId"){
                type = NavType.StringType
            })
        ){ backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?:""
            productdetails(navController, productViewModel, productId,updateProductCertifiedViewModel, applicationContext)

        }

        composable(
            Routes.UpdateProduct,
            arguments = listOf(navArgument("productId"){
                type = NavType.StringType
            })
        ){ backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?:""
            UpdateProductScreen(
                navController,
                productId,
                productViewModel,
                updateOfProductViewModel,
                applicationContext
            )
        }


        composable(
            Routes.OrderDetails,
            arguments = listOf(navArgument("orderId") {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderDetails(navController, pendingOrderViewModel, orderId, updateOrderViewModel,applicationContext)
        }



        composable(Routes.AddProduct) {
            AddProductScreen(navController, addProductViewModel, applicationContext)
        }
        composable(Routes.AllUser) {
            AllUser(navController, userViewModel, updateAllUserViewModel, applicationContext)
        }
        composable(Routes.AllProduct) {
            AllProduct(navController, getProductViewModel)
        }
        composable(Routes.PendingOrder) {
            PendingOrder(
                pendingOrderViewModel,
                applicationContext,
                navController,
                updateOrderViewModel,
                addToAvailableProductsViewModel,
                getProductViewModel
            )
        }
    }
}
