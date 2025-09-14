package com.example.e_commerce.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.e_commerce.repository.ProductRepository

class ProductViewModelFactory(private val repository: ProductRepository):ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if(modelClass.isAssignableFrom(ProductViewmodel::class.java)){
            return ProductViewmodel(repository)as T
        }
        throw IllegalArgumentException("Unkown ViewModel Class")
    }
}