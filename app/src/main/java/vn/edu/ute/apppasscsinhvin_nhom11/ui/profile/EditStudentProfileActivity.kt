package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.UserProfileManager

class EditStudentProfileActivity : AppCompatActivity() {

    private lateinit var btnBackEditProfile: ImageView
    private lateinit var tvCancelEdit: TextView
    private lateinit var btnHeaderStudentBadge: View
    private lateinit var badgeVerifiedStudent: LinearLayout

    // Avatar
    private lateinit var btnAvatarImageContainer: MaterialCardView
    private lateinit var btnCameraFloating: View
    private lateinit var tvChangeAvatarLabel: TextView
    private lateinit var ivEditAvatar: ImageView

    // Input fields
    private lateinit var edtFullName: EditText
    private lateinit var edtNickname: EditText
    private lateinit var layoutFacultyPicker: LinearLayout
    private lateinit var tvFaculty: TextView
    private lateinit var layoutBatchPicker: LinearLayout
    private lateinit var tvBatch: TextView
    private lateinit var edtBio: EditText
    private lateinit var tvBioCounter: TextView

    // Locked items
    private lateinit var cardLockedEmail: LinearLayout
    private lateinit var cardLockedUniversity: LinearLayout
    private lateinit var cardLockedMSSV: LinearLayout
    private lateinit var btnContactSupportIdentity: LinearLayout

    // Bottom Action
    private lateinit var btnSaveProfile: MaterialButton

    // Data lists
    private val faculties = arrayOf(
        "Khoa Công nghệ Thông tin",
        "Khoa Điện tử - Viễn thông",
        "Khoa Cơ khí",
        "Khoa Xây dựng Cầu đường",
        "Khoa Quản lý Dự án",
        "Khoa Hóa & Công nghệ Thực phẩm",
        "Khoa Kiến trúc"
    )
    private var selectedFacultyIndex = 0

    private val batches = arrayOf(
        "K66 (2022 - 2026)",
        "K65 (2021 - 2025)",
        "K64 (2020 - 2024)",
        "K67 (2023 - 2027)",
        "K68 (2024 - 2028)"
    )
    private var selectedBatchIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_student_profile)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackEditProfile = findViewById(R.id.btnBackEditProfile)
        tvCancelEdit = findViewById(R.id.tvCancelEdit)
        btnHeaderStudentBadge = findViewById(R.id.btnHeaderStudentBadge)
        badgeVerifiedStudent = findViewById(R.id.badgeVerifiedStudent)

        btnAvatarImageContainer = findViewById(R.id.btnAvatarImageContainer)
        btnCameraFloating = findViewById(R.id.btnCameraFloating)
        tvChangeAvatarLabel = findViewById(R.id.tvChangeAvatarLabel)
        ivEditAvatar = findViewById(R.id.ivEditAvatar)

        edtFullName = findViewById(R.id.edtFullName)
        edtNickname = findViewById(R.id.edtNickname)
        layoutFacultyPicker = findViewById(R.id.layoutFacultyPicker)
        tvFaculty = findViewById(R.id.tvFaculty)
        layoutBatchPicker = findViewById(R.id.layoutBatchPicker)
        tvBatch = findViewById(R.id.tvBatch)
        edtBio = findViewById(R.id.edtBio)
        tvBioCounter = findViewById(R.id.tvBioCounter)

        cardLockedEmail = findViewById(R.id.cardLockedEmail)
        cardLockedUniversity = findViewById(R.id.cardLockedUniversity)
        cardLockedMSSV = findViewById(R.id.cardLockedMSSV)
        btnContactSupportIdentity = findViewById(R.id.btnContactSupportIdentity)

        btnSaveProfile = findViewById(R.id.btnSaveProfile)

        // Load saved profile data
        val currentName = UserProfileManager.getFullName(this)
        val currentNickname = UserProfileManager.getNickname(this)
        val currentFaculty = UserProfileManager.getFaculty(this)
        val currentBatch = UserProfileManager.getBatch(this)
        val currentBio = UserProfileManager.getBio(this)

        edtFullName.setText(currentName)
        edtNickname.setText(currentNickname)
        tvFaculty.text = currentFaculty
        tvBatch.text = currentBatch
        edtBio.setText(currentBio)
        tvBioCounter.text = "${currentBio.length}/150"

        selectedFacultyIndex = faculties.indexOf(currentFaculty).let { if (it >= 0) it else 0 }
        selectedBatchIndex = batches.indexOf(currentBatch).let { if (it >= 0) it else 0 }
    }

    private fun setupListeners() {
        // Nút quay lại & Hủy -> Quay về Hồ sơ
        btnBackEditProfile.setOnClickListener {
            finish()
        }

        tvCancelEdit.setOnClickListener {
            finish()
        }

        // Badge & Icon sinh viên đã xác minh
        val showVerifiedToast = View.OnClickListener {
            Toast.makeText(this, "Hồ sơ sinh viên đã được xác minh chính thức từ ĐH Bách Khoa Đà Nẵng ✓", Toast.LENGTH_SHORT).show()
        }
        badgeVerifiedStudent.setOnClickListener(showVerifiedToast)
        btnHeaderStudentBadge.setOnClickListener(showVerifiedToast)

        // Đổi ảnh đại diện
        val avatarClickListener = View.OnClickListener {
            showAvatarOptionsDialog()
        }
        btnAvatarImageContainer.setOnClickListener(avatarClickListener)
        btnCameraFloating.setOnClickListener(avatarClickListener)
        tvChangeAvatarLabel.setOnClickListener(avatarClickListener)

        // Chọn Khoa / Viện
        val openFacultyPicker = View.OnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Chọn Khoa / Viện trực thuộc")
                .setSingleChoiceItems(faculties, selectedFacultyIndex) { dialog, which ->
                    selectedFacultyIndex = which
                    tvFaculty.text = faculties[which]
                    dialog.dismiss()
                }
                .setNegativeButton("Đóng", null)
                .show()
        }
        layoutFacultyPicker.setOnClickListener(openFacultyPicker)
        tvFaculty.setOnClickListener(openFacultyPicker)

        // Chọn Niên khóa
        val openBatchPicker = View.OnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Chọn Niên khóa")
                .setSingleChoiceItems(batches, selectedBatchIndex) { dialog, which ->
                    selectedBatchIndex = which
                    tvBatch.text = batches[which]
                    dialog.dismiss()
                }
                .setNegativeButton("Đóng", null)
                .show()
        }
        layoutBatchPicker.setOnClickListener(openBatchPicker)
        tvBatch.setOnClickListener(openBatchPicker)

        // Đếm ký tự Bio
        edtBio.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val len = s?.length ?: 0
                tvBioCounter.text = "$len/150"
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Thông tin định danh bị khóa (Locked fields)
        val lockedClickListener = View.OnClickListener {
            Toast.makeText(
                this,
                "🔒 Thông tin định danh đã xác thực theo thẻ sinh viên. Vui lòng bấm 'Liên hệ hỗ trợ' nếu muốn chỉnh sửa.",
                Toast.LENGTH_LONG
            ).show()
        }
        cardLockedEmail.setOnClickListener(lockedClickListener)
        cardLockedUniversity.setOnClickListener(lockedClickListener)
        cardLockedMSSV.setOnClickListener(lockedClickListener)

        // Liên hệ hỗ trợ để thay đổi
        btnContactSupportIdentity.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("🎧 Hỗ trợ thay đổi thông tin định danh")
                .setMessage("Để đổi Email trường, Trường đại học hoặc MSSV, bạn cần gửi yêu cầu xác minh lại qua Ban Quản Trị UniTrade Campus.\n\n• Hotline/Zalo KTX: 0912 345 678\n• Email hỗ trợ: hotro@unitrade.edu.vn")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        // NÚT LƯU THAY ĐỔI -> BACK VỀ GIAO DIỆN HỒ SƠ
        btnSaveProfile.setOnClickListener {
            val fullName = edtFullName.text.toString().trim()
            val nickname = edtNickname.text.toString().trim()
            val faculty = tvFaculty.text.toString().trim()
            val batch = tvBatch.text.toString().trim()
            val bio = edtBio.text.toString().trim()

            if (fullName.isEmpty()) {
                edtFullName.error = "Vui lòng nhập họ và tên"
                edtFullName.requestFocus()
                return@setOnClickListener
            }

            // Lưu dữ liệu vào UserProfileManager để dùng xuyên suốt ứng dụng
            UserProfileManager.saveProfile(
                context = this,
                fullName = fullName,
                nickname = nickname,
                faculty = faculty,
                batch = batch,
                bio = bio
            )

            // Gửi kết quả về cho ProfileFragment
            val resultIntent = Intent().apply {
                putExtra("UPDATED_NAME", fullName)
                putExtra("UPDATED_NICKNAME", nickname)
                putExtra("UPDATED_FACULTY", faculty)
                putExtra("UPDATED_BATCH", batch)
                putExtra("UPDATED_BIO", bio)
            }
            setResult(Activity.RESULT_OK, resultIntent)

            Toast.makeText(this, "✓ Đã lưu thay đổi thông tin sinh viên thành công!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun showAvatarOptionsDialog() {
        val options = arrayOf("Chụp ảnh mới từ Camera", "Chọn ảnh từ Thư viện", "Dùng ảnh thẻ sinh viên đã xác minh")
        AlertDialog.Builder(this)
            .setTitle("Đổi ảnh đại diện sinh viên")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> Toast.makeText(this, "Mở máy ảnh chụp ảnh đại diện...", Toast.LENGTH_SHORT).show()
                    1 -> Toast.makeText(this, "Mở thư viện ảnh...", Toast.LENGTH_SHORT).show()
                    2 -> {
                        ivEditAvatar.setImageResource(R.drawable.img_avatar_le_minh_anh)
                        Toast.makeText(this, "Đã chọn ảnh thẻ sinh viên Lê Minh Anh", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
