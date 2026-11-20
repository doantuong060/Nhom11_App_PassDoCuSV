package vn.edu.ute.apppasscsinhvin_nhom11.ui.search

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.ProductAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivitySearchResultsBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class SearchResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchResultsBinding
    private lateinit var productAdapter: ProductAdapter
    private val searchResultsList = mutableListOf<Product>()
    private var isGridView = true
    private var activeFilterCount = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySearchResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        val query = intent.getStringExtra(EXTRA_QUERY) ?: "giáo trình C++"
        binding.etResultsQuery.setText(query)

        setupResultsGrid()
        setupFilterChips()
        setupClickEvents()
    }

    private fun setupResultsGrid() {
        searchResultsList.clear()
        searchResultsList.addAll(
            listOf(
                // Card 1
                Product(
                    id = "cpp1",
                    title = "Giáo trình C++ & Lập trình hướng đối tượng",
                    price = 65000,
                    originalPrice = 120000,
                    discountPercent = 46,
                    condition = "Như mới",
                    isVerifiedSeller = true,
                    location = "KTX Khu A",
                    timeAgo = "15p",
                    imageResId = R.drawable.img_search_res_1
                ),
                // Card 2
                Product(
                    id = "cpp2",
                    title = "Giáo trình C++ nâng cao ĐH Bách Khoa",
                    price = 50000,
                    condition = "Tốt",
                    isVerifiedSeller = true,
                    location = "Sảnh KTX Khu A",
                    timeAgo = "1h",
                    imageResId = R.drawable.img_search_res_2
                ),
                // Card 3: Freebie
                Product(
                    id = "cpp3",
                    title = "Sách bài tập & giáo trình C++ cơ bản",
                    price = 0,
                    isFree = true,
                    condition = "TẶNG 0Đ",
                    isVerifiedSeller = false,
                    location = "KTX Khu A",
                    timeAgo = "Hôm nay",
                    imageResId = R.drawable.img_search_res_3
                ),
                // Card 4
                Product(
                    id = "cpp4",
                    title = "Giáo trình C++ thầy Trần Đan Thư",
                    price = 80000,
                    condition = "Mới 90%",
                    isVerifiedSeller = true,
                    location = "Thư viện KTX",
                    timeAgo = "3h",
                    imageResId = R.drawable.img_search_res_4
                ),
                // Card 5
                Product(
                    id = "cpp5",
                    title = "Combo Đề cương & Giáo trình C++",
                    price = 55000,
                    condition = "Khá",
                    isVerifiedSeller = true,
                    location = "KTX Khu A",
                    timeAgo = "Hôm qua",
                    imageResId = R.drawable.img_search_res_5
                ),
                // Card 6
                Product(
                    id = "cpp6",
                    title = "Giáo trình C++ Primer Plus (Tiếng Việt)",
                    price = 110000,
                    condition = "Tốt",
                    isVerifiedSeller = true,
                    location = "Sảnh KTX A1",
                    timeAgo = "2 ngày",
                    imageResId = R.drawable.img_search_res_6
                )
            )
        )

        productAdapter = ProductAdapter(
            products = searchResultsList,
            onProductClick = { product ->
                val intent = Intent(this, ProductDetailActivity::class.java).apply {
                    putExtra(ProductDetailActivity.EXTRA_ID, product.id)
                    putExtra(ProductDetailActivity.EXTRA_TITLE, product.title)
                    putExtra(ProductDetailActivity.EXTRA_PRICE, product.price)
                    putExtra(ProductDetailActivity.EXTRA_ORIGINAL_PRICE, product.originalPrice ?: 0L)
                    putExtra(ProductDetailActivity.EXTRA_CONDITION, product.condition)
                    putExtra(ProductDetailActivity.EXTRA_LOCATION, product.location)
                    putExtra(ProductDetailActivity.EXTRA_IS_FAVORITE, vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.isFavorite(product))
                    putExtra(ProductDetailActivity.EXTRA_IMAGE_RES, product.imageResId ?: R.drawable.img_detail_giai_tich_1)
                }
                startActivity(intent)
            },
            onFavoriteToggle = { product, isFav ->
                vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.setFavorite(product, isFav)
                val msg = if (isFav) "Đã lưu vào danh sách Yêu thích" else "Đã gỡ khỏi Yêu thích"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvSearchResultsGrid.apply {
            layoutManager = GridLayoutManager(this@SearchResultsActivity, 2)
            adapter = productAdapter
        }
    }

    private fun setupFilterChips() {
        val updateBadge = {
            if (activeFilterCount > 0) {
                binding.tvFilterBadgeCount.visibility = View.VISIBLE
                binding.tvFilterBadgeCount.text = activeFilterCount.toString()
            } else {
                binding.tvFilterBadgeCount.visibility = View.GONE
            }
        }

        binding.btnRemoveFilterPrice.setOnClickListener {
            binding.chipFilterPrice.visibility = View.GONE
            activeFilterCount = maxOf(0, activeFilterCount - 1)
            updateBadge()
            Toast.makeText(this, "Đã bỏ lọc khoảng giá 50k – 500k", Toast.LENGTH_SHORT).show()
        }

        binding.btnRemoveFilterCondition.setOnClickListener {
            binding.chipFilterCondition.visibility = View.GONE
            activeFilterCount = maxOf(0, activeFilterCount - 1)
            updateBadge()
            Toast.makeText(this, "Đã bỏ lọc tình trạng 'Tốt'", Toast.LENGTH_SHORT).show()
        }

        binding.btnRemoveFilterLocation.setOnClickListener {
            binding.chipFilterLocation.visibility = View.GONE
            activeFilterCount = maxOf(0, activeFilterCount - 1)
            updateBadge()
            Toast.makeText(this, "Đã bỏ lọc khu vực 'KTX Khu A'", Toast.LENGTH_SHORT).show()
        }

        binding.btnClearAllFilters.setOnClickListener {
            binding.chipFilterPrice.visibility = View.GONE
            binding.chipFilterCondition.visibility = View.GONE
            binding.chipFilterLocation.visibility = View.GONE
            activeFilterCount = 0
            updateBadge()
            Toast.makeText(this, "Đã xóa toàn bộ bộ lọc", Toast.LENGTH_SHORT).show()
        }

        binding.btnFallbackClearFilters.setOnClickListener {
            binding.btnClearAllFilters.performClick()
        }

        binding.btnAddMoreFilter.setOnClickListener {
            val filterBottomSheet = FilterBottomSheetFragment()
            filterBottomSheet.show(supportFragmentManager, "FilterBottomSheet")
        }

        binding.layoutFilterAction.setOnClickListener {
            val filterBottomSheet = FilterBottomSheetFragment()
            filterBottomSheet.show(supportFragmentManager, "FilterBottomSheet")
        }
    }

    private fun setupClickEvents() {
        binding.btnBackResults.setOnClickListener {
            finish()
        }

        binding.btnClearQuery.setOnClickListener {
            binding.etResultsQuery.text.clear()
            binding.etResultsQuery.requestFocus()
        }

        binding.btnSortOptions.setOnClickListener {
            val sortOptions = arrayOf("Phù hợp nhất", "Giá thấp đến cao", "Giá cao đến thấp", "Mới đăng nhất", "Gần bạn nhất")
            android.app.AlertDialog.Builder(this)
                .setTitle("Sắp xếp kết quả")
                .setItems(sortOptions) { _, which ->
                    binding.tvCurrentSortName.text = sortOptions[which]
                    Toast.makeText(this, "Đã sắp xếp theo: ${sortOptions[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        binding.btnToggleViewMode.setOnClickListener {
            isGridView = !isGridView
            if (isGridView) {
                binding.rvSearchResultsGrid.layoutManager = GridLayoutManager(this, 2)
                binding.ivViewModeIcon.setImageResource(R.drawable.ic_view_module)
            } else {
                binding.rvSearchResultsGrid.layoutManager = LinearLayoutManager(this)
                binding.ivViewModeIcon.setImageResource(R.drawable.ic_sort)
            }
            productAdapter.notifyDataSetChanged()
        }

        binding.btnFallbackPostRequest.setOnClickListener {
            val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.PostBuyDemandActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::productAdapter.isInitialized) {
            productAdapter.notifyDataSetChanged()
        }
    }

    companion object {
        const val EXTRA_QUERY = "extra_query"
    }
}
