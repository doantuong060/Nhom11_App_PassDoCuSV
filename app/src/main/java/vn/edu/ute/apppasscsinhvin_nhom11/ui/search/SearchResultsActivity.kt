package vn.edu.ute.apppasscsinhvin_nhom11.ui.search

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.ProductAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivitySearchResultsBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product

class SearchResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchResultsBinding
    private lateinit var productAdapter: ProductAdapter
    private val searchResultsList = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val query = intent.getStringExtra(EXTRA_QUERY) ?: "giáo trình C++"
        binding.etResultsQuery.setText(query)

        setupResultsGrid()
        setupClickEvents()
    }

    private fun setupResultsGrid() {
        searchResultsList.clear()
        searchResultsList.addAll(
            listOf(
                Product(
                    id = "res1",
                    title = "Giáo trình C++ Kỹ thuật lập trình",
                    price = 40000,
                    originalPrice = 95000,
                    discountPercent = 58,
                    condition = "Mới 95%",
                    isVerifiedSeller = true,
                    location = "Sảnh Thư viện",
                    timeAgo = "15p trước"
                ),
                Product(
                    id = "res2",
                    title = "Giáo trình C++ & Cấu trúc dữ liệu",
                    price = 65000,
                    condition = "Tốt",
                    isVerifiedSeller = true,
                    location = "Giảng đường B",
                    timeAgo = "1 giờ trước"
                ),
                Product(
                    id = "res3",
                    title = "Giáo trình C++ Primer Plus (Tiếng Việt)",
                    price = 110000,
                    condition = "Như mới",
                    isVerifiedSeller = true,
                    location = "Sảnh KTX A1",
                    timeAgo = "2 ngày trước"
                ),
                Product(
                    id = "res4",
                    title = "Tập slide & Bài tập lớn OOP C++ có đáp án",
                    price = 0,
                    isFree = true,
                    condition = "Khá",
                    isVerifiedSeller = false,
                    location = "Cổng KTX",
                    timeAgo = "Hôm nay"
                )
            )
        )

        productAdapter = ProductAdapter(
            products = searchResultsList,
            onProductClick = { product ->
                Toast.makeText(this, "Xem sản phẩm: ${product.title}", Toast.LENGTH_SHORT).show()
            },
            onFavoriteToggle = { product, isFav ->
                val msg = if (isFav) "Đã lưu vào Yêu thích" else "Đã bỏ Yêu thích"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvSearchResults.apply {
            layoutManager = GridLayoutManager(this@SearchResultsActivity, 2)
            adapter = productAdapter
        }
    }

    private fun setupClickEvents() {
        binding.btnBackResults.setOnClickListener {
            finish()
        }

        binding.btnClearQuery.setOnClickListener {
            binding.etResultsQuery.text.clear()
            finish()
        }

        val openFilterListener = {
            val filterBottomSheet = FilterBottomSheetFragment.newInstance()
            filterBottomSheet.onFilterApplied = { price, cond, campus ->
                Toast.makeText(this, "Đã áp dụng: $price, $cond, $campus", Toast.LENGTH_SHORT).show()
            }
            filterBottomSheet.show(supportFragmentManager, "FilterBottomSheet")
        }

        binding.layoutFilterAction.setOnClickListener { openFilterListener() }
        binding.btnResultsFilter.setOnClickListener { openFilterListener() }

        binding.btnResetAllFilters.setOnClickListener {
            Toast.makeText(this, "Đã xóa tất cả bộ lọc", Toast.LENGTH_SHORT).show()
        }

        binding.btnSort.setOnClickListener {
            Toast.makeText(this, "Chọn cách sắp xếp (Giá tăng dần, mới nhất...)", Toast.LENGTH_SHORT).show()
        }

        binding.btnSwitchView.setOnClickListener {
            Toast.makeText(this, "Chuyển chế độ xem lưới / danh sách", Toast.LENGTH_SHORT).show()
        }

        binding.btnResetFiltersFallback.setOnClickListener {
            Toast.makeText(this, "Đã đặt lại bộ lọc", Toast.LENGTH_SHORT).show()
        }

        binding.btnPostWantedItem.setOnClickListener {
            Toast.makeText(this, "Mở form Đăng tìm đồ", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_QUERY = "extra_query"
    }
}
