package vn.edu.ute.apppasscsinhvin_nhom11.ui.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.ProductAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivitySearchResultsBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class SearchResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchResultsBinding
    private lateinit var productAdapter: ProductAdapter
    private val searchResultsList = mutableListOf<Product>()
    private var isGridView = true

    // Active filters
    private var activePriceRange: String? = null
    private var activeCondition: String? = null
    private var activeCampus: String? = null
    private var activeCategoryId: String? = null
    private var activeVerifiedOnly: Boolean = false
    private var currentSortOption: String = "Phù hợp nhất"
    private var searchRequestSeq = 0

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

        val query = intent.getStringExtra(EXTRA_QUERY) ?: ""
        activePriceRange = intent.getStringExtra(EXTRA_PRICE)
        activeCondition = intent.getStringExtra(EXTRA_CONDITION)
        activeCampus = intent.getStringExtra(EXTRA_CAMPUS)
        activeCategoryId = intent.getStringExtra(EXTRA_CATEGORY_ID)
        activeVerifiedOnly = intent.getBooleanExtra(EXTRA_VERIFIED_ONLY, false)

        binding.etResultsQuery.setText(query)
        binding.btnClearQuery.visibility = if (query.isEmpty()) View.GONE else View.VISIBLE

        setupResultsGrid()
        syncFilterChipViews()
        setupFilterChips()
        setupClickEvents()

        // Initial filter & display
        filterAndDisplayResults()
    }

    private fun syncFilterChipViews() {
        if (activePriceRange != null) {
            binding.chipFilterPrice.visibility = View.VISIBLE
            binding.tvFilterPriceText.text = activePriceRange
        } else {
            binding.chipFilterPrice.visibility = View.GONE
        }

        if (activeCondition != null) {
            binding.chipFilterCondition.visibility = View.VISIBLE
            binding.tvFilterConditionText.text = activeCondition
        } else {
            binding.chipFilterCondition.visibility = View.GONE
        }

        if (activeCampus != null) {
            binding.chipFilterLocation.visibility = View.VISIBLE
            binding.tvFilterLocationText.text = activeCampus
        } else {
            binding.chipFilterLocation.visibility = View.GONE
        }
    }

    private fun setupResultsGrid() {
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

    private fun filterAndDisplayResults() {
        val query = binding.etResultsQuery.text.toString().trim()
        val reqId = ++searchRequestSeq

        // Calculate active filter count
        var filterCount = 0
        if (activePriceRange != null) filterCount++
        if (activeCondition != null) filterCount++
        if (activeCampus != null) filterCount++
        if (activeVerifiedOnly) filterCount++

        if (filterCount > 0) {
            binding.tvFilterBadgeCount.visibility = View.VISIBLE
            binding.tvFilterBadgeCount.text = filterCount.toString()
        } else {
            binding.tvFilterBadgeCount.visibility = View.GONE
        }

        val normQuery = SecurityUtils.normalizeText(query)
        binding.tvResultsCategory.text = when {
            normQuery.contains("casio") || normQuery.contains("may tinh") -> "máy tính sinh viên"
            normQuery.contains("c++") || normQuery.contains("giao trinh") || normQuery.contains("sach") -> "giáo trình sinh viên"
            normQuery.contains("binh") -> "bình giữ nhiệt"
            normQuery.contains("ve") || normQuery.contains("thuoc") || normQuery.contains("compa") -> "dụng cụ học tập"
            normQuery.contains("noi com") -> "đồ gia dụng KTX"
            normQuery.contains("ban hoc") -> "bàn học sinh viên"
            normQuery.contains("tai nghe") -> "thiết bị âm thanh"
            normQuery.contains("den") -> "đèn học sinh viên"
            normQuery.contains("ao") -> "đồng phục sinh viên"
            normQuery.isEmpty() -> "tất cả sản phẩm"
            else -> "sản phẩm phù hợp"
        }

        lifecycleScope.launch {
            FavoriteManager.refreshFromDb(this@SearchResultsActivity)
            val results = ProductRepository.searchProductsFromDb(
                context = this@SearchResultsActivity,
                query = query,
                priceRange = activePriceRange,
                condition = activeCondition,
                campus = activeCampus,
                categoryId = activeCategoryId,
                verifiedOnly = activeVerifiedOnly,
                sortOption = currentSortOption
            )
            if (reqId != searchRequestSeq) return@launch

            binding.tvResultsTotalCount.text = results.size.toString()
            if (results.isEmpty()) {
                binding.rvSearchResultsGrid.visibility = View.GONE
                binding.cardHelpfulFallback.visibility = View.VISIBLE
            } else {
                binding.rvSearchResultsGrid.visibility = View.VISIBLE
                binding.cardHelpfulFallback.visibility = View.GONE
            }
            productAdapter.updateData(results)
        }
    }

    private fun setupFilterChips() {
        binding.btnRemoveFilterPrice.setOnClickListener {
            activePriceRange = null
            binding.chipFilterPrice.visibility = View.GONE
            filterAndDisplayResults()
            Toast.makeText(this, "Đã bỏ lọc khoảng giá", Toast.LENGTH_SHORT).show()
        }

        binding.btnRemoveFilterCondition.setOnClickListener {
            activeCondition = null
            binding.chipFilterCondition.visibility = View.GONE
            filterAndDisplayResults()
            Toast.makeText(this, "Đã bỏ lọc tình trạng", Toast.LENGTH_SHORT).show()
        }

        binding.btnRemoveFilterLocation.setOnClickListener {
            activeCampus = null
            binding.chipFilterLocation.visibility = View.GONE
            filterAndDisplayResults()
            Toast.makeText(this, "Đã bỏ lọc khu vực", Toast.LENGTH_SHORT).show()
        }

        binding.btnClearAllFilters.setOnClickListener {
            clearAllFilters()
        }

        binding.btnFallbackClearFilters.setOnClickListener {
            clearAllFilters()
        }

        val openFilterDialog = {
            val filterBottomSheet = FilterBottomSheetFragment.newInstance(
                price = activePriceRange,
                condition = activeCondition,
                campus = activeCampus,
                verified = activeVerifiedOnly
            )
            filterBottomSheet.onFilterApplied = { price, cond, campus, verified ->
                activePriceRange = price
                activeCondition = cond
                activeCampus = campus
                activeVerifiedOnly = verified

                // Update Chip 1
                if (price != null) {
                    binding.chipFilterPrice.visibility = View.VISIBLE
                    binding.tvFilterPriceText.text = price
                } else {
                    binding.chipFilterPrice.visibility = View.GONE
                }

                // Update Chip 2
                if (cond != null) {
                    binding.chipFilterCondition.visibility = View.VISIBLE
                    binding.tvFilterConditionText.text = cond
                } else {
                    binding.chipFilterCondition.visibility = View.GONE
                }

                // Update Chip 3
                if (campus != null) {
                    binding.chipFilterLocation.visibility = View.VISIBLE
                    binding.tvFilterLocationText.text = campus
                } else {
                    binding.chipFilterLocation.visibility = View.GONE
                }

                filterAndDisplayResults()
                Toast.makeText(this, "Đã áp dụng bộ lọc mới", Toast.LENGTH_SHORT).show()
            }
            filterBottomSheet.show(supportFragmentManager, "FilterBottomSheet")
        }

        binding.btnAddMoreFilter.setOnClickListener { openFilterDialog() }
        binding.layoutFilterAction.setOnClickListener { openFilterDialog() }
    }

    private fun clearAllFilters() {
        activePriceRange = null
        activeCondition = null
        activeCampus = null
        activeVerifiedOnly = false

        binding.chipFilterPrice.visibility = View.GONE
        binding.chipFilterCondition.visibility = View.GONE
        binding.chipFilterLocation.visibility = View.GONE

        filterAndDisplayResults()
        Toast.makeText(this, "Đã xóa toàn bộ bộ lọc", Toast.LENGTH_SHORT).show()
    }

    private fun setupClickEvents() {
        binding.btnBackResults.setOnClickListener {
            finish()
        }

        binding.btnClearQuery.setOnClickListener {
            binding.etResultsQuery.text.clear()
            filterAndDisplayResults()
            binding.etResultsQuery.requestFocus()
        }

        binding.etResultsQuery.addTextChangedListener { text ->
            binding.btnClearQuery.visibility = if (text.isNullOrEmpty()) View.GONE else View.VISIBLE
            filterAndDisplayResults()
        }

        binding.etResultsQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val q = binding.etResultsQuery.text.toString().trim()
                if (q.isNotEmpty()) {
                    lifecycleScope.launch {
                        EngagementRepository.saveSearchQuery(this@SearchResultsActivity, q)
                    }
                }
                filterAndDisplayResults()
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.hideSoftInputFromWindow(binding.etResultsQuery.windowToken, 0)
                true
            } else {
                false
            }
        }

        binding.btnSortOptions.setOnClickListener {
            val sortOptions = arrayOf("Phù hợp nhất", "Giá thấp đến cao", "Giá cao đến thấp", "Mới đăng nhất")
            android.app.AlertDialog.Builder(this)
                .setTitle("Sắp xếp kết quả")
                .setItems(sortOptions) { _, which ->
                    currentSortOption = sortOptions[which]
                    binding.tvCurrentSortName.text = currentSortOption
                    filterAndDisplayResults()
                    Toast.makeText(this, "Đã sắp xếp theo: $currentSortOption", Toast.LENGTH_SHORT).show()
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
        filterAndDisplayResults()
    }

    companion object {
        const val EXTRA_QUERY = "extra_query"
        const val EXTRA_PRICE = "extra_price"
        const val EXTRA_CONDITION = "extra_condition"
        const val EXTRA_CAMPUS = "extra_campus"
        const val EXTRA_VERIFIED_ONLY = "extra_verified_only"
        const val EXTRA_CATEGORY_ID = "extra_category_id"
    }
}
