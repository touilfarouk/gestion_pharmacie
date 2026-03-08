package com.example.medimateadmin.API

import com.example.medimateadmin.Response.*
import retrofit2.Response
import retrofit2.http.*

/**
 * API Builder for main API requests
 */
interface API_Builder {

    @GET("/getAllUsers")
    suspend fun getAllUser(): Response<UserDetails>

    @GET("/getAllProduct")
    suspend fun getAllProduct(): Response<ProductDetails>

    @GET("/getAllOrdersDetail")
    suspend fun getAllOrderDetails(): Response<GetAllOrderDetails>

    @FormUrlEncoded
    @POST("/addProduct")
    suspend fun addProduct(
        @Field("name") name: String,
        @Field("price") price: String,
        @Field("category") category: String,
        @Field("stock") stock: String,
        @Field("certified") certified: String
    ): Response<AddProductResponse>

    @FormUrlEncoded
    @HTTP(method = "DELETE", path = "deleteSpecificProduct", hasBody = true)
    suspend fun deleteSpecificProduct(@Field("products_id") productId: String): Response<DeleteSpecificProduct>


    @FormUrlEncoded
    @HTTP(method = "DELETE", path = "deleteSpacficUser", hasBody = true)
    suspend fun deleteSpecificUser(@Field("user_id") userId: String): Response<DeleteSpecificUser>

    @FormUrlEncoded
    @PATCH("/updateOrderDetails")
    suspend fun updateOrderStats(
        @Field("order_id") orderId: String,
        @Field("isApproved") isApproved: String
    ): Response<UpdateOrderStatus>

    @FormUrlEncoded
    @PATCH("/updateUserAllDetails")
    suspend fun updateAllUsersDetails(
        @Field("user_id") userId: String,
        @Field("isApproved") name: String
    ): Response<UpdateAllUser>

    @FormUrlEncoded
    @PATCH("/updateProductCertified")
    suspend fun updateProductCertified(
        @Field("product_id") productId: String,
        @Field("certified") name: String
    ): Response<UpdateProductCertified>

    @FormUrlEncoded
    @POST("/addToAvailableProducts")
    suspend fun addToAvailableProducts(
        @Field("product_name") productName: String,
        @Field("category") category: String,
        @Field("certified") certified: String,
        @Field("price") price: String,
        @Field("stock") stock: String,
        @Field("user_name") userName: String,
        @Field("user_id") userId: String
    ): Response<AddToAvailableProduct>


    @FormUrlEncoded
    @PATCH("/updateOfProduct")
    suspend fun updateOfProduct(
        @Field("products_id") productId: String,
        @Field("name") name: String,
        @Field("price") price: String,
        @Field("category") category: String,
        @Field("stock") stock: String,
        @Field("certified") certified: String
    ): Response<UpdateOfProductResponse>

    @FormUrlEncoded
    @PATCH("/updateProduct")
    suspend fun updateProduct(
        @Field("products_id") productId: String,
        @Field("stock") stock: Int
    ): Response<UpdateProductStock>
}
