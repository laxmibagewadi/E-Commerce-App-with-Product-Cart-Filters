package com.example.e_commerce.ui.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.e_commerce.R
import com.example.e_commerce.data.API.Productapi
import com.example.e_commerce.data.API.RetrofitInstance
import com.example.e_commerce.data.model.ProductDto
import com.example.e_commerce.repository.ProductRepository
import com.example.e_commerce.ui.adapter.ProductAdapter
import com.example.e_commerce.utils.Resources
import com.example.e_commerce.viewmodel.ProductViewModelFactory
import com.example.e_commerce.viewmodel.ProductViewmodel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class ProductItems : AppCompatActivity() {


    private lateinit var viewModel: ProductViewmodel
    private lateinit var productAdapter: ProductAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var spinnerCategory:Spinner
    private lateinit var spinnerRating:Spinner
    private lateinit var spinnerPriceRange:Spinner
    private lateinit var spinnerSort:Spinner
    private lateinit var buttonFliter : ImageView
    private lateinit var linearLayout : LinearLayout
    private lateinit var toolbar: Toolbar
    private lateinit var fabCart:FloatingActionButton

    private var allProducts: List<ProductDto> = emptyList()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerProducts)
        progressBar = findViewById(R.id.progressBar)

         spinnerCategory = findViewById(R.id.spinnerCategory)
         spinnerRating = findViewById(R.id.spinnerRating)
         spinnerPriceRange = findViewById(R.id.spinnerPriceRange)
         spinnerSort  = findViewById(R.id.spinnerSort)
        buttonFliter = findViewById(R.id.imgFilter)
        linearLayout = findViewById(R.id.layoutFilters)
        fabCart = findViewById(R.id.fabCart)

         toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)


           buttonFliter.setOnClickListener {
               Log.d("ProductItems", "LinearLayout is $linearLayout")
               linearLayout.visibility = if (linearLayout.visibility == View.VISIBLE) View.GONE else View.VISIBLE
           }




        fabCart.setOnClickListener {
            val intent = Intent(this,CartItem::class.java)
            startActivity(intent)
        }



        productAdapter = ProductAdapter(this, mutableListOf())
        recyclerView.layoutManager = GridLayoutManager(this, 2) // 2-column grid
        recyclerView.adapter = productAdapter




        val categories = listOf("All", "men's clothing", "jewelery", "electronics", "women's clothing")
        spinnerCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        val ratings = listOf("All", "1+", "2+", "3+", "4+")
        spinnerRating.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, ratings)

        val priceRanges = listOf("All", "0 - 50", "50 - 100", "100 - 500", "1000+")
        spinnerPriceRange.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, priceRanges)

        val sortOptions = listOf("Default", "Price: Low to High", "Price: High to Low")
        spinnerSort.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, sortOptions)

        spinnerCategory.setSelection(0)
        spinnerRating.setSelection(0)
        spinnerPriceRange.setSelection(0)
        spinnerSort.setSelection(0)


        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedCategory = categories[position]
                Toast.makeText(this@ProductItems, "Category: $selectedCategory", Toast.LENGTH_SHORT).show()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        spinnerPriceRange.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedRange = priceRanges[position]
                Toast.makeText(this@ProductItems, "Price: $selectedRange", Toast.LENGTH_SHORT).show()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedSort = sortOptions[position]
                Toast.makeText(this@ProductItems, "Sort: $selectedSort", Toast.LENGTH_SHORT).show()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }


        // Listeners
        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                applyFilters(categories, ratings, priceRanges, sortOptions)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        spinnerCategory.onItemSelectedListener = listener
        spinnerRating.onItemSelectedListener = listener
        spinnerPriceRange.onItemSelectedListener = listener
        spinnerSort.onItemSelectedListener = listener

        val apiService = RetrofitInstance.getInstance().create(Productapi::class.java)

        val repository = ProductRepository(apiService)
        val factory = ProductViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ProductViewmodel::class.java]
        viewModel.fetchProductList()

        lifecycleScope.launch {
            viewModel.productresponse.observe(this@ProductItems){ value ->
                when(value){
                    is Resources.Loading -> {
                        // show progress bar
                        progressBar.visibility = View.VISIBLE
                    }
                    is Resources.Success -> {
                        progressBar.visibility = View.GONE
                        value.data?.let { products ->
                            allProducts = products
                            productAdapter.setProducts(products)

                        }

                    }
                    is Resources.Error -> {
                        Toast.makeText(this@ProductItems, value.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }



        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = recyclerView.layoutManager as GridLayoutManager
                val visibleItemCount = layoutManager.childCount
                val total = layoutManager.itemCount
                val firstitem = layoutManager.findFirstVisibleItemPosition()

                if((visibleItemCount + firstitem) >= total && dy > 0)
                    viewModel.fetchProductList()
            }
        })


    }

    private fun applyFilters(categories: List<String>, ratings: List<String>,priceRanges: List<String>, sortOptions: List<String>) {
        if (allProducts.isEmpty()) return

        var filtered = allProducts

        val selectedCategory = spinnerCategory.selectedItem.toString()
        if (selectedCategory != "All") {
            filtered = filtered.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }

        val selectedRating = spinnerRating.selectedItem.toString()
        if (selectedRating != "All") {
            val minRating = selectedRating.first().digitToInt()
            filtered = filtered.filter { (it.rating?.rate ?: 0.0) >= minRating }
        }

        val selectedPrice = spinnerPriceRange.selectedItem.toString()
        filtered = when (selectedPrice) {
            "0 - 50" -> filtered.filter { it.price in 0.0..50.0 }
            "50 - 100" -> filtered.filter { it.price in 50.0..100.0 }
            "100 - 500" -> filtered.filter { it.price in 100.0..500.0 }
            "1000+" -> filtered.filter { it.price >= 1000.0 }
            else -> filtered
        }


        val selectedSort = spinnerSort.selectedItem.toString()
        filtered = when (selectedSort) {
            "Price: Low to High" -> filtered.sortedBy { it.price }
            "Price: High to Low" -> filtered.sortedByDescending { it.price }
            else -> filtered
        }

        productAdapter.filterList(filtered)
    }







}