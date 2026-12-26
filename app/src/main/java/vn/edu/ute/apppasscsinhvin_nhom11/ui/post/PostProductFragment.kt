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
    private var customPhotoUri: String? = null
    private val imagePicker = vn.edu.ute.apppasscsinhvin_nhom11.ui.common.MediaImagePickerHelper(this) { context }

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
        val hasCustomPhoto = !customPhotoUri.isNullOrBlank()

        when (category) {
            "BOOKS" -> {
                if (!hasCustomPhoto) {
                    binding.ivUploadedPreview.setImageResource(bookImages[0])
                    binding.tvPhotoCategoryBadge.text = "📚 Ảnh gợi ý: Sách & Giáo trình"
                }
                binding.etPostTitle.setText("Giáo trình Giải tích 1 & 2 – NXB ĐHQG")
                binding.etPostPrice.setText("45000")
                Toast.makeText(requireContext(), "Đã chọn danh mục: Sách & Giáo trình", Toast.LENGTH_SHORT).show()
            }
            "TECH" -> {
                if (!hasCustomPhoto) {
                    binding.ivUploadedPreview.setImageResource(techImages[0])
                    binding.tvPhotoCategoryBadge.text = "💻 Ảnh gợi ý: Đồ điện tử & Phụ kiện"
                }
                binding.etPostTitle.setText("Máy tính Casio fx-580VN X")
                binding.etPostPrice.setText("320000")
                Toast.makeText(requireContext(), "Đã chọn danh mục: Đồ điện tử", Toast.LENGTH_SHORT).show()
            }
            "DORM" -> {
                if (!hasCustomPhoto) {
                    binding.ivUploadedPreview.setImageResource(dormImages[0])
                    binding.tvPhotoCategoryBadge.text = "🍳 Ảnh gợi ý: Đồ dùng KTX & Gia dụng"
                }
                binding.etPostTitle.setText("Nồi cơm điện mini 1L Lock&Lock")
                binding.etPostPrice.setText("180000")
                Toast.makeText(requireContext(), "Đã chọn danh mục: Đồ dùng KTX", Toast.LENGTH_SHORT).show()
            }
            "TOOLS" -> {
                if (!hasCustomPhoto) {
                    binding.ivUploadedPreview.setImageResource(toolsImages[0])
                    binding.tvPhotoCategoryBadge.text = "✏️ Ảnh gợi ý: Dụng cụ học tập"
                }
                binding.etPostTitle.setText("Bàn học gấp gọn sinh viên chân sắt")
                binding.etPostPrice.setText("220000")
                Toast.makeText(requireContext(), "Đã chọn danh mục: Dụng cụ học tập", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupPhotoEvents() {
        val openImagePicker = {
            imagePicker.showChooserDialog("Chọn ảnh món đồ") { uri ->
                customPhotoUri = uri.toString()
                if (_binding != null) {
                    vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.bindImage(
                        binding.ivUploadedPreview,
                        null,
                        customPhotoUri,
                        bookImages[0]
                    )
                    binding.tvPhotoCategoryBadge.text = "📸 Ảnh thực tế đã chọn"
                }
            }
        }

        binding.cardPhotoPreview.setOnClickListener { openImagePicker() }
        binding.btnChangePhoto.setOnClickListener { openImagePicker() }
        binding.layoutUploadPhotos.setOnClickListener { openImagePicker() }
    }

    private fun setupSubmitEvents() {
        binding.btnSubmitPost.setOnClickListener {
            val title = binding.etPostTitle.text.toString().trim()
            val priceText = binding.etPostPrice.text.toString().trim()
            val isFree = binding.switchGiveFree.isChecked
            val description = binding.etPostDescription.text.toString().trim()

            val validation = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.validateListingInput(
                title = title,
                priceText = priceText,
                isFree = isFree,
                description = description
            )
            binding.etPostTitle.error = validation.titleError
            binding.etPostPrice.error = validation.priceError
            binding.etPostDescription.error = validation.descriptionError
            if (!validation.isValid) {
                val firstError = validation.titleError ?: validation.priceError ?: validation.descriptionError
                Toast.makeText(requireContext(), firstError, Toast.LENGTH_SHORT).show()
                when {
                    validation.titleError != null -> binding.etPostTitle.requestFocus()
                    validation.priceError != null -> binding.etPostPrice.requestFocus()
                    else -> binding.etPostDescription.requestFocus()
                }
                return@setOnClickListener
            }

            val numericPrice = validation.parsedPrice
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
                    imageResId = chosenImageResId,
                    imageUri = customPhotoUri
                )
                if (_binding != null) {
                    binding.btnSubmitPost.isEnabled = true
                }
                val toastMsg = if (created.status == "ACTIVE") {
                    "🎉 Tin đăng đã được duyệt tự động và lên sàn!"
                } else {
                    "🎉 Đã gửi tin đăng tới Ban Quản trị chờ duyệt!"
                }
                Toast.makeText(ctx, toastMsg, Toast.LENGTH_SHORT).show()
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
