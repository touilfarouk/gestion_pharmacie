package com.example.medimateadmin.Dashboard

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.medimateadmin.API.Routes
import com.example.medimateadmin.R
import com.example.medimateadmin.viewmodel.GetProductViewModel
import com.example.medimateadmin.viewmodel.UpdateProductCertifiedViewModel

@OptIn(ExperimentalMaterial3Api::class)
//@Preview(showBackground = true, showSystemUi = true)
@Composable
fun productdetails(
    navController: NavHostController,
    viewModel: GetProductViewModel,
    productId: String,
    updateProductCertifiedViewModel: UpdateProductCertifiedViewModel,
    applicationContext: Context
){
    // val data = viewModel.userData.value.find { it.user_id == userId }
    val data = viewModel.productData.value.find{it.products_id == productId}
    if (data == null){
        navController.navigate(Routes.AllProduct){
            popUpTo(Routes.AllProduct){
                inclusive = true
            }
        }
        return
    }

    Scaffold(topBar = {
        CenterAlignedTopAppBar(
            title = { Text("Product Details", fontWeight = FontWeight.ExtraBold) },
            navigationIcon = {
                IconButton(onClick = { /* doSomething() */ }) {
                    Icon(
                        painterResource(id = R.drawable.back),
                        contentDescription = "Localized description",
                        modifier = Modifier
                            .clickable { navController.navigate(Routes.AllProduct) }
                            .size(26.dp)
                    )
                }
            }
        )

    }) {
        Column(modifier = Modifier.padding(it)) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)) {
                Spacer(modifier = Modifier.height(7.dp))
                Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween){
                    Text(
                        text = "Name: ",
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                    Text(
                        text = data.name,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                 }
                Spacer(modifier = Modifier.height(7.dp))
                Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween){
                    Text(
                        text = "Price: ",
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                    Text(
                        text = data.price.toString(),
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween){
                    Text(
                        text = "Category: ",
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                    Text(
                        text = data.category,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween){
                    Text(
                        text = "Certified: ",
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                    Text(
                        text = if(data.certified == 1) "Oui" else "Non",
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                }
                Spacer(modifier = Modifier.height(25.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .padding(horizontal = 15.dp)
                        .border(width = 1.dp, color = Color.Red), // Add this line
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Button(
                        onClick = {
                            navController.navigate(Routes.updateProduct(productId))
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF111111),
                            contentColor = Color.White
                        )
                    ){
                        Text(text = "Update")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            updateProductCertifiedViewModel.updateProductCertified(
                                productId,
                                "1",
                                applicationContext
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (data.certified == 1) Color.Green else Color.Red
                        )
                    ){
                        Text(text = if (data.certified == 1) "certified" else "not certified")
                 }


                Image(
                    painter = painterResource(id = R.drawable.delete),
                    contentDescription = null,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable {
                            if (data != null) {
                                viewModel.deleteSpecificProduct(data.products_id, applicationContext)
                                navController.navigate(Routes.AllProduct){
                                    popUpTo(Routes.AllProduct){
                                        inclusive = true
                                    }
                                }
                            }
                            else{

                            }
                        }
                )
                }
            }
         }
    }

}
