package com.example.e_commerce.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_commerce.data.model.ProductDto
import com.example.e_commerce.repository.ProductRepository
import com.example.e_commerce.utils.Resources
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductViewmodel(private val productRepository: ProductRepository):ViewModel() {

    private val _productsresponse: MutableLiveData<Resources<List<ProductDto>>> = MutableLiveData()
    val productresponse: LiveData<Resources<List<ProductDto>>> get() = _productsresponse

    private val currentProducts = mutableListOf<ProductDto>()
    private var isLoading = false
    private var offset = 0
    private val limit = 20


   fun fetchProductList(){
       if (isLoading)return
       isLoading= true

       viewModelScope.launch {
           _productsresponse.postValue(Resources.Loading())
           try {
               val response = withContext(Dispatchers.IO){
                   productRepository.getProduct(limit,offset)
           }

               if(response.isSuccessful && response.body() !=null){
                   val newProduct = response.body()!!
                   currentProducts.addAll(newProduct)
                   offset+=limit
                   _productsresponse.postValue(Resources.Success(currentProducts.toList()))
                   Log.d("ProductViewModel","Response : ${newProduct}")
               }else{
                   _productsresponse.postValue(Resources.Error("Error ${response.message()}"))
               }

       }catch (e:Exception){

               _productsresponse.value = Resources.Error(e.localizedMessage ?: "An error occurred")
           }
      }
       isLoading = false
   }
}