package vn.edu.ute.apppasscsinhvin_nhom11.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.CampusHubAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.CategoryAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.ProductAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentHomeBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.CampusHub
import vn.edu.ute.apppasscsinhvin_nhom11.model.Category
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var hubAdapter: CampusHubAdapter
    private lateinit var productAdapter: ProductAdapter

    private val productList = mutableListOf<Product>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCategories()
        setupCampusHubs()
        setupProducts()
        setupClickListeners()
    }

    private fun setupCategories() {
        val categories = mutableListOf(
            Category("all", "Tất cả", true),
            Category("books", "Sách & Giáo trình"),
            Category("tools", "Dụng cụ học tập"),
            Category("electronics", "Đồ điện tử & Phụ kiện"),
            Category("dorm", "Đồ dùng KTX & Gia dụng"),
            Category("fashion", "Thời trang & Đồng phục"),
            Category("vehicles", "Xe cộ & Khác")
        )

        categoryAdapter = CategoryAdapter(categories) { selectedCategory ->
            Toast.makeText(requireContext(), "Danh mục: ${selectedCategory.name}", Toast.LENGTH_SHORT).show()
        }

        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
        }
    }

    private fun setupCampusHubs() {
        val hubs = listOf(
            CampusHub("hub1", "📍 Cổng KTX"),
            CampusHub("hub2", "📍 Ký túc xá"),
            CampusHub("hub3", "📍 Thư viện"),
            CampusHub("hub4", "📍 Căn tin"),
            CampusHub("hub5", "📍 Giảng đường A")
        )

        hubAdapter = CampusHubAdapter(hubs) { hub ->
            Toast.makeText(requireContext(), "Điểm hẹn: ${hub.name}", Toast.LENGTH_SHORT).show()
        }

        binding.rvCampusHubs.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = hubAdapter
        }
    }

    private fun setupProducts() {
        productList.clear()
        productList.addAll(
            listOf(
                Product(
                    id = "p1",
                    title = "Giáo trình Giải tích 1 & 2 – NXB ĐHQG",
                    price = 45000,
                    originalPrice = 120000,
                    discountPercent = 62,
                    condition = "Mới 95%",
                    isVerifiedSeller = true,
                    location = "Sảnh Thư viện",
                    timeAgo = "15p trước"
                ),
                Product(
                    id = "p2",
                    title = "Máy tính Casio fx-580VN X",
                    price = 320000,
                    originalPrice = 650000,
                    discountPercent = 51,
                    condition = "Tốt",
                    isVerifiedSeller = true,
                    location = "Giảng đường B",
                    timeAgo = "1 giờ trước"
                ),
                Product(
                    id = "p3",
                    title = "Bộ tài liệu Ôn thi Triết & Đề cương",
                    price = 0,
                    condition = "Khá",
                    isVerifiedSeller = false,
                    isFree = true,
                    location = "Cổng KTX",
                    timeAgo = "30p trước"
                ),
                Product(
                    id = "p4",
                    title = "Nồi cơm điện mini 1L Lock&Lock",
                    price = 180000,
                    originalPrice = 350000,
                    discountPercent = 48,
                    condition = "Tốt",
                    isVerifiedSeller = true,
                    location = "Ký túc xá",
                    timeAgo = "Hôm qua"
                ),
                Product(
                    id = "p5",
                    title = "Bàn học gấp gọn sinh viên",
                    price = 220000,
                    condition = "Như mới",
                    isVerifiedSeller = true,
                    location = "Sảnh A1",
                    timeAgo = "Hôm nay"
                ),
                Product(
                    id = "p6",
                    title = "Tai nghe Type-C chống ồn nhẹ",
                    price = 60000,
                    condition = "Tốt",
                    isVerifiedSeller = false,
                    location = "Căng tin",
                    timeAgo = "Hôm qua"
                )
            )
        )

        productAdapter = ProductAdapter(
            products = productList,
            onProductClick = { product ->
                val intent = android.content.Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity::class.java).apply {
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_TITLE, product.title)
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_PRICE, product.price)
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_ORIGINAL_PRICE, product.originalPrice ?: 0L)
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_DISCOUNT, product.discountPercent ?: 0)
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_CONDITION, product.condition)
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_LOCATION, product.location)
                }
                startActivity(intent)
            },
            onFavoriteToggle = { product, isFav ->
                val msg = if (isFav) "Đã lưu vào Yêu thích" else "Đã bỏ Yêu thích"
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
        }
    }

    private fun setupClickListeners() {
        // Search bar
        binding.layoutSearchBar.setOnClickListener {
            val intent = android.content.Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchActivity::class.java)
            startActivity(intent)
        }

        // Filter button
        binding.btnFilter.setOnClickListener {
            val filterBottomSheet = vn.edu.ute.apppasscsinhvin_nhom11.ui.search.FilterBottomSheetFragment.newInstance()
            filterBottomSheet.onFilterApplied = { price, cond, campus ->
                android.widget.Toast.makeText(requireContext(), "Đã lọc: $price, $cond, $campus", android.widget.Toast.LENGTH_SHORT).show()
            }
            filterBottomSheet.show(parentFragmentManager, "FilterBottomSheet")
        }

        // Verification banner
        binding.btnVerifyNow.setOnClickListener {
            Toast.makeText(requireContext(), "Chuyển tới luồng Xác minh sinh viên KYC", Toast.LENGTH_SHORT).show()
        }

        // Campus selector
        binding.layoutCampusSelector.setOnClickListener {
            Toast.makeText(requireContext(), "Chọn khuôn viên / Campus", Toast.LENGTH_SHORT).show()
        }

        // Notifications
        binding.btnNotifications.setOnClickListener {
            Toast.makeText(requireContext(), "Mở Trung tâm Thông báo", Toast.LENGTH_SHORT).show()
        }

        // View map
        binding.tvViewMap.setOnClickListener {
            Toast.makeText(requireContext(), "Mở Bản đồ điểm nhận đồ trong trường", Toast.LENGTH_SHORT).show()
        }

        // Load more
        binding.btnLoadMore.setOnClickListener {
            Toast.makeText(requireContext(), "Đang tải thêm sản phẩm sinh viên...", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = HomeFragment()
    }
}
