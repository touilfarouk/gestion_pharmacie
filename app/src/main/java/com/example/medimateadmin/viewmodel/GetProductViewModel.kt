package com.example.medimateadmin.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medimateadmin.API.RetrofitInstance
import com.example.medimateadmin.Response.ProductDetailsItem
import kotlinx.coroutines.launch

class GetProductViewModel : ViewModel() {
    var state = mutableStateOf("")
    val  productData = mutableStateOf<List<ProductDetailsItem>>(emptyList())

    init {
        state.value = State.DEFAULT.name
        viewModelScope.launch {
            getProduct()
        }
    }

    suspend fun getProduct() {
        state.value = State.LOADING.name
        viewModelScope.launch {
            val data = RetrofitInstance.api.getAllProduct()
            if (data.isSuccessful) {
                val dataBody = data.body()
                productData.value = dataBody ?: emptyList()
                state.value = State.SUCCESS.name
            } else {
                state.value = State.FAILED.name
            }
        }
    }

    fun deleteSpecificProduct(productId: String, applicationContext: Context){
        viewModelScope.launch {
            val result = RetrofitInstance.api.deleteSpecificProduct(productId)
            if (result.isSuccessful) {
                Toast.makeText(applicationContext, "Product Deleted", Toast.LENGTH_SHORT).show()
            }
        }
    }



}

