package vn.edu.ute.apppasscsinhvin_nhom11.ui.favorites

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.ProductAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentFavoritesBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var productAdapter: ProductAdapter
    private val favoriteList = mutableListOf<Product>()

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
    }

    private fun setupFavoriteList() {
        favoriteList.clear()
        favoriteList.addAll(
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
                    timeAgo = "15p trước"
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
                    timeAgo = "1 giờ trước"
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
                    timeAgo = "Hôm qua"
                ),
                Product(
                    id = "fav4",
                    title = "Bàn học gấp gọn sinh viên",
                    price = 220000,
                    condition = "Như mới",
                    isVerifiedSeller = true,
                    isFavorite = true,
                    location = "Sảnh A1",
                    timeAgo = "Hôm nay"
                )
            )
        )

        productAdapter = ProductAdapter(
            products = favoriteList,
            onProductClick = { product ->
                val intent = Intent(requireContext(), ProductDetailActivity::class.java).apply {
                    putExtra(ProductDetailActivity.EXTRA_TITLE, product.title)
                    putExtra(ProductDetailActivity.EXTRA_PRICE, product.price)
                    putExtra(ProductDetailActivity.EXTRA_ORIGINAL_PRICE, product.originalPrice ?: 0L)
                    putExtra(ProductDetailActivity.EXTRA_DISCOUNT, product.discountPercent ?: 0)
                    putExtra(ProductDetailActivity.EXTRA_CONDITION, product.condition)
                    putExtra(ProductDetailActivity.EXTRA_LOCATION, product.location)
                }
                startActivity(intent)
            },
            onFavoriteToggle = { product, isFav ->
                if (!isFav) {
                    favoriteList.remove(product)
                    productAdapter.notifyDataSetChanged()
                    binding.tvFavCountBadge.text = "${favoriteList.size} món đang lưu"
                    if (favoriteList.isEmpty()) {
                        binding.layoutFavEmptyState.visibility = View.VISIBLE
                        binding.rvFavorites.visibility = View.GONE
                    }
                    Toast.makeText(requireContext(), "Đã bỏ ${product.title} khỏi Yêu thích", Toast.LENGTH_SHORT).show()
                }
            }
        )

        binding.rvFavorites.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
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
