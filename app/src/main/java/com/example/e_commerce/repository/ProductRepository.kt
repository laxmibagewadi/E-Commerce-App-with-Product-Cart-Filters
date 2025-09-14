package com.example.e_commerce.repository

import com.example.e_commerce.data.API.Productapi
import com.example.e_commerce.data.model.ProductDto
import retrofit2.Response

class ProductRepository(private val api : Productapi) {

    suspend fun getProduct(limit: Int,offset:Int) : Response<List<ProductDto>> =
        api.getProduct(limit,offset)
}