package com.example.e_commerce.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.e_commerce.R
import com.example.e_commerce.data.model.ProductDto
import com.example.e_commerce.ui.activity.CartItem
import com.example.e_commerce.utils.CartStoreSharedPrefere

class CartItemAdpater(private val context: Context,
                      private val cartList: MutableList<ProductDto>
) : RecyclerView.Adapter<CartItemAdpater.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val productImage: ImageView = itemView.findViewById(R.id.imgProduct)
        val productTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val productPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val btnRemove: ImageView = itemView.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.cart_item_adapter, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = cartList[position]

        holder.productTitle.text = product.title
        holder.productPrice.text = "₹ ${product.price}"

        Glide.with(context)
            .load(product.image)
            .error(R.drawable.productimage)
            .into(holder.productImage)

        holder.btnRemove.setOnClickListener {
            cartList.remove(product)
            CartStoreSharedPrefere.saveCart(context, cartList)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, cartList.size)
            if (context is CartItem) {
                context.updateTotal()
            }
        }
    }

    override fun getItemCount():Int {
        return cartList.size
    }
}