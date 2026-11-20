package vn.edu.ute.apppasscsinhvin_nhom11.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.CampusHubAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.CategoryAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.ProductAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentHomeBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.CampusHub
import vn.edu.ute.apppasscsinhvin_nhom11.model.Category
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var hubAdapter: CampusHubAdapter
    private lateinit var productAdapter: ProductAdapter

    private val productList = mutableListOf<Product>()
    private val allProductsMaster = mutableListOf<Product>()

    private var currentCategoryId: String = "all"
    private var currentHubId: String? = null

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
            currentCategoryId = selectedCategory.id
            applyFilters()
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

        hubAdapter = CampusHubAdapter(hubs) { hub, isSelected ->
            currentHubId = if (isSelected) hub.id else null
            applyFilters()
            if (isSelected) {
                Toast.makeText(requireContext(), "📍 Lọc đồ tại: ${hub.name.replace("📍 ", "")}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "📍 Hiển thị tất cả địa điểm", Toast.LENGTH_SHORT).show()
            }
        }

        binding.rvCampusHubs.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = hubAdapter
        }
    }

    private fun applyFilters() {
        productList.clear()
        var filtered = allProductsMaster.toList()

        // 1. Filter by Category
        when (currentCategoryId) {
            "all" -> { /* No filter */ }
            "books" -> {
                filtered = filtered.filter {
                    it.title.contains("giáo trình", ignoreCase = true) ||
                    it.title.contains("sách", ignoreCase = true) ||
                    it.title.contains("tài liệu", ignoreCase = true) ||
                    it.title.contains("triết", ignoreCase = true)
                }
            }
            "electronics" -> {
                filtered = filtered.filter {
                    it.title.contains("tai nghe", ignoreCase = true) ||
                    it.title.contains("máy tính", ignoreCase = true) ||
                    it.title.contains("casio", ignoreCase = true)
                }
            }
            "dorm" -> {
                filtered = filtered.filter {
                    it.title.contains("nồi cơm", ignoreCase = true) ||
                    it.title.contains("bình giữ nhiệt", ignoreCase = true)
                }
            }
            "tools" -> {
                filtered = filtered.filter {
                    it.title.contains("bàn học", ignoreCase = true) ||
                    it.title.contains("dụng cụ", ignoreCase = true)
                }
            }
            else -> { /* No filter */ }
        }

        // 2. Filter by Location / Campus Hub
        currentHubId?.let { hubId ->
            when (hubId) {
                "hub1" -> { // Cổng KTX
                    filtered = filtered.filter { it.location.contains("Cổng KTX", ignoreCase = true) }
                }
                "hub2" -> { // Ký túc xá
                    filtered = filtered.filter {
                        it.location.contains("Ký túc xá", ignoreCase = true) ||
                        it.location.contains("KTX", ignoreCase = true)
                    }
                }
                "hub3" -> { // Thư viện
                    filtered = filtered.filter { it.location.contains("Thư viện", ignoreCase = true) }
                }
                "hub4" -> { // Căn tin
                    filtered = filtered.filter {
                        it.location.contains("Căn tin", ignoreCase = true) ||
                        it.location.contains("Căng tin", ignoreCase = true)
                    }
                }
                "hub5" -> { // Giảng đường A
                    filtered = filtered.filter {
                        it.location.contains("Giảng đường", ignoreCase = true) ||
                        it.location.contains("Sảnh A1", ignoreCase = true) ||
                        it.location.contains("A1", ignoreCase = true)
                    }
                }
            }
        }

        productList.addAll(filtered)
        if (::productAdapter.isInitialized) {
            productAdapter.notifyDataSetChanged()
        }
    }

    private fun setupProducts() {
        allProductsMaster.clear()
        allProductsMaster.addAll(
            listOf(
                Product(
                    id = "p1",
                    title = "Giáo trình Giải tích 1 & 2",
                    price = 100000,
                    originalPrice = 180000,
                    discountPercent = 44,
                    condition = "Tốt",
                    isVerifiedSeller = true,
                    location = "Thư viện ĐH Bách khoa",
                    timeAgo = "2h trước",
                    imageResId = R.drawable.img_product_giai_tich
                ),
                Product(
                    id = "p2",
                    title = "Bình giữ nhiệt Lock&Lock 500ml",
                    price = 80000,
                    originalPrice = 150000,
                    discountPercent = 47,
                    condition = "Như mới",
                    isVerifiedSeller = true,
                    location = "Ký túc xá khu B",
                    timeAgo = "1h trước",
                    imageResId = R.drawable.img_product_binh_giu_nhiet
                ),
                Product(
                    id = "p3",
                    title = "Bộ tài liệu Ôn thi Triết & Đề cương",
                    price = 0,
                    condition = "Khá",
                    isVerifiedSeller = false,
                    isFree = true,
                    location = "Cổng KTX",
                    timeAgo = "30p trước",
                    imageResId = R.drawable.img_product_tai_lieu_triet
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
                    timeAgo = "Hôm qua",
                    imageResId = R.drawable.img_product_noi_com_dien
                ),
                Product(
                    id = "p5",
                    title = "Bàn học gấp gọn sinh viên",
                    price = 220000,
                    condition = "Như mới",
                    isVerifiedSeller = true,
                    location = "Sảnh A1",
                    timeAgo = "Hôm nay",
                    imageResId = R.drawable.img_product_ban_hoc_gap
                ),
                Product(
                    id = "p6",
                    title = "Tai nghe Type-C chống ồn nhẹ",
                    price = 60000,
                    condition = "Tốt",
                    isVerifiedSeller = false,
                    location = "Căng tin",
                    timeAgo = "Hôm qua",
                    imageResId = R.drawable.img_product_tai_nghe
                )
            )
        )

        productAdapter = ProductAdapter(
            products = productList,
            onProductClick = { product ->
                val intent = Intent(requireContext(), ProductDetailActivity::class.java).apply {
                    putExtra(ProductDetailActivity.EXTRA_ID, product.id)
                    putExtra(ProductDetailActivity.EXTRA_TITLE, product.title)
                    putExtra(ProductDetailActivity.EXTRA_PRICE, product.price)
                    product.originalPrice?.let { putExtra(ProductDetailActivity.EXTRA_ORIGINAL_PRICE, it) }
                    product.discountPercent?.let { putExtra(ProductDetailActivity.EXTRA_DISCOUNT, it) }
                    putExtra(ProductDetailActivity.EXTRA_CONDITION, product.condition)
                    putExtra(ProductDetailActivity.EXTRA_LOCATION, product.location)
                    putExtra(ProductDetailActivity.EXTRA_IS_FAVORITE, vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.isFavorite(product))
                    product.imageResId?.let { putExtra(ProductDetailActivity.EXTRA_IMAGE_RES, it) }
                }
                startActivity(intent)
            },
            onFavoriteToggle = { product, isFav ->
                vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.setFavorite(product, isFav)
                val msg = if (isFav) "Đã lưu vào danh sách Yêu thích" else "Đã gỡ khỏi Yêu thích"
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        )

        productList.clear()
        productList.addAll(allProductsMaster)

        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
        }
    }

    private fun setupClickListeners() {
        // Tap greeting / avatar to open Profile tab
        binding.tvGreeting.setOnClickListener {
            (activity as? vn.edu.ute.apppasscsinhvin_nhom11.MainActivity)?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_profile
        }

        // Search bar
        binding.layoutSearchBar.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchActivity::class.java)
            startActivity(intent)
        }

        // Filter button
        binding.btnFilter.setOnClickListener {
            val filterBottomSheet = vn.edu.ute.apppasscsinhvin_nhom11.ui.search.FilterBottomSheetFragment.newInstance()
            filterBottomSheet.show(parentFragmentManager, "FilterBottomSheet")
        }

        // Verification banner
        binding.btnVerifyNow.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationActivity::class.java)
            startActivity(intent)
        }
        binding.layoutVerificationBanner.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationActivity::class.java)
            startActivity(intent)
        }

        // Green promo banner (Tuần lễ đồng hành)
        binding.layoutGreenBanner.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity::class.java)
            startActivity(intent)
        }

        // Campus selector in header & filter chip in section header
        binding.layoutCampusSelector.setOnClickListener {
            showCampusSelectorDialog()
        }
        binding.layoutFilterChip.setOnClickListener {
            showCampusSelectorDialog()
        }

        // Notifications
        binding.btnNotifications.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.notification.NotificationsActivity::class.java)
            startActivity(intent)
        }

        // View map (Bản đồ)
        binding.tvViewMap.setOnClickListener {
            showCampusMapBottomSheet()
        }

        // Load more
        binding.btnLoadMore.setOnClickListener {
            Toast.makeText(requireContext(), "Đang tải thêm sản phẩm sinh viên...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showCampusMapBottomSheet() {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottom_sheet_campus_map, null)
        bottomSheetDialog.setContentView(view)

        view.findViewById<View>(R.id.btnClose)?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        view.findViewById<View>(R.id.itemHubAll)?.setOnClickListener {
            hubAdapter.setSelectedHubId(null)
            currentHubId = null
            applyFilters()
            Toast.makeText(requireContext(), "Hiển thị tất cả địa điểm", Toast.LENGTH_SHORT).show()
            bottomSheetDialog.dismiss()
        }

        view.findViewById<View>(R.id.itemHubGate)?.setOnClickListener {
            selectHubAndFilter("hub1", "Cổng KTX", 0)
            bottomSheetDialog.dismiss()
        }

        view.findViewById<View>(R.id.itemHubDorm)?.setOnClickListener {
            selectHubAndFilter("hub2", "Ký túc xá", 1)
            bottomSheetDialog.dismiss()
        }

        view.findViewById<View>(R.id.itemHubLibrary)?.setOnClickListener {
            selectHubAndFilter("hub3", "Thư viện", 2)
            bottomSheetDialog.dismiss()
        }

        view.findViewById<View>(R.id.itemHubCanteen)?.setOnClickListener {
            selectHubAndFilter("hub4", "Căn tin", 3)
            bottomSheetDialog.dismiss()
        }

        view.findViewById<View>(R.id.itemHubHallA)?.setOnClickListener {
            selectHubAndFilter("hub5", "Giảng đường A", 4)
            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()
    }

    private fun selectHubAndFilter(hubId: String, hubName: String, position: Int) {
        hubAdapter.setSelectedHubId(hubId)
        currentHubId = hubId
        applyFilters()
        binding.rvCampusHubs.smoothScrollToPosition(position)
        Toast.makeText(requireContext(), "📍 Lọc đồ tại: $hubName", Toast.LENGTH_SHORT).show()
    }

    private fun showCampusSelectorDialog() {
        val campuses = arrayOf(
            "Đà Nẵng Campus (Khuôn viên chính)",
            "Hòa Khánh Campus (Khu Bách Khoa)",
            "Khu đô thị ĐHQG (Khu Ký túc xá)",
            "Việt Hàn Campus (VKU)",
            "Tất cả các cơ sở"
        )
        val shortNames = arrayOf(
            "Đà Nẵng Campus",
            "Hòa Khánh Campus",
            "Khu ĐHQG",
            "Việt Hàn Campus",
            "Tất cả trường"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Chọn cơ sở / Khuôn viên")
            .setItems(campuses) { _, which ->
                val selectedName = shortNames[which]
                binding.tvCampusName.text = selectedName
                binding.tvFilterCount.text = selectedName
                Toast.makeText(requireContext(), "Đã chọn cơ sở: ${campuses[which]}", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        if (::productAdapter.isInitialized) {
            productAdapter.notifyDataSetChanged()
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
