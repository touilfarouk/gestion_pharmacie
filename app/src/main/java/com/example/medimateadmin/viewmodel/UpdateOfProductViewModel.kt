package com.example.medimateadmin.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medimateadmin.API.RetrofitInstance
import kotlinx.coroutines.launch

class UpdateOfProductViewModel: ViewModel() {
    fun updateOfProduct(productsId: String,  productName: String,
                      productPrice: String,
                      productCategory: String,
                      productStock: String,
                      certification: String, applicationContext: Context) {
        viewModelScope.launch {
            val result = RetrofitInstance.api.updateOfProduct(productsId,  productName,
                productPrice,
                productCategory,
                productStock,
                certification)

            if (result.isSuccessful) {
                Toast.makeText(applicationContext, "Order Updated Successfully", Toast.LENGTH_SHORT)
                    .show()
            }else{
                Toast.makeText(applicationContext, "Order Update Failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}