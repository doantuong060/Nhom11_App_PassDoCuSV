package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.ComboDraftInput
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ComboItemEntity
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityCreateComboStep1Binding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemCreateComboEditableBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.common.MediaImagePickerHelper

class CreateComboStep1Activity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateComboStep1Binding
    private var editingComboId: String? = null
    private val comboItems = mutableListOf<ComboItemEntity>()
    private val imagePicker = MediaImagePickerHelper(this) { this }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this
        enableEdgeToEdge()

        binding = ActivityCreateComboStep1Binding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        editingComboId = intent.getStringExtra(EXTRA_COMBO_ID)
        binding.cardItem1.visibility = View.GONE
        binding.cardItem2.visibility = View.GONE
        binding.cardItem3.visibility = View.GONE
        setupToolbar()
        setupSuggestionChips()
        setupCategorySelector()
        setupItemActions()
        setupContinueButton()
        loadEditingComboIfNeeded()
    }

    private fun loadEditingComboIfNeeded() {
        val id = editingComboId
        if (id.isNullOrBlank()) {
            ProductRepository.currentComboDraft = ComboDraftInput()
            comboItems.clear()
            binding.etComboTitle.setText("")
            renderExtraAddedCards()
            updateItemCounts()
            return
        }
        lifecycleScope.launch {
            val listing = ProductRepository.getListingById(this@CreateComboStep1Activity, id) ?: return@launch
            val items = ProductRepository.getComboItems(this@CreateComboStep1Activity, id)
            ProductRepository.currentComboDraft = ComboDraftInput(
                id = listing.id,
                title = listing.title,
                categoryId = listing.categoryId,
                comboPrice = listing.price,
                estimatedRetailPrice = listing.originalPrice ?: (listing.price + 90000L),
                description = listing.description,
                meetingSpots = listing.meetingSpotsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    .ifEmpty { listOf(listing.hubName) }
            )
            binding.etComboTitle.setText(listing.title)
            binding.tvSelectedCategory.text = when (listing.categoryId) {
                "books" -> "Sách & Giáo trình"
                "dorm" -> "Đồ dùng sinh hoạt KTX"
                "electronics" -> "Thiết bị điện tử & Phụ kiện"
                else -> "Dụng cụ học tập"
            }

            comboItems.clear()
            comboItems.addAll(items)
            renderExtraAddedCards()
            updateItemCounts()
        }
    }

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnSaveDraft.setOnClickListener {
            val comboTitle = binding.etComboTitle.text.toString().trim()
            if (comboTitle.isEmpty()) {
                binding.etComboTitle.error = "Vui lòng nhập tên combo!"
                Toast.makeText(this, "Vui lòng nhập tên combo trước khi lưu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (comboItems.size < 2) {
                showMinItemsErrorDialog()
                return@setOnClickListener
            }
            syncDraftFromUi()
            lifecycleScope.launch {
                val saved = ProductRepository.submitComboDraft(
                    this@CreateComboStep1Activity,
                    ProductRepository.currentComboDraft,
                    asDraft = true
                )
                ProductRepository.currentComboDraft = ProductRepository.currentComboDraft.copy(id = saved.id)
                Toast.makeText(this@CreateComboStep1Activity, "💾 Đã lưu nháp Combo vào SQLite!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnClearTitle.setOnClickListener {
            binding.etComboTitle.text.clear()
        }
    }

    private fun setupSuggestionChips() {
        val chips = listOf(
            binding.chipSuggest1 to "Combo tân sinh viên",
            binding.chipSuggest2 to "Combo ôn thi",
            binding.chipSuggest3 to "Combo trả phòng trọ"
        )

        chips.forEach { (chipView, titleText) ->
            chipView.setOnClickListener {
                binding.etComboTitle.setText(titleText)
                binding.etComboTitle.setSelection(titleText.length)

                chips.forEach { (c, _) ->
                    if (c == chipView) {
                        c.setBackgroundResource(R.drawable.bg_chip_selected_combo)
                        c.setTextColor(Color.WHITE)
                    } else {
                        c.setBackgroundResource(R.drawable.bg_chip_unselected_combo)
                        c.setTextColor(Color.parseColor("#334155"))
                    }
                }
            }
        }
    }

    private fun setupCategorySelector() {
        val categories = arrayOf(
            "Dụng cụ học tập",
            "Sách & Giáo trình",
            "Đồ dùng sinh hoạt KTX",
            "Thiết bị điện tử & Phụ kiện",
            "Thể thao & Giải trí"
        )

        binding.layoutCategorySelector.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Chọn danh mục đại diện")
                .setItems(categories) { _, which ->
                    binding.tvSelectedCategory.text = categories[which]
                    Toast.makeText(this, "Đã chọn: ${categories[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }
    }

    private fun totalItemCount(): Int = comboItems.size

    private fun setupItemActions() {
        binding.btnAddItem.setOnClickListener {
            if (totalItemCount() >= 10) {
                Toast.makeText(this, "Mỗi combo chỉ tối đa 10 món!", Toast.LENGTH_SHORT).show()
            } else {
                showAddExtraItemDialog()
            }
        }
    }

    private fun showAddExtraItemDialog() {
        val density = resources.displayMetrics.density
        val dp = { v: Int -> (v * density).toInt() }

        var chosenPhotoUri: String? = null
        var chosenResName: String? = null
        var chosenEstimatedPrice: Long = 60000L
        val fallbackRes = R.drawable.img_product_giai_tich

        val scroll = ScrollView(this)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(8))
        }

        val btnPickFromMyListings = Button(this).apply {
            text = "📦 Chọn từ sản phẩm bạn đã đăng"
            isAllCaps = false
            setBackgroundColor(Color.parseColor("#ECFDF5"))
            setTextColor(Color.parseColor("#065F46"))
        }
        container.addView(btnPickFromMyListings)

        val tvOrDivider = TextView(this).apply {
            text = "— hoặc thêm mới bằng Camera / Thư viện —"
            textSize = 11.5f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#64748B"))
            setPadding(0, dp(8), 0, dp(8))
        }
        container.addView(tvOrDivider)

        val tvPhotoLabel = TextView(this).apply {
            text = "Ảnh sản phẩm * (Bắt buộc)"
            textSize = 13f
            setTextColor(Color.parseColor("#334155"))
        }
        container.addView(tvPhotoLabel)

        val photoRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(12))
        }

        val ivPreview = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(84), dp(84))
            scaleType = ImageView.ScaleType.CENTER
            setImageResource(android.R.drawable.ic_menu_camera)
            setBackgroundColor(Color.parseColor("#F1F5F9"))
        }
        photoRow.addView(ivPreview)

        val photoButtonsCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(12)
            }
        }

        val btnCamera = Button(this).apply {
            text = "📷 Chụp ảnh"
            isAllCaps = false
            setOnClickListener {
                imagePicker.launchCamera { uri ->
                    chosenPhotoUri = uri.toString()
                    chosenResName = null
                    ivPreview.scaleType = ImageView.ScaleType.CENTER_CROP
                    DrawableResolver.bindImage(ivPreview, null, chosenPhotoUri, fallbackRes)
                }
            }
        }
        val btnGallery = Button(this).apply {
            text = "🖼️ Chọn từ thư viện"
            isAllCaps = false
            setOnClickListener {
                imagePicker.launchGallery { uri ->
                    chosenPhotoUri = uri.toString()
                    chosenResName = null
                    ivPreview.scaleType = ImageView.ScaleType.CENTER_CROP
                    DrawableResolver.bindImage(ivPreview, null, chosenPhotoUri, fallbackRes)
                }
            }
        }
        photoButtonsCol.addView(btnCamera)
        photoButtonsCol.addView(btnGallery)
        photoRow.addView(photoButtonsCol)
        container.addView(photoRow)

        val tvTitleLabel = TextView(this).apply {
            text = "Tên sản phẩm * (Bắt buộc)"
            textSize = 13f
            setTextColor(Color.parseColor("#334155"))
        }
        container.addView(tvTitleLabel)

        val input = EditText(this).apply {
            hint = "Nhập tên sản phẩm (VD: Bình giữ nhiệt Lock&Lock)"
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        container.addView(input)

        val tvCondLabel = TextView(this).apply {
            text = "Tình trạng sản phẩm"
            textSize = 13f
            setTextColor(Color.parseColor("#334155"))
            setPadding(0, dp(10), 0, dp(4))
        }
        container.addView(tvCondLabel)

        val conditions = arrayOf("Như mới", "Tốt", "Khá", "Cũ")
        var chosenCondIdx = 1
        val rgCondition = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
        }
        val radioButtons = conditions.mapIndexed { idx, label ->
            RadioButton(this).apply {
                id = View.generateViewId()
                text = label
                isChecked = idx == chosenCondIdx
                setOnClickListener { chosenCondIdx = idx }
            }.also { rgCondition.addView(it) }
        }
        container.addView(rgCondition)
        scroll.addView(container)

        btnPickFromMyListings.setOnClickListener {
            lifecycleScope.launch {
                val mySingles = ProductRepository.getMyListings(this@CreateComboStep1Activity)
                    .filter { it.listingType != "COMBO" && it.status != "REMOVED" }
                if (mySingles.isEmpty()) {
                    Toast.makeText(
                        this@CreateComboStep1Activity,
                        "Bạn chưa có sản phẩm đơn nào đã đăng. Hãy chụp ảnh hoặc chọn từ thư viện!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                val labels = mySingles.map {
                    "${it.title} (${vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils.formatVnd(it.price, it.isFree)} · ${it.condition})"
                }.toTypedArray()
                AlertDialog.Builder(this@CreateComboStep1Activity)
                    .setTitle("Chọn từ sản phẩm đã đăng")
                    .setItems(labels) { _, which ->
                        val picked = mySingles[which]
                        input.setText(picked.title)
                        input.error = null
                        chosenPhotoUri = picked.primaryImageUri
                        chosenResName = picked.primaryImageResName
                        chosenEstimatedPrice = picked.price.coerceAtLeast(10000L)
                        ivPreview.scaleType = ImageView.ScaleType.CENTER_CROP
                        DrawableResolver.bindImage(ivPreview, chosenResName, chosenPhotoUri, fallbackRes)

                        val condIdx = conditions.indexOfFirst { it.equals(picked.condition, ignoreCase = true) }
                        if (condIdx >= 0) {
                            chosenCondIdx = condIdx
                            radioButtons.forEachIndexed { rIdx, rb -> rb.isChecked = rIdx == condIdx }
                        }
                    }
                    .setNegativeButton("Đóng", null)
                    .show()
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Thêm sản phẩm vào Combo")
            .setView(scroll)
            .setPositiveButton("Thêm vào combo", null)
            .setNegativeButton("Hủy", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = input.text.toString().trim()
                if (title.isBlank()) {
                    input.error = "Vui lòng nhập tên sản phẩm!"
                    Toast.makeText(this, "Vui lòng nhập tên sản phẩm!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (chosenPhotoUri.isNullOrBlank() && chosenResName.isNullOrBlank()) {
                    Toast.makeText(
                        this,
                        "⚠️ Vui lòng chụp ảnh hoặc chọn ảnh từ thư viện cho sản phẩm!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                comboItems.add(
                    ComboItemEntity(
                        comboListingId = "",
                        itemTitle = title,
                        itemCondition = conditions[chosenCondIdx],
                        imageResName = chosenResName ?: "",
                        imageUri = chosenPhotoUri,
                        estimatedPrice = chosenEstimatedPrice,
                        sortOrder = comboItems.size
                    )
                )
                renderExtraAddedCards()
                updateItemCounts()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun renderExtraAddedCards() {
        val parent = binding.btnAddItem.parent as? LinearLayout ?: return
        val toRemove = (0 until parent.childCount).map { parent.getChildAt(it) }
            .filter { it.tag == "extra_combo_item" }
        toRemove.forEach { parent.removeView(it) }

        val insertIdx = parent.indexOfChild(binding.btnAddItem)
        comboItems.forEachIndexed { idx, item ->
            val cardBinding = ItemCreateComboEditableBinding.inflate(LayoutInflater.from(this), parent, false)
            cardBinding.root.tag = "extra_combo_item"
            if (idx == 0) {
                cardBinding.tvExtraItemBadge.text = "★ Ảnh bìa · Món 1"
                cardBinding.tvExtraItemBadge.setBackgroundResource(R.drawable.bg_badge_cover_item1)
                cardBinding.tvExtraItemBadge.setTextColor(Color.WHITE)
            } else {
                cardBinding.tvExtraItemBadge.text = "Món ${idx + 1}"
                cardBinding.tvExtraItemBadge.setBackgroundResource(R.drawable.bg_badge_item_num)
                cardBinding.tvExtraItemBadge.setTextColor(Color.parseColor("#4F46E5"))
            }
            cardBinding.etExtraItemTitle.setText(item.itemTitle)

            DrawableResolver.bindImage(
                cardBinding.ivExtraItemThumb,
                item.imageResName,
                item.imageUri,
                R.drawable.img_product_giai_tich
            )

            cardBinding.ivExtraItemThumb.setOnClickListener {
                imagePicker.showChooserDialog("Đổi ảnh Món ${idx + 1}") { uri ->
                    val latest = comboItems.getOrNull(idx) ?: return@showChooserDialog
                    val updated = latest.copy(imageUri = uri.toString(), imageResName = "")
                    comboItems[idx] = updated
                    DrawableResolver.bindImage(
                        cardBinding.ivExtraItemThumb,
                        updated.imageResName,
                        updated.imageUri,
                        R.drawable.img_product_giai_tich
                    )
                    Toast.makeText(this, "Đã cập nhật ảnh cho Món ${idx + 1}", Toast.LENGTH_SHORT).show()
                }
            }

            cardBinding.etExtraItemTitle.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (idx in comboItems.indices) {
                        comboItems[idx] = comboItems[idx].copy(itemTitle = s?.toString().orEmpty())
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })

            val condViews = listOf(
                cardBinding.tvCondLikeNew,
                cardBinding.tvCondGood,
                cardBinding.tvCondFair,
                cardBinding.tvCondUsed
            )
            fun applyExtraConditionUi(selected: String) {
                condViews.forEach { tv ->
                    if (tv.text.toString().equals(selected, ignoreCase = true)) {
                        tv.setBackgroundResource(R.drawable.bg_condition_selected)
                        tv.setTextColor(Color.WHITE)
                        tv.setTypeface(null, Typeface.BOLD)
                    } else {
                        tv.setBackgroundResource(R.drawable.bg_condition_unselected)
                        tv.setTextColor(Color.parseColor("#334155"))
                        tv.setTypeface(null, Typeface.NORMAL)
                    }
                }
            }
            applyExtraConditionUi(item.itemCondition)
            condViews.forEach { tv ->
                tv.setOnClickListener {
                    val chosen = tv.text.toString()
                    if (idx in comboItems.indices) {
                        comboItems[idx] = comboItems[idx].copy(itemCondition = chosen)
                    }
                    applyExtraConditionUi(chosen)
                }
            }

            cardBinding.btnDeleteExtraItem.setOnClickListener {
                if (idx in comboItems.indices) {
                    comboItems.removeAt(idx)
                    renderExtraAddedCards()
                    updateItemCounts()
                }
            }

            parent.addView(cardBinding.root, insertIdx + idx)
        }
    }

    private fun updateItemCounts() {
        val count = totalItemCount()
        binding.tvItemsCount.text = "$count/10 món"
        binding.tvAddButtonTitle.text = "+ Thêm món (Đã có $count/10 món)"
        if (count < 2) {
            binding.tvComboMinNotice.visibility = View.VISIBLE
            binding.tvComboMinNotice.text = "⚠️ Combo phải có từ 2 sản phẩm trở lên (hiện có $count/2 sản phẩm tối thiểu). Vui lòng thêm món!"
        } else {
            binding.tvComboMinNotice.visibility = View.GONE
        }
    }

    private fun showMinItemsErrorDialog() {
        val currentCount = comboItems.size
        val needed = (2 - currentCount).coerceAtLeast(1)
        AlertDialog.Builder(this)
            .setTitle("⚠️ Combo chưa đủ số lượng sản phẩm")
            .setMessage(
                "Combo bắt buộc phải có từ 2 sản phẩm trở lên (hiện mới có $currentCount sản phẩm).\n\n" +
                    "Vui lòng thêm ít nhất $needed sản phẩm nữa (chụp ảnh, chọn từ thư viện hoặc chọn từ tin đã đăng)."
            )
            .setPositiveButton("Thêm sản phẩm ngay") { _, _ -> showAddExtraItemDialog() }
            .setNegativeButton("Đóng", null)
            .show()
    }

    private fun syncDraftFromUi() {
        val catName = binding.tvSelectedCategory.text.toString()
        val catId = when {
            catName.contains("Sách", true) -> "books"
            catName.contains("KTX", true) -> "dorm"
            catName.contains("điện tử", true) -> "electronics"
            else -> "tools"
        }
        val items = comboItems.mapIndexed { idx, item ->
            item.copy(
                itemTitle = item.itemTitle.trim(),
                sortOrder = idx
            )
        }.toMutableList()

        ProductRepository.currentComboDraft = ProductRepository.currentComboDraft.copy(
            id = editingComboId ?: ProductRepository.currentComboDraft.id,
            title = binding.etComboTitle.text.toString().trim(),
            categoryName = catName,
            categoryId = catId,
            items = items,
            estimatedRetailPrice = if (editingComboId != null) {
                ProductRepository.currentComboDraft.estimatedRetailPrice
            } else {
                items.sumOf { it.estimatedPrice }
            }
        )
    }

    private fun setupContinueButton() {
        binding.btnContinueStep2.setOnClickListener {
            val comboTitle = binding.etComboTitle.text.toString().trim()
            if (comboTitle.isEmpty()) {
                binding.etComboTitle.error = "Vui lòng nhập tên bài đăng combo!"
                Toast.makeText(this, "Vui lòng nhập tên combo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (totalItemCount() < 2) {
                showMinItemsErrorDialog()
                return@setOnClickListener
            }

            if (comboItems.any { it.itemTitle.isBlank() }) {
                Toast.makeText(this, "⚠️ Vui lòng nhập đầy đủ tên cho từng sản phẩm trong combo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            syncDraftFromUi()
            startActivity(Intent(this, CreateComboStep2Activity::class.java))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) {
            instance = null
        }
    }

    companion object {
        const val EXTRA_COMBO_ID = "extra_combo_id"
        var instance: CreateComboStep1Activity? = null
    }
}
