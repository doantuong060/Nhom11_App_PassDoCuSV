package vn.edu.ute.apppasscsinhvin_nhom11.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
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

    private var currentCampusId: String = "campus_all"
    private var currentCategoryId: String = "all"
    private var currentHubId: String? = null

    private var currentPage = 1
    private val maxPages = 3

    private val extraProductsPool = listOf(
        Product(
            id = "p9",
            title = "Máy tính Casio fx-580VN X",
            price = 380000,
            originalPrice = 650000,
            discountPercent = 42,
            condition = "Như mới 98%",
            isVerifiedSeller = true,
            location = "Thư viện ĐH Bách khoa",
            timeAgo = "5h trước",
            imageResId = R.drawable.img_search_res_2
        ),
        Product(
            id = "p10",
            title = "Giáo trình Đại số tuyến tính",
            price = 45000,
            originalPrice = 90000,
            discountPercent = 50,
            condition = "Tốt 90%",
            isVerifiedSeller = true,
            location = "Ký túc xá khu A",
            timeAgo = "6h trước",
            imageResId = R.drawable.img_detail_rel_1
        ),
        Product(
            id = "p11",
            title = "Vở bài tập Vật lý đại cương 1",
            price = 0,
            condition = "Khá",
            isVerifiedSeller = false,
            isFree = true,
            location = "Cổng KTX",
            timeAgo = "7h trước",
            imageResId = R.drawable.img_detail_rel_3
        ),
        Product(
            id = "p12",
            title = "Combo Đề thi & Đáp án Giải tích",
            price = 30000,
            originalPrice = 60000,
            discountPercent = 50,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "Ký túc xá khu B",
            timeAgo = "8h trước",
            imageResId = R.drawable.img_detail_rel_4
        ),
        Product(
            id = "p13",
            title = "Giáo trình Lập trình C++ & Hướng đối tượng",
            price = 65000,
            originalPrice = 120000,
            discountPercent = 46,
            condition = "Như mới",
            isVerifiedSeller = true,
            location = "Sảnh A1",
            timeAgo = "10h trước",
            imageResId = R.drawable.img_search_res_1
        ),
        Product(
            id = "p14",
            title = "Đèn học LED chống cận cắm USB",
            price = 85000,
            originalPrice = 160000,
            discountPercent = 47,
            condition = "Tốt",
            isVerifiedSeller = false,
            location = "Ký túc xá",
            timeAgo = "Hôm qua",
            imageResId = R.drawable.img_combo_lamp
        ),
        Product(
            id = "p15",
            title = "Combo Giáo trình Năm 1 Tân sinh viên",
            price = 150000,
            originalPrice = 280000,
            discountPercent = 46,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "Xưởng cơ khí UTE Đà Nẵng",
            timeAgo = "Hôm qua",
            imageResId = R.drawable.img_search_res_5
        ),
        Product(
            id = "p16",
            title = "Áo khoác đồng phục trường ĐHBK size L",
            price = 90000,
            originalPrice = 180000,
            discountPercent = 50,
            condition = "Mới 95%",
            isVerifiedSeller = true,
            location = "Căng tin",
            timeAgo = "2 ngày trước",
            imageResId = R.drawable.img_search_res_6
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    private var allCategoryList = mutableListOf<Category>()
    private var currentHubList = listOf<CampusHub>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCategories()
        setupCampusHubs()
        setupProducts()
        setupClickListeners()
        loadHomeDataFromDb(showLoadingToast = false)
    }

    private fun loadHomeDataFromDb(showLoadingToast: Boolean = false) {
        vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchWithView(this) {
            val ctx = context ?: return@launchWithView
            val user = vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository.getCurrentUser(ctx)
            vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.refreshFromDb(ctx)
            val dbProducts = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.getActiveProductsFromDb(ctx)
            val dbCategories = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.getCategories(ctx)
            val dbHubs = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.getHubsForCampus(ctx, currentCampusId)

            if (_binding == null) return@launchWithView

            if (user != null) {
                val displayFirstName = user.nickname.ifBlank { user.fullName }
                binding.tvGreeting.text = "Chào $displayFirstName! 👋"
                vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.bindImage(
                    ctx,
                    binding.ivHomeAvatar,
                    user.avatarResName,
                    user.avatarUri,
                    R.drawable.img_avatar_le_minh_anh
                )
                binding.layoutVerificationBanner.visibility =
                    if (user.verificationStatus == "VERIFIED") View.GONE else View.VISIBLE
            }

            if (dbCategories.isNotEmpty()) {
                allCategoryList.clear()
                allCategoryList.addAll(dbCategories.map { cat ->
                    Category(cat.id, cat.name, cat.id == currentCategoryId)
                })
                categoryAdapter = CategoryAdapter(allCategoryList) { selectedCategory ->
                    currentCategoryId = selectedCategory.id
                    applyFilters()
                    Toast.makeText(requireContext(), "Danh mục: ${selectedCategory.name}", Toast.LENGTH_SHORT).show()
                }
                binding.rvCategories.adapter = categoryAdapter
            }

            if (dbHubs.isNotEmpty()) {
                val hubs = dbHubs.map { h ->
                    CampusHub(h.id, if (h.id == "hub_all") "📍 ${h.name}" else "📍 ${h.name}")
                }
                bindHubAdapter(hubs)
            }

            allProductsMaster.clear()
            allProductsMaster.addAll(dbProducts)
            applyFilters()

            if (showLoadingToast) {
                Toast.makeText(ctx, "Đã cập nhật dữ liệu mới nhất", Toast.LENGTH_SHORT).show()
            }
        }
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
        allCategoryList.clear()
        allCategoryList.addAll(categories)

        categoryAdapter = CategoryAdapter(allCategoryList) { selectedCategory ->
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
        bindHubAdapter(hubs)
        binding.rvCampusHubs.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
    }

    private fun bindHubAdapter(hubs: List<CampusHub>) {
        currentHubList = hubs
        hubAdapter = CampusHubAdapter(hubs) { hub, isSelected ->
            currentHubId = if (isSelected && hub.id != "hub_all") hub.id else null
            applyFilters()
            if (isSelected && hub.id != "hub_all") {
                Toast.makeText(requireContext(), "📍 Lọc đồ tại: ${hub.name.replace("📍 ", "")}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "📍 Hiển thị tất cả địa điểm", Toast.LENGTH_SHORT).show()
            }
        }
        hubAdapter.setSelectedHubId(currentHubId)
        binding.rvCampusHubs.adapter = hubAdapter
    }

    private fun updateCampusHubsForCampus(campusId: String) {
        vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchWithView(this) {
            val ctx = context ?: return@launchWithView
            val dbHubs = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.getHubsForCampus(ctx, campusId)
            if (_binding == null) return@launchWithView
            val hubs = dbHubs.map { h -> CampusHub(h.id, "📍 ${h.name}") }
            bindHubAdapter(hubs)
        }
    }

    private fun applyFilters() {
        if (_binding == null) return
        val selectedHubName = currentHubId?.let { id ->
            when (id) {
                "hub1" -> "Cổng KTX"
                "hub2" -> "Ký túc xá"
                "hub3" -> "Thư viện"
                "hub4" -> "Căn tin"
                "hub5" -> "Giảng đường"
                else -> currentHubList.firstOrNull { it.id == id }?.name?.replace("📍 ", "")
            }
        }

        val campusFilter = when (currentCampusId) {
            "campus_all" -> null
            else -> currentCampusId
        }

        val filteredAll = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.filterProductList(
            source = allProductsMaster,
            campus = campusFilter,
            categoryId = currentCategoryId,
            hubName = selectedHubName
        )

        val displayLimit = (currentPage * 8).coerceAtLeast(8)
        val displayed = filteredAll.take(displayLimit)

        productList.clear()
        productList.addAll(displayed)
        if (::productAdapter.isInitialized) {
            productAdapter.notifyDataSetChanged()
        }
        binding.tvItemCountSummary.text = "Đang hiển thị ${productList.size} trên ${filteredAll.size} món đồ"

        if (displayed.size >= filteredAll.size && allProductsMaster.isNotEmpty()) {
            binding.btnLoadMore.isEnabled = false
            binding.btnLoadMore.text = "✓ Đã hiển thị tất cả sản phẩm (${filteredAll.size})"
            binding.btnLoadMore.strokeColor = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#94A3B8"))
            binding.btnLoadMore.setTextColor(android.graphics.Color.parseColor("#64748B"))
            binding.btnLoadMore.setIconResource(0)
        } else {
            binding.btnLoadMore.isEnabled = true
            binding.btnLoadMore.text = "Tải thêm sản phẩm sinh viên"
            binding.btnLoadMore.setTextColor(android.graphics.Color.parseColor("#0D6C4B"))
        }
    }

    private fun setupProducts() {
        allProductsMaster.clear()

        productAdapter = ProductAdapter(
            products = productList,
            onProductClick = { product ->
                if (product.listingType == "COMBO") {
                    val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity::class.java).apply {
                        putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity.EXTRA_COMBO_ID, product.id)
                    }
                    startActivity(intent)
                } else {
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
                }
            },
            onFavoriteToggle = { product, isFav ->
                vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.setFavorite(product, isFav)
                val msg = if (isFav) "Đã lưu vào danh sách Yêu thích" else "Đã gỡ khỏi Yêu thích"
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        )

        productList.clear()

        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
        }
    }

    private fun setupClickListeners() {
        // Tap greeting / avatar to open Profile tab
        val openProfile = View.OnClickListener {
            (activity as? vn.edu.ute.apppasscsinhvin_nhom11.MainActivity)?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_profile
        }
        binding.tvGreeting.setOnClickListener(openProfile)
        binding.ivHomeAvatar.setOnClickListener(openProfile)
        binding.cardHomeAvatar.setOnClickListener(openProfile)

        // Search bar
        binding.layoutSearchBar.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchActivity::class.java)
            startActivity(intent)
        }

        // Filter button
        binding.btnFilter.setOnClickListener {
            val filterBottomSheet = vn.edu.ute.apppasscsinhvin_nhom11.ui.search.FilterBottomSheetFragment.newInstance()
            filterBottomSheet.onFilterApplied = { price, cond, campus, verified ->
                val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchResultsActivity::class.java).apply {
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchResultsActivity.EXTRA_QUERY, "")
                    price?.let { putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchResultsActivity.EXTRA_PRICE, it) }
                    cond?.let { putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchResultsActivity.EXTRA_CONDITION, it) }
                    campus?.let { putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchResultsActivity.EXTRA_CAMPUS, it) }
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchResultsActivity.EXTRA_VERIFIED_ONLY, verified)
                }
                startActivity(intent)
            }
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

        // Load more products
        binding.btnLoadMore.setOnClickListener {
            loadMoreProducts()
        }
    }

    private fun loadMoreProducts() {
        currentPage++
        applyFilters()
        Toast.makeText(requireContext(), "Đã cập nhật danh sách sản phẩm!", Toast.LENGTH_SHORT).show()
    }

    private fun showCampusMapBottomSheet() {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottom_sheet_campus_map, null)
        bottomSheetDialog.setContentView(view)

        view.findViewById<View>(R.id.btnClose)?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        val checkAll = view.findViewById<ImageView>(R.id.ivCheckHubAll)
        val checkGate = view.findViewById<ImageView>(R.id.ivCheckHubGate)
        val checkDorm = view.findViewById<ImageView>(R.id.ivCheckHubDorm)
        val checkLibrary = view.findViewById<ImageView>(R.id.ivCheckHubLibrary)
        val checkCanteen = view.findViewById<ImageView>(R.id.ivCheckHubCanteen)
        val checkHallA = view.findViewById<ImageView>(R.id.ivCheckHubHallA)

        val activeId = currentHubId ?: "hub_all"
        checkAll?.visibility = if (activeId == "hub_all") View.VISIBLE else View.GONE
        checkGate?.visibility = if (activeId == "hub1") View.VISIBLE else View.GONE
        checkDorm?.visibility = if (activeId == "hub2") View.VISIBLE else View.GONE
        checkLibrary?.visibility = if (activeId == "hub3") View.VISIBLE else View.GONE
        checkCanteen?.visibility = if (activeId == "hub4") View.VISIBLE else View.GONE
        checkHallA?.visibility = if (activeId == "hub5") View.VISIBLE else View.GONE

        view.findViewById<View>(R.id.itemHubAll)?.setOnClickListener {
            hubAdapter.setSelectedHubId(null)
            currentHubId = null
            applyFilters()
            binding.rvCampusHubs.smoothScrollToPosition(0)
            Toast.makeText(requireContext(), "📍 Hiển thị tất cả địa điểm", Toast.LENGTH_SHORT).show()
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
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottom_sheet_choose_campus, null)
        bottomSheetDialog.setContentView(view)

        // Nút đóng
        view.findViewById<View>(R.id.btnCloseCampus)?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        // Cập nhật dấu check hiện tại
        val checkAll = view.findViewById<ImageView>(R.id.ivCheckCampusAll)
        val checkBK = view.findViewById<ImageView>(R.id.ivCheckCampusBK)
        val checkKTX = view.findViewById<ImageView>(R.id.ivCheckCampusKTX)
        val checkUTE = view.findViewById<ImageView>(R.id.ivCheckCampusUTE)
        val checkVKU = view.findViewById<ImageView>(R.id.ivCheckCampusVKU)
        val checkDUE = view.findViewById<ImageView>(R.id.ivCheckCampusDUE)

        checkAll?.visibility = if (currentCampusId == "campus_all") View.VISIBLE else View.GONE
        checkBK?.visibility = if (currentCampusId == "campus_bk") View.VISIBLE else View.GONE
        checkKTX?.visibility = if (currentCampusId == "campus_ktx") View.VISIBLE else View.GONE
        checkUTE?.visibility = if (currentCampusId == "campus_ute") View.VISIBLE else View.GONE
        checkVKU?.visibility = if (currentCampusId == "campus_vku") View.VISIBLE else View.GONE
        checkDUE?.visibility = if (currentCampusId == "campus_due") View.VISIBLE else View.GONE

        val selectCampus = { campusId: String, shortName: String, fullName: String ->
            currentCampusId = campusId
            binding.tvCampusName.text = shortName
            binding.tvFilterCount.text = shortName
            currentHubId = null
            updateCampusHubsForCampus(campusId)
            applyFilters()
            Toast.makeText(requireContext(), "📍 Đã chọn cơ sở: $fullName", Toast.LENGTH_SHORT).show()
            bottomSheetDialog.dismiss()
        }

        view.findViewById<View>(R.id.itemCampusAll)?.setOnClickListener {
            selectCampus("campus_all", "Tất cả trường", "Tất cả các trường & cơ sở")
        }
        view.findViewById<View>(R.id.itemCampusBK)?.setOnClickListener {
            selectCampus("campus_bk", "ĐH Bách Khoa", "ĐH Bách Khoa – ĐH Đà Nẵng")
        }
        view.findViewById<View>(R.id.itemCampusKTX)?.setOnClickListener {
            selectCampus("campus_ktx", "Khu Ký túc xá", "Khu Ký túc xá tập trung")
        }
        view.findViewById<View>(R.id.itemCampusUTE)?.setOnClickListener {
            selectCampus("campus_ute", "ĐH Sư Phạm KT", "ĐH Sư Phạm Kỹ Thuật (UTE)")
        }
        view.findViewById<View>(R.id.itemCampusVKU)?.setOnClickListener {
            selectCampus("campus_vku", "VKU Campus", "ĐH CNTT & TT Việt - Hàn (VKU)")
        }
        view.findViewById<View>(R.id.itemCampusDUE)?.setOnClickListener {
            selectCampus("campus_due", "ĐH Kinh Tế", "ĐH Kinh Tế – ĐH Đà Nẵng")
        }

        bottomSheetDialog.show()
    }

    override fun onResume() {
        super.onResume()
        loadHomeDataFromDb(showLoadingToast = false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = HomeFragment()
    }
}
