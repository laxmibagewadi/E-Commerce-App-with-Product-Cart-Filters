package com.example.e_commerce.utils

import android.content.Context
import com.example.e_commerce.data.model.ProductDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object CartStoreSharedPrefere {

    private const val PREF_NAME = "cart_pref"
    private const val CART_KEY = "Cart_items"

    private val gson = Gson()

    fun saveCart(context: Context, cartItems: List<ProductDto>) {
        val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = gson.toJson(cartItems)
        sharedPref.edit().putString(CART_KEY, json).apply()
    }

    fun getCart(context: Context): MutableList<ProductDto> {
        val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = sharedPref.getString(CART_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<ProductDto>>() {}.type
            gson.fromJson(json, type)
        } else {
            mutableListOf()
        }
    }

    fun clearCart(context: Context) {
        val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        sharedPref.edit().remove(CART_KEY).apply()
    }
}