package vn.edu.ute.apppasscsinhvin_nhom11.ui.favorites

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.ProductAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentFavoritesBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var productAdapter: ProductAdapter
    private val allFavorites = mutableListOf<Product>()
    private val displayedFavorites = mutableListOf<Product>()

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

        binding.btnFavExploreNow.setOnClickListener {
            (activity as? vn.edu.ute.apppasscsinhvin_nhom11.MainActivity)?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_home
        }
    }

    private fun setupFavoriteList() {
        allFavorites.clear()
        allFavorites.addAll(
            listOf(
                Product(
                    id = "fav1",
                    title = "Giáo trình Giải tích 1 & 2 – NXB ĐHQG",
                    price = 45000,
                    originalPrice = 120000,
                    discountPercent = 62,
                    condition = "Mới 95%",
                    isVerifiedSeller = true,
                    isFavorite = true,
                    location = "Sảnh Thư viện",
                    timeAgo = "15p trước",
                    imageResId = R.drawable.img_product_giai_tich
                ),
                Product(
                    id = "fav2",
                    title = "Máy tính Casio fx-580VN X",
                    price = 320000,
                    originalPrice = 650000,
                    discountPercent = 51,
                    condition = "Tốt",
                    isVerifiedSeller = true,
                    isFavorite = true,
                    location = "Giảng đường B",
                    timeAgo = "1 giờ trước",
                    imageResId = R.drawable.img_search_res_2
                ),
                Product(
                    id = "fav3",
                    title = "Nồi cơm điện mini 1L Lock&Lock",
                    price = 180000,
                    originalPrice = 350000,
                    discountPercent = 48,
                    condition = "Tốt",
                    isVerifiedSeller = true,
                    isFavorite = true,
                    location = "Ký túc xá",
                    timeAgo = "Hôm qua",
                    imageResId = R.drawable.img_product_noi_com_dien
                ),
                Product(
                    id = "fav4",
                    title = "Bàn học gấp gọn sinh viên",
                    price = 220000,
                    condition = "Như mới",
                    isVerifiedSeller = true,
                    isFavorite = true,
                    location = "Sảnh A1",
                    timeAgo = "Hôm nay",
                    imageResId = R.drawable.img_product_ban_hoc_gap
                )
            )
        )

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
                    putExtra(ProductDetailActivity.EXTRA_IS_FAVORITE, vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.isFavorite(product))
                    putExtra(ProductDetailActivity.EXTRA_IMAGE_RES, product.imageResId ?: R.drawable.img_product_giai_tich)
                }
                startActivity(intent)
            },
            onFavoriteToggle = { product, isFav ->
                if (!isFav) {
                    allFavorites.remove(product)
                    displayedFavorites.remove(product)
                    productAdapter.notifyDataSetChanged()
                    binding.tvFavCountBadge.text = "${displayedFavorites.size} món đang lưu"
                    if (displayedFavorites.isEmpty()) {
                        binding.layoutFavEmptyState.visibility = View.VISIBLE
                    }
                    Toast.makeText(requireContext(), "Đã gỡ ${product.title} khỏi Yêu thích", Toast.LENGTH_SHORT).show()
                }
            }
        )

        binding.rvFavorites.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
        }
    }

    private fun setupFilterChips() {
        binding.chipFavAll.setOnClickListener {
            filterFavorites("ALL")
        }

        binding.chipFavBooks.setOnClickListener {
            filterFavorites("BOOKS")
        }

        binding.chipFavDorm.setOnClickListener {
            filterFavorites("DORM")
        }

        binding.chipFavDiscount.setOnClickListener {
            filterFavorites("DISCOUNT")
        }
    }

    private fun filterFavorites(filterType: String) {
        displayedFavorites.clear()
        when (filterType) {
            "ALL" -> {
                displayedFavorites.addAll(allFavorites)
            }
            "BOOKS" -> {
                // Chỉ hiện sách giáo trình
                displayedFavorites.addAll(allFavorites.filter { it.title.contains("giáo trình", ignoreCase = true) || it.title.contains("sách", ignoreCase = true) })
                Toast.makeText(requireContext(), "Đang hiển thị danh mục Sách & Giáo trình", Toast.LENGTH_SHORT).show()
            }
            "DORM" -> {
                // Hiện thiết bị KTX
                displayedFavorites.addAll(allFavorites.filter { !it.title.contains("giáo trình", ignoreCase = true) && !it.title.contains("sách", ignoreCase = true) })
                Toast.makeText(requireContext(), "Đang hiển thị danh mục Thiết bị KTX", Toast.LENGTH_SHORT).show()
            }
            "DISCOUNT" -> {
                displayedFavorites.addAll(allFavorites.filter { (it.discountPercent ?: 0) > 0 })
                Toast.makeText(requireContext(), "Đang hiển thị món đồ Đang giảm giá", Toast.LENGTH_SHORT).show()
            }
        }
        productAdapter.notifyDataSetChanged()
        binding.tvFavCountBadge.text = "${displayedFavorites.size} món đang lưu"

        binding.layoutFavEmptyState.visibility = if (displayedFavorites.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()
        if (::productAdapter.isInitialized) {
            displayedFavorites.clear()
            displayedFavorites.addAll(allFavorites.filter { vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.isFavorite(it) })
            productAdapter.notifyDataSetChanged()
            binding.tvFavCountBadge.text = "${displayedFavorites.size} món đang lưu"
            binding.layoutFavEmptyState.visibility = if (displayedFavorites.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = FavoritesFragment()
    }
}
