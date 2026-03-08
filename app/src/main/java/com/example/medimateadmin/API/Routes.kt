package com.example.medimateadmin.API

object Routes {
    val Dashboard = "dashboard"
    val UserDetails = "user-details/{userId}"
    val ProductDetails = "product-details/{productId}"
    val AddProduct = "addProduct"
    val UpdateProduct = "updateProduct/{productId}"

    val AllUser = "allUser"
    val AllProduct = "allProduct"
    val PendingOrder = "pendingOrder"
    val OrderDetails = "order-details/{orderId}"

    fun userDetails(userId: String) : String{
        return "user-details/$userId"
    }

    fun productDetails(productId: String) : String{
        return "product-details/$productId"
    }

    fun updateProduct(productId: String) : String{
        return "updateProduct/$productId"
    }

    fun orderDetails(orderId: Int) : String{
        return "order-details/$orderId"
    }
}
