package com.example.e_commerce.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.e_commerce.R
import com.example.e_commerce.data.model.ProductDto
import com.example.e_commerce.utils.CartStoreSharedPrefere

class ProductAdapter( val context: Context,
                      val product : MutableList<ProductDto>
 ) :
    RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    private var filteredList: MutableList<ProductDto> = product.toMutableList()
    private val cartList = mutableListOf<ProductDto>() //used for cart to store the item


    inner class ViewHolder(itemView : View):RecyclerView.ViewHolder(itemView) {
        val productImage:ImageView = itemView.findViewById(R.id.productImage)
        val productTitle: TextView = itemView.findViewById(R.id.productTitle)
        val productPrice: TextView = itemView.findViewById(R.id.productPrice)
        val btnAdd :ImageView = itemView.findViewById(R.id.btnAdd)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductAdapter.ViewHolder {

         val view = LayoutInflater.from(parent.context).inflate(R.layout.product_item,parent,false)

        return ViewHolder(view)

    }

    override fun onBindViewHolder(holder: ProductAdapter.ViewHolder, position: Int) {
        val product = filteredList[position]

        holder.productTitle.text = product.title
        holder.productPrice.text = "₹ ${product.price.toString()}"

        val imageUrl = product.image

        Glide.with(context)
            .load(imageUrl)
            .error(R.drawable.productimage)
            .into(holder.productImage)

        val stars = listOf(
            holder.itemView.findViewById<ImageView>(R.id.star1),
            holder.itemView.findViewById<ImageView>(R.id.star2),
            holder.itemView.findViewById<ImageView>(R.id.star3),
            holder.itemView.findViewById<ImageView>(R.id.star4),
            holder.itemView.findViewById<ImageView>(R.id.star5)
        )
        displayStars(product.rating.rate, stars)

        holder.btnAdd.setOnClickListener {
            if (cartList.contains(product)) {
                cartList.remove(product)
                holder.btnAdd.setImageResource(R.drawable.add)
                Toast.makeText(context, "${product.title} removed from cart", Toast.LENGTH_SHORT)
                    .show()
            } else {
                cartList.add(product)
                holder.btnAdd.setImageResource(R.drawable.removecart)
                Toast.makeText(context, "${product.title} added to cart", Toast.LENGTH_SHORT).show()
            }


            CartStoreSharedPrefere.saveCart(context, cartList)
        }


    }

    private fun displayStars(rate: Double, stars: List<ImageView>) {
        var remaining = rate
        for (star in stars) {
            when {
                remaining >= 1 -> {
                    star.setImageResource(R.drawable.start50)
                    remaining -= 1
                }

                remaining >= 0.5 -> {
                    star.setImageResource(R.drawable.halfstar)
                    remaining -= 0.5
                }

                else -> {}
            }
        }

    }

    override fun getItemCount(): Int {

        return filteredList.size
    }



    fun setProducts(newProducts: List<ProductDto>) {
        product.clear()
        product.addAll(newProducts)
        filteredList = product.toMutableList()
        notifyDataSetChanged()
    }

    fun filterList(filtered: List<ProductDto>) {
        filteredList = filtered.toMutableList()
        notifyDataSetChanged()
    }
}