package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.TrackItemBottomSheetFragment

class ComboDetailActiveActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnShareCombo: ImageView

    private lateinit var btnFavorite: LinearLayout
    private lateinit var ivFavoriteIcon: ImageView
    private lateinit var tvFavoriteCount: TextView
    private lateinit var btnMenuMore: ImageView

    private lateinit var tvComboTitle: TextView
    private lateinit var tvComboPrice: TextView
    private lateinit var tvComboOriginalPrice: TextView

    private lateinit var btnViewSellerProfile: TextView
    private lateinit var chipMsgQuick1: TextView
    private lateinit var chipMsgQuick2: TextView

    private lateinit var btnTrackPrice: MaterialButton
    private lateinit var btnContactSeller: MaterialButton

    private var isFavorite = false
    private var favoriteCount = 24

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_combo_detail_active)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnShareCombo = findViewById(R.id.btnShareCombo)

        btnFavorite = findViewById(R.id.btnFavorite)
        ivFavoriteIcon = findViewById(R.id.ivFavoriteIcon)
        tvFavoriteCount = findViewById(R.id.tvFavoriteCount)
        btnMenuMore = findViewById(R.id.btnMenuMore)

        tvComboTitle = findViewById(R.id.tvComboTitle)
        tvComboPrice = findViewById(R.id.tvComboPrice)
        tvComboOriginalPrice = findViewById(R.id.tvComboOriginalPrice)

        btnViewSellerProfile = findViewById(R.id.btnViewSellerProfile)
        chipMsgQuick1 = findViewById(R.id.chipMsgQuick1)
        chipMsgQuick2 = findViewById(R.id.chipMsgQuick2)

        btnTrackPrice = findViewById(R.id.btnTrackPrice)
        btnContactSeller = findViewById(R.id.btnContactSeller)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnShareCombo.setOnClickListener {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Xem combo thanh lý cực hời: ${tvComboTitle.text} trên UniTrade!")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Chia sẻ combo này"))
        }

        isFavorite = vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.isFavorite(tvComboTitle.text.toString())
        if (isFavorite) {
            ivFavoriteIcon.setImageResource(R.drawable.ic_favorite_filled)
            ivFavoriteIcon.setColorFilter(Color.parseColor("#E11D48"))
            tvFavoriteCount.text = (favoriteCount + 1).toString()
        }

        btnFavorite.setOnClickListener {
            isFavorite = !isFavorite
            vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.setFavorite("combo1", tvComboTitle.text.toString(), isFavorite)
            if (isFavorite) {
                favoriteCount++
                ivFavoriteIcon.setImageResource(R.drawable.ic_favorite_filled)
                ivFavoriteIcon.setColorFilter(Color.parseColor("#E11D48"))
                Toast.makeText(this, "Đã lưu combo vào Yêu thích", Toast.LENGTH_SHORT).show()
            } else {
                favoriteCount--
                ivFavoriteIcon.setImageResource(R.drawable.ic_favorite_border)
                ivFavoriteIcon.setColorFilter(Color.parseColor("#475569"))
                Toast.makeText(this, "Đã bỏ lưu combo", Toast.LENGTH_SHORT).show()
            }
            tvFavoriteCount.text = favoriteCount.toString()
        }

        btnMenuMore.setOnClickListener {
            val options = arrayOf("Quản lý danh sách combo & nhu cầu", "Báo cáo tin đăng", "Ẩn bài đăng này", "Sao chép liên kết")
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn bài đăng")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity::class.java).apply {
                                putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity.EXTRA_TARGET_TAB, 1)
                            }
                            startActivity(intent)
                        }
                        else -> {
                            Toast.makeText(this, "${options[which]} thành công!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .show()
        }

        btnViewSellerProfile.setOnClickListener {
            Toast.makeText(this, "Mở Hồ sơ sinh viên: Trần Hoàng Nam (K66 CNTT)", Toast.LENGTH_SHORT).show()
        }

        // Mở màn hình theo dõi giá (Bottom Sheet chuẩn Figma)
        btnTrackPrice.setOnClickListener {
            val trackSheet = TrackItemBottomSheetFragment.newInstance()
            trackSheet.show(supportFragmentManager, TrackItemBottomSheetFragment.TAG)
        }

        // Nhắn tin với người bán
        btnContactSeller.setOnClickListener {
            openChatWithSeller("Chào bạn, mình quan tâm đến combo này!")
        }

        chipMsgQuick1.setOnClickListener {
            openChatWithSeller(chipMsgQuick1.text.toString())
        }

        chipMsgQuick2.setOnClickListener {
            openChatWithSeller(chipMsgQuick2.text.toString())
        }
    }

    private fun openChatWithSeller(initialMessage: String) {
        val intent = Intent(this, DirectChatActivity::class.java).apply {
            putExtra("extra_seller_name", "Trần Hoàng Nam")
            putExtra("extra_product_title", tvComboTitle.text.toString())
            putExtra("extra_initial_message", initialMessage)
        }
        startActivity(intent)
    }
}
