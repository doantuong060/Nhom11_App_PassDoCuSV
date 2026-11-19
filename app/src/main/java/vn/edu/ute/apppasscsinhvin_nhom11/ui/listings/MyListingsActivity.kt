package vn.edu.ute.apppasscsinhvin_nhom11.ui.listings

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityMyListingsBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemMyListingBinding

class MyListingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyListingsBinding

    data class MyListingItem(
        val title: String,
        val price: String,
        val status: String,
        val stats: String
    )

    private val sampleListings = listOf(
        MyListingItem("Giáo trình Giải tích 1 & 2 – NXB ĐHQG", "45.000đ", "ĐANG BÁN", "👁️ 14 lượt xem • 2 lượt hỏi mua"),
        MyListingItem("Máy tính Casio fx-580VN X", "320.000đ", "ĐANG BÁN", "👁️ 42 lượt xem • 5 lượt hỏi mua"),
        MyListingItem("Bàn học gấp gọn sinh viên", "220.000đ", "ĐANG BÁN", "👁️ 28 lượt xem • 1 lượt hỏi mua"),
        MyListingItem("Nồi cơm điện mini 1L Lock&Lock", "180.000đ", "ĐÃ BÁN", "👁️ 89 lượt xem • Đã giao dịch")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyListingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListings()
        setupClickEvents()
    }

    private fun setupListings() {
        binding.containerMyListings.removeAllViews()

        for (item in sampleListings) {
            val itemBinding = ItemMyListingBinding.inflate(LayoutInflater.from(this), binding.containerMyListings, false)
            itemBinding.tvMyListingTitle.text = item.title
            itemBinding.tvMyListingPrice.text = item.price
            itemBinding.tvMyListingStatusBadge.text = item.status
            itemBinding.tvMyListingViews.text = item.stats

            if (item.status == "ĐÃ BÁN") {
                itemBinding.tvMyListingStatusBadge.setBackgroundResource(R.drawable.bg_product_tag)
                itemBinding.tvMyListingStatusBadge.setTextColor(getColor(R.color.text_tertiary))
                itemBinding.btnMarkAsSold.text = "Đã bán"
                itemBinding.btnMarkAsSold.isEnabled = false
            }

            itemBinding.btnEditListing.setOnClickListener {
                Toast.makeText(this, "Chỉnh sửa tin: ${item.title}", Toast.LENGTH_SHORT).show()
            }

            itemBinding.btnMarkAsSold.setOnClickListener {
                Toast.makeText(this, "Đã đánh dấu đã bán thành công!", Toast.LENGTH_SHORT).show()
            }

            binding.containerMyListings.addView(itemBinding.root)
        }
    }

    private fun setupClickEvents() {
        binding.btnBackListings.setOnClickListener {
            finish()
        }

        binding.fabPostNewItem.setOnClickListener {
            Toast.makeText(this, "Mở màn hình Đăng tin mới", Toast.LENGTH_SHORT).show()
        }
    }
}
