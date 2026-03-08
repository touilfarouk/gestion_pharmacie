package com.example.medimateadmin.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medimateadmin.API.RetrofitInstance
import com.example.medimateadmin.Response.GetAllOrderDetailsItem
import com.example.medimateadmin.Response.ProductDetailsItem
import kotlinx.coroutines.launch

class PendingOrderViewModel: ViewModel() {

    val orderList = mutableStateOf<List<GetAllOrderDetailsItem>>(emptyList())

    fun getAllOrder(){
        viewModelScope.launch {
            val result = RetrofitInstance.api.getAllOrderDetails()
            if (result.isSuccessful) {
                val dataBody = result.body()
                orderList.value = dataBody ?: emptyList()
            }
        }
    }

    fun updateProductStock(
        product: ProductDetailsItem,
        remainingStock: Int,
        applicationContext: Context
    ) {
        viewModelScope.launch {
            val result = RetrofitInstance.api.updateOfProduct(
                product.products_id,
                product.name,
                product.price.toString(),
                product.category,
                remainingStock.toString(),
                product.certified.toString()
            )
            if (result.isSuccessful) {
                Toast.makeText(applicationContext, "Stock updated", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(applicationContext, "Stock update failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
