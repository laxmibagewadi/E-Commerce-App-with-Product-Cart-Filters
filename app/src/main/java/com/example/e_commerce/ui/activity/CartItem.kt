package com.example.e_commerce.ui.activity

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.e_commerce.R
import com.example.e_commerce.data.model.ProductDto
import com.example.e_commerce.ui.adapter.CartItemAdpater
import com.example.e_commerce.utils.CartStoreSharedPrefere

class CartItem : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var totalTextView: TextView
    private lateinit var cartAdapter:CartItemAdpater
    private var cartList: MutableList<ProductDto> = mutableListOf()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cart_item)

        recyclerView = findViewById(R.id.recyclerCart)
        totalTextView = findViewById(R.id.tvTotalPrice)

        cartList = CartStoreSharedPrefere.getCart(this)
        cartAdapter = CartItemAdpater(this, cartList)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = cartAdapter

        updateTotal()

    }

     fun updateTotal() {
        val total = cartList.sumOf { it.price }
        totalTextView.text = "Total: ₹ $total"
    }

    override fun onResume() {
        super.onResume()
        cartList = CartStoreSharedPrefere.getCart(this)
        cartAdapter.notifyDataSetChanged()
        updateTotal()
    }
}