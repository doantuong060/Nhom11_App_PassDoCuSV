package vn.edu.ute.apppasscsinhvin_nhom11.ui.post

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentPostProductBinding

class PostProductFragment : Fragment() {

    private var _binding: FragmentPostProductBinding? = null
    private val binding get() = _binding!!

    private var currentSelectedCategory = "BOOKS" // BOOKS, TECH, DORM, TOOLS
    private var photoIndex = 0

    private val bookImages = listOf(
        R.drawable.img_product_giai_tich,
        R.drawable.img_listing_de_cuong,
        R.drawable.img_search_res_1,
        R.drawable.img_detail_giai_tich_1
    )

    private val techImages = listOf(
        R.drawable.img_search_res_2,
        R.drawable.img_product_tai_nghe,
        R.drawable.img_listing_tai_nghe_sony
    )

    private val dormImages = listOf(
        R.drawable.img_product_noi_com_dien,
        R.drawable.img_product_binh_giu_nhiet,
        R.drawable.img_listing_binh_giu_nhiet
    )

    private val toolsImages = listOf(
        R.drawable.img_product_ban_hoc_gap,
        R.drawable.img_listing_ban_gap
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBackPostProduct.setOnClickListener {
            val mainActivity = activity as? vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
            if (mainActivity != null) {
                mainActivity.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_home
            } else {
                activity?.onBackPressedDispatcher?.onBackPressed()
            }
        }

        setupCategorySelection()
        setupPhotoEvents()
        setupFreeSwitch()
        setupSubmitEvents()
    }

    private fun setupFreeSwitch() {
        binding.switchGiveFree.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.etPostPrice.setText("0")
                binding.etPostPrice.isEnabled = false
                Toast.makeText(requireContext(), "🎁 Đã bật chế độ Tặng miễn phí 0đ cho sinh viên!", Toast.LENGTH_SHORT).show()
            } else {
                binding.etPostPrice.isEnabled = true
                val restoredPrice = when (currentSelectedCategory) {
                    "BOOKS" -> "45000"
                    "TECH" -> "320000"
                    "DORM" -> "180000"
                    "TOOLS" -> "220000"
                    else -> "50000"
                }
                binding.etPostPrice.setText(restoredPrice)
            }
        }
    }

    private fun setupCategorySelection() {
        // Mặc định chọn Sách & Giáo trình -> hiện ảnh sách
        updateCategoryPreview("BOOKS")

        binding.chipCatBooks.setOnClickListener {
            updateCategoryPreview("BOOKS")
        }

        binding.chipCatTech.setOnClickListener {
            updateCategoryPreview("TECH")
        }

        binding.chipCatDorm.setOnClickListener {
            updateCategoryPreview("DORM")
        }

        binding.chipCatTools.setOnClickListener {
            updateCategoryPreview("TOOLS")
        }
    }

    private fun updateCategoryPreview(category: String) {
        currentSelectedCategory = category
        photoIndex = 0

        when (category) {
            "BOOKS" -> {
                binding.ivUploadedPreview.setImageResource(bookImages[0])
                binding.tvPhotoCategoryBadge.text = "📚 Ảnh thật: Sách & Giáo trình"
                binding.etPostTitle.setText("Giáo trình Giải tích 1 & 2 – NXB ĐHQG")
                binding.etPostPrice.setText("45000")
                Toast.makeText(requireContext(), "Đã chọn danh mục: Sách & Giáo trình (Ảnh sách tự động tải)", Toast.LENGTH_SHORT).show()
            }
            "TECH" -> {
                binding.ivUploadedPreview.setImageResource(techImages[0])
                binding.tvPhotoCategoryBadge.text = "💻 Ảnh thật: Đồ điện tử & Phụ kiện"
                binding.etPostTitle.setText("Máy tính Casio fx-580VN X")
                binding.etPostPrice.setText("320000")
                Toast.makeText(requireContext(), "Đã chọn danh mục: Đồ điện tử (Ảnh máy tính/tai nghe tự động tải)", Toast.LENGTH_SHORT).show()
            }
            "DORM" -> {
                binding.ivUploadedPreview.setImageResource(dormImages[0])
                binding.tvPhotoCategoryBadge.text = "🍳 Ảnh thật: Đồ dùng KTX & Gia dụng"
                binding.etPostTitle.setText("Nồi cơm điện mini 1L Lock&Lock")
                binding.etPostPrice.setText("180000")
                Toast.makeText(requireContext(), "Đã chọn danh mục: Đồ dùng KTX (Ảnh nồi cơm điện tự động tải)", Toast.LENGTH_SHORT).show()
            }
            "TOOLS" -> {
                binding.ivUploadedPreview.setImageResource(toolsImages[0])
                binding.tvPhotoCategoryBadge.text = "✏️ Ảnh thật: Dụng cụ học tập"
                binding.etPostTitle.setText("Bàn học gấp gọn sinh viên chân sắt")
                binding.etPostPrice.setText("220000")
                Toast.makeText(requireContext(), "Đã chọn danh mục: Dụng cụ học tập (Ảnh bàn học tự động tải)", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupPhotoEvents() {
        val cyclePhoto = {
            val list = when (currentSelectedCategory) {
                "BOOKS" -> bookImages
                "TECH" -> techImages
                "DORM" -> dormImages
                "TOOLS" -> toolsImages
                else -> bookImages
            }
            photoIndex = (photoIndex + 1) % list.size
            binding.ivUploadedPreview.setImageResource(list[photoIndex])
            Toast.makeText(requireContext(), "Đã đổi sang ảnh thật số ${photoIndex + 1}", Toast.LENGTH_SHORT).show()
        }

        binding.cardPhotoPreview.setOnClickListener { cyclePhoto() }
        binding.btnChangePhoto.setOnClickListener { cyclePhoto() }
        binding.layoutUploadPhotos.setOnClickListener { cyclePhoto() }
    }

    private fun setupSubmitEvents() {
        binding.switchGiveFree.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.etPostPrice.setText("0")
                binding.etPostPrice.isEnabled = false
            } else {
                binding.etPostPrice.isEnabled = true
                binding.etPostPrice.setText("45000")
            }
        }

        binding.btnSubmitPost.setOnClickListener {
            val title = binding.etPostTitle.text.toString().trim()
            val priceText = binding.etPostPrice.text.toString().trim()
            val isFree = binding.switchGiveFree.isChecked

            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập tiêu đề món đồ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (priceText.isEmpty() && !isFree) {
                Toast.makeText(requireContext(), "Vui lòng nhập giá hoặc chọn Tặng 0đ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val numericPrice = if (isFree) 0L else vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils.parseVnd(priceText)
            val categoryId = when (currentSelectedCategory) {
                "BOOKS" -> "books"
                "TECH" -> "electronics"
                "DORM" -> "dorm"
                "TOOLS" -> "tools"
                else -> "books"
            }
            val condition = when (binding.chipGroupPostCondition.checkedChipId) {
                R.id.chipCondLikeNew -> "Như mới"
                R.id.chipCondFair -> "Khá"
                else -> "Tốt"
            }
            val checkedHubChip = binding.root.findViewById<com.google.android.material.chip.Chip>(binding.chipGroupPostHub.checkedChipId)
            val hubName = checkedHubChip?.text?.toString()?.replace("📍 ", "")?.trim().orEmpty()
                .ifBlank { "Sảnh Thư viện" }
            val description = binding.etPostDescription.text.toString().trim()
            val imgList = when (currentSelectedCategory) {
                "BOOKS" -> bookImages
                "TECH" -> techImages
                "DORM" -> dormImages
                "TOOLS" -> toolsImages
                else -> bookImages
            }
            val chosenImageResId = imgList[photoIndex % imgList.size]

            binding.btnSubmitPost.isEnabled = false
            vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchWithView(this) {
                val ctx = context ?: return@launchWithView
                val created = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.createSingleListing(
                    context = ctx,
                    title = title,
                    categoryId = categoryId,
                    condition = condition,
                    price = numericPrice,
                    isFree = isFree,
                    hubName = hubName,
                    description = description,
                    imageResId = chosenImageResId
                )
                if (_binding != null) {
                    binding.btnSubmitPost.isEnabled = true
                }
                Toast.makeText(ctx, "🎉 Đã gửi tin đăng tới Ban Quản trị chờ duyệt!", Toast.LENGTH_SHORT).show()
                val intent = Intent(ctx, SingleListingSubmittedSuccessActivity::class.java).apply {
                    putExtra("EXTRA_PRODUCT_ID", created.id)
                    putExtra("EXTRA_PRODUCT_TITLE", created.title)
                    putExtra("EXTRA_PRODUCT_PRICE", created.price.toString())
                    putExtra("EXTRA_PRODUCT_LOCATION", created.hubName)
                }
                startActivity(intent)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = PostProductFragment()
    }
}
