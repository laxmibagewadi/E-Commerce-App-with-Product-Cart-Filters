package com.example.e_commerce.data.API

import com.example.e_commerce.data.model.ProductDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface Productapi {

    @GET("products")
    suspend fun getProduct(
        @Query("limit") limit:Int ,
        @Query("offset") offset: Int
    ):Response<List<ProductDto>>
}
