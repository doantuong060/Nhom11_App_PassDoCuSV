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
    private var visibleStaticFlags = booleanArrayOf(true, true, true)
    private val staticConditions = arrayOf("Như mới", "Tốt", "Khá")
    private val staticResNames = arrayOf("img_detail_giai_tich_1", "img_search_res_2", "img_combo_lamp")
    private val staticPhotoUris = arrayOfNulls<String>(3)
    private val extraAddedItems = mutableListOf<ComboItemEntity>()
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
        setupToolbar()
        setupSuggestionChips()
        setupCategorySelector()
        setupStaticConditionRows()
        setupItemActions()
        setupContinueButton()
        loadEditingComboIfNeeded()
    }

    private fun loadEditingComboIfNeeded() {
        val id = editingComboId
        if (id.isNullOrBlank()) {
            ProductRepository.currentComboDraft = ComboDraftInput()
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

            if (items.isNotEmpty()) {
                visibleStaticFlags = booleanArrayOf(false, false, false)
                binding.cardItem1.visibility = View.GONE
                binding.cardItem2.visibility = View.GONE
                binding.cardItem3.visibility = View.GONE

                if (items.isNotEmpty()) {
                    visibleStaticFlags[0] = true
                    binding.cardItem1.visibility = View.VISIBLE
                    binding.etItemTitle1.setText(items[0].itemTitle)
                    staticConditions[0] = items[0].itemCondition
                    staticResNames[0] = items[0].imageResName
                    staticPhotoUris[0] = items[0].imageUri
                    bindStaticItemThumb(0)
                }
                if (items.size >= 2) {
                    visibleStaticFlags[1] = true
                    binding.cardItem2.visibility = View.VISIBLE
                    binding.etItemTitle2.setText(items[1].itemTitle)
                    staticConditions[1] = items[1].itemCondition
                    staticResNames[1] = items[1].imageResName
                    staticPhotoUris[1] = items[1].imageUri
                    bindStaticItemThumb(1)
                }
                if (items.size >= 3) {
                    visibleStaticFlags[2] = true
                    binding.cardItem3.visibility = View.VISIBLE
                    binding.etItemTitle3.setText(items[2].itemTitle)
                    staticConditions[2] = items[2].itemCondition
                    staticResNames[2] = items[2].imageResName
                    staticPhotoUris[2] = items[2].imageUri
                    bindStaticItemThumb(2)
                }
                if (items.size > 3) {
                    extraAddedItems.clear()
                    extraAddedItems.addAll(items.drop(3))
                    renderExtraAddedCards()
                }
            }
            updateItemCounts()
        }
    }

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnSaveDraft.setOnClickListener {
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

    private fun setupStaticConditionRows() {
        wireCardConditions(binding.cardItem1, 0)
        wireCardConditions(binding.cardItem2, 1)
        wireCardConditions(binding.cardItem3, 2)
    }

    private fun wireCardConditions(card: ViewGroup, cardIndex: Int) {
        val condViews = mutableListOf<TextView>()
        fun collect(v: View) {
            if (v is TextView && (v.text == "Như mới" || v.text == "Tốt" || v.text == "Khá" || v.text == "Cũ")) {
                condViews.add(v)
            } else if (v is ViewGroup) {
                for (i in 0 until v.childCount) collect(v.getChildAt(i))
            }
        }
        collect(card)
        condViews.forEach { tv ->
            tv.setOnClickListener {
                staticConditions[cardIndex] = tv.text.toString()
                condViews.forEach { c ->
                    if (c == tv) {
                        c.setBackgroundResource(R.drawable.bg_condition_selected)
                        c.setTextColor(Color.WHITE)
                    } else {
                        c.setBackgroundResource(R.drawable.bg_condition_unselected)
                        c.setTextColor(Color.parseColor("#334155"))
                    }
                }
            }
        }
    }

    private fun totalItemCount(): Int = visibleStaticFlags.count { it } + extraAddedItems.size

    private fun bindStaticItemThumb(index: Int) {
        val targetView = when (index) {
            0 -> binding.ivItem1
            1 -> binding.ivItem2
            2 -> binding.ivItem3
            else -> return
        }
        val fallbackRes = when (index) {
            0 -> R.drawable.img_detail_giai_tich_1
            1 -> R.drawable.img_search_res_2
            else -> R.drawable.img_combo_lamp
        }
        DrawableResolver.bindImage(targetView, staticResNames[index], staticPhotoUris[index], fallbackRes)
    }

    private fun setupItemActions() {
        val itemViews = listOf(binding.ivItem1, binding.ivItem2, binding.ivItem3)
        itemViews.forEachIndexed { idx, iv ->
            bindStaticItemThumb(idx)
            iv.setOnClickListener {
                imagePicker.showChooserDialog("Đổi ảnh món ${idx + 1}") { uri ->
                    staticPhotoUris[idx] = uri.toString()
                    bindStaticItemThumb(idx)
                    Toast.makeText(this, "Đã cập nhật ảnh cho Món ${idx + 1}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnDeleteItem1.setOnClickListener {
            if (totalItemCount() <= 2) {
                Toast.makeText(this, "⚠️ Combo phải có tối thiểu 2 món đồ!", Toast.LENGTH_SHORT).show()
            } else {
                binding.cardItem1.visibility = View.GONE
                visibleStaticFlags[0] = false
                renderExtraAddedCards()
                updateItemCounts()
            }
        }

        binding.btnDeleteItem2.setOnClickListener {
            if (totalItemCount() <= 2) {
                Toast.makeText(this, "⚠️ Combo phải có tối thiểu 2 món đồ!", Toast.LENGTH_SHORT).show()
            } else {
                binding.cardItem2.visibility = View.GONE
                visibleStaticFlags[1] = false
                renderExtraAddedCards()
                updateItemCounts()
            }
        }

        binding.btnDeleteItem3.setOnClickListener {
            if (totalItemCount() <= 2) {
                Toast.makeText(this, "⚠️ Combo phải có tối thiểu 2 món đồ!", Toast.LENGTH_SHORT).show()
            } else {
                binding.cardItem3.visibility = View.GONE
                visibleStaticFlags[2] = false
                renderExtraAddedCards()
                updateItemCounts()
            }
        }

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
        val fallbackRes = R.drawable.img_product_giai_tich

        val scroll = ScrollView(this)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(8))
        }

        val tvPhotoLabel = TextView(this).apply {
            text = "Ảnh món đồ *"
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
            text = "Tên món đồ *"
            textSize = 13f
            setTextColor(Color.parseColor("#334155"))
        }
        container.addView(tvTitleLabel)

        val input = EditText(this).apply {
            hint = "Nhập tên món đồ thêm (VD: Bình giữ nhiệt Lock&Lock)"
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        container.addView(input)

        val tvCondLabel = TextView(this).apply {
            text = "Tình trạng món đồ"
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
        conditions.forEachIndexed { idx, label ->
            val rb = RadioButton(this).apply {
                id = View.generateViewId()
                text = label
                isChecked = idx == chosenCondIdx
                setOnClickListener { chosenCondIdx = idx }
            }
            rgCondition.addView(rb)
        }
        container.addView(rgCondition)
        scroll.addView(container)

        AlertDialog.Builder(this)
            .setTitle("Thêm món vào Combo")
            .setView(scroll)
            .setPositiveButton("Thêm vào combo") { _, _ ->
                val title = input.text.toString().trim().ifBlank { "Món đồ kèm combo #${totalItemCount() + 1}" }
                extraAddedItems.add(
                    ComboItemEntity(
                        comboListingId = "",
                        itemTitle = title,
                        itemCondition = conditions[chosenCondIdx],
                        imageResName = DrawableResolver.inferDrawableNameFromTitle(title),
                        imageUri = chosenPhotoUri,
                        estimatedPrice = 60000L,
                        sortOrder = totalItemCount()
                    )
                )
                renderExtraAddedCards()
                updateItemCounts()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun renderExtraAddedCards() {
        val parent = binding.btnAddItem.parent as? LinearLayout ?: return
        val toRemove = (0 until parent.childCount).map { parent.getChildAt(it) }
            .filter { it.tag == "extra_combo_item" }
        toRemove.forEach { parent.removeView(it) }

        val insertIdx = parent.indexOfChild(binding.btnAddItem)
        val staticCount = visibleStaticFlags.count { it }
        extraAddedItems.forEachIndexed { idx, item ->
            val cardBinding = ItemCreateComboEditableBinding.inflate(LayoutInflater.from(this), parent, false)
            cardBinding.root.tag = "extra_combo_item"
            cardBinding.tvExtraItemBadge.text = "Món ${staticCount + idx + 1}"
            cardBinding.etExtraItemTitle.setText(item.itemTitle)

            DrawableResolver.bindImage(
                cardBinding.ivExtraItemThumb,
                item.imageResName,
                item.imageUri,
                R.drawable.img_product_giai_tich
            )

            cardBinding.ivExtraItemThumb.setOnClickListener {
                imagePicker.showChooserDialog("Đổi ảnh Món ${staticCount + idx + 1}") { uri ->
                    val latest = extraAddedItems.getOrNull(idx) ?: return@showChooserDialog
                    val updated = latest.copy(imageUri = uri.toString())
                    extraAddedItems[idx] = updated
                    DrawableResolver.bindImage(
                        cardBinding.ivExtraItemThumb,
                        updated.imageResName,
                        updated.imageUri,
                        R.drawable.img_product_giai_tich
                    )
                    Toast.makeText(this, "Đã cập nhật ảnh cho Món ${staticCount + idx + 1}", Toast.LENGTH_SHORT).show()
                }
            }

            cardBinding.etExtraItemTitle.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (idx in extraAddedItems.indices) {
                        extraAddedItems[idx] = extraAddedItems[idx].copy(itemTitle = s?.toString().orEmpty())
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
                    if (idx in extraAddedItems.indices) {
                        extraAddedItems[idx] = extraAddedItems[idx].copy(itemCondition = chosen)
                    }
                    applyExtraConditionUi(chosen)
                }
            }

            cardBinding.btnDeleteExtraItem.setOnClickListener {
                if (totalItemCount() <= 2) {
                    Toast.makeText(this, "⚠️ Combo phải có tối thiểu 2 món đồ!", Toast.LENGTH_SHORT).show()
                } else if (idx in extraAddedItems.indices) {
                    extraAddedItems.removeAt(idx)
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
    }

    private fun syncDraftFromUi() {
        val catName = binding.tvSelectedCategory.text.toString()
        val catId = when {
            catName.contains("Sách", true) -> "books"
            catName.contains("KTX", true) -> "dorm"
            catName.contains("điện tử", true) -> "electronics"
            else -> "tools"
        }
        val items = mutableListOf<ComboItemEntity>()
        if (visibleStaticFlags[0]) {
            val t = binding.etItemTitle1.text.toString().trim().ifBlank { "Giáo trình Giải tích 1 & 2" }
            items.add(
                ComboItemEntity(
                    comboListingId = "",
                    itemTitle = t,
                    itemCondition = staticConditions[0],
                    imageResName = staticResNames[0],
                    imageUri = staticPhotoUris[0],
                    estimatedPrice = 110000L,
                    sortOrder = items.size
                )
            )
        }
        if (visibleStaticFlags[1]) {
            val t = binding.etItemTitle2.text.toString().trim().ifBlank { "Máy tính khoa học Casio fx-580VN X" }
            items.add(
                ComboItemEntity(
                    comboListingId = "",
                    itemTitle = t,
                    itemCondition = staticConditions[1],
                    imageResName = staticResNames[1],
                    imageUri = staticPhotoUris[1],
                    estimatedPrice = 150000L,
                    sortOrder = items.size
                )
            )
        }
        if (visibleStaticFlags[2]) {
            val t = binding.etItemTitle3.text.toString().trim().ifBlank { "Đèn học tích điện chống cận" }
            items.add(
                ComboItemEntity(
                    comboListingId = "",
                    itemTitle = t,
                    itemCondition = staticConditions[2],
                    imageResName = staticResNames[2],
                    imageUri = staticPhotoUris[2],
                    estimatedPrice = 80000L,
                    sortOrder = items.size
                )
            )
        }
        items.addAll(extraAddedItems)

        ProductRepository.currentComboDraft = ProductRepository.currentComboDraft.copy(
            id = editingComboId ?: ProductRepository.currentComboDraft.id,
            title = binding.etComboTitle.text.toString().trim().ifBlank { "Combo sinh viên UniTrade" },
            categoryName = catName,
            categoryId = catId,
            items = items,
            estimatedRetailPrice = items.sumOf { it.estimatedPrice.coerceAtLeast(60000L) }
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
                Toast.makeText(this, "Combo cần tối thiểu 2 món đồ!", Toast.LENGTH_SHORT).show()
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
