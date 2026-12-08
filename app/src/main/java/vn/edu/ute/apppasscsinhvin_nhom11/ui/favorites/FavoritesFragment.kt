package vn.edu.ute.apppasscsinhvin_nhom11.ui.favorites

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.ProductAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentFavoritesBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var productAdapter: ProductAdapter
    private val allFavorites = mutableListOf<Product>()
    private val displayedFavorites = mutableListOf<Product>()
    private var currentFilterType: String = "ALL"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupFavoriteList()
        setupFilterChips()
        loadFavoritesFromDb()

        binding.btnFavExploreNow.setOnClickListener {
            (activity as? vn.edu.ute.apppasscsinhvin_nhom11.MainActivity)?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_home
        }
    }

    private fun loadFavoritesFromDb() {
        viewLifecycleOwner.lifecycleScope.launch {
            val ctx = context ?: return@launch
            val refreshed = FavoriteManager.refreshFromDb(ctx)
            if (_binding == null) return@launch
            allFavorites.clear()
            allFavorites.addAll(refreshed)
            filterFavorites(currentFilterType, showToast = false)
        }
    }

    private fun setupFavoriteList() {
        allFavorites.clear()
        allFavorites.addAll(FavoriteManager.getAllFavorites())

        displayedFavorites.clear()
        displayedFavorites.addAll(allFavorites)

        productAdapter = ProductAdapter(
            products = displayedFavorites,
            onProductClick = { product ->
                val intent = Intent(requireContext(), ProductDetailActivity::class.java).apply {
                    putExtra(ProductDetailActivity.EXTRA_ID, product.id)
                    putExtra(ProductDetailActivity.EXTRA_TITLE, product.title)
                    putExtra(ProductDetailActivity.EXTRA_PRICE, product.price)
                    putExtra(ProductDetailActivity.EXTRA_ORIGINAL_PRICE, product.originalPrice ?: 0L)
                    putExtra(ProductDetailActivity.EXTRA_CONDITION, product.condition)
                    putExtra(ProductDetailActivity.EXTRA_LOCATION, product.location)
                    putExtra(ProductDetailActivity.EXTRA_IS_FAVORITE, FavoriteManager.isFavorite(product))
                    putExtra(ProductDetailActivity.EXTRA_IMAGE_RES, product.imageResId ?: R.drawable.img_product_giai_tich)
                }
                startActivity(intent)
            },
            onFavoriteToggle = { product, isFav ->
                FavoriteManager.setFavorite(product, isFav)
                if (!isFav) {
                    allFavorites.removeAll { it.title == product.title || it.id == product.id }
                    displayedFavorites.removeAll { it.title == product.title || it.id == product.id }
                    productAdapter.notifyDataSetChanged()
                    updateSummaryMetrics()
                    Toast.makeText(requireContext(), "Đã gỡ ${product.title} khỏi Yêu thích", Toast.LENGTH_SHORT).show()
                }
            }
        )

        binding.rvFavorites.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
        }
        updateSummaryMetrics()
    }

    private fun setupFilterChips() {
        binding.chipFavAll.setOnClickListener {
            filterFavorites("ALL", showToast = false)
        }

        binding.chipFavBooks.setOnClickListener {
            filterFavorites("BOOKS", showToast = true)
        }

        binding.chipFavDorm.setOnClickListener {
            filterFavorites("DORM", showToast = true)
        }

        binding.chipFavDiscount.setOnClickListener {
            filterFavorites("DISCOUNT", showToast = true)
        }
    }

    private fun filterFavorites(filterType: String, showToast: Boolean = false) {
        currentFilterType = filterType
        displayedFavorites.clear()
        when (filterType) {
            "ALL" -> {
                displayedFavorites.addAll(allFavorites)
            }
            "BOOKS" -> {
                displayedFavorites.addAll(allFavorites.filter {
                    it.categoryId == "books" ||
                        it.title.contains("giáo trình", ignoreCase = true) ||
                        it.title.contains("sách", ignoreCase = true) ||
                        it.title.contains("tài liệu", ignoreCase = true)
                })
                if (showToast) Toast.makeText(requireContext(), "Đang hiển thị danh mục Sách & Giáo trình", Toast.LENGTH_SHORT).show()
            }
            "DORM" -> {
                displayedFavorites.addAll(allFavorites.filter {
                    it.categoryId == "dorm" || (
                        it.categoryId != "books" &&
                            !it.title.contains("giáo trình", ignoreCase = true) &&
                            !it.title.contains("sách", ignoreCase = true)
                    )
                })
                if (showToast) Toast.makeText(requireContext(), "Đang hiển thị danh mục Thiết bị KTX", Toast.LENGTH_SHORT).show()
            }
            "DISCOUNT" -> {
                displayedFavorites.addAll(allFavorites.filter {
                    (it.discountPercent ?: 0) > 0 || (it.originalPrice ?: 0L) > it.price
                })
                if (showToast) Toast.makeText(requireContext(), "Đang hiển thị món đồ Đang giảm giá", Toast.LENGTH_SHORT).show()
            }
        }
        productAdapter.notifyDataSetChanged()
        updateSummaryMetrics()
    }

    private fun updateSummaryMetrics() {
        if (_binding == null) return
        binding.chipFavAll.text = "Tất cả (${allFavorites.size})"
        binding.tvFavCountBadge.text = "${displayedFavorites.size} món đang lưu"
        val totalSavings = allFavorites.sumOf { product ->
            val orig = product.originalPrice ?: product.price
            (orig - product.price).coerceAtLeast(0L)
        }
        binding.tvTotalSavings.text = if (totalSavings > 0) {
            "~${SecurityUtils.formatVnd(totalSavings)}"
        } else {
            "0đ"
        }
        binding.layoutFavEmptyState.visibility = if (displayedFavorites.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()
        loadFavoritesFromDb()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = FavoritesFragment()
    }
}
