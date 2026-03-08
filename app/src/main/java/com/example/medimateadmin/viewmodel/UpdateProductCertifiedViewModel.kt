package com.example.medimateadmin.viewmodel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.medimateadmin.API.RetrofitInstance
import kotlinx.coroutines.launch

class UpdateProductCertifiedViewModel : ViewModel() {
    fun updateProductCertified(productId: String, certified: String, applicationContext: Context) {
        viewModelScope.launch {
            Log.d("checkde", "updateProductCertified: $certified")
            val result = RetrofitInstance.api.updateProductCertified(productId, certified)
            Log.d("productId", "id is: $productId  status: $certified")
            if (result.isSuccessful) {
                Toast.makeText(applicationContext, "Product Updated Successfully", Toast.LENGTH_SHORT)
                    .show()
            }else{
                Toast.makeText(applicationContext, "Product Update Failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}