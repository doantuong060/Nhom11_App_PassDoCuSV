package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.UserProfileManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthResult

class RegisterActivity : AppCompatActivity() {

    private lateinit var btnBackRegister: ImageView
    private lateinit var btnSubStep2: LinearLayout

    private lateinit var edtFullName: EditText
    private lateinit var edtStudentEmail: EditText
    private lateinit var btnClearEmail: ImageView
    private lateinit var boxRecognizedCampus: LinearLayout
    private lateinit var tvRecognizedCampus: TextView

    private lateinit var dropdownUniversity: LinearLayout
    private lateinit var tvSelectedUniversity: TextView

    private lateinit var dropdownFaculty: LinearLayout
    private lateinit var tvSelectedFaculty: TextView

    private lateinit var edtStudentID: EditText
    private lateinit var btnNextStep2: MaterialButton

    private lateinit var cardDuplicateEmailError: LinearLayout
    private lateinit var tvDuplicateEmailMessage: TextView
    private lateinit var btnQuickLoginExisting: MaterialButton
    private lateinit var btnLoginNow: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        val rootView = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackRegister = findViewById(R.id.btnBackRegister)
        btnSubStep2 = findViewById(R.id.btnSubStep2)

        edtFullName = findViewById(R.id.edtFullName)
        edtStudentEmail = findViewById(R.id.edtStudentEmail)
        btnClearEmail = findViewById(R.id.btnClearEmail)
        boxRecognizedCampus = findViewById(R.id.boxRecognizedCampus)
        tvRecognizedCampus = findViewById(R.id.tvRecognizedCampus)

        dropdownUniversity = findViewById(R.id.dropdownUniversity)
        tvSelectedUniversity = findViewById(R.id.tvSelectedUniversity)

        dropdownFaculty = findViewById(R.id.dropdownFaculty)
        tvSelectedFaculty = findViewById(R.id.tvSelectedFaculty)

        edtStudentID = findViewById(R.id.edtStudentID)
        btnNextStep2 = findViewById(R.id.btnNextStep2)

        cardDuplicateEmailError = findViewById(R.id.cardDuplicateEmailError)
        tvDuplicateEmailMessage = findViewById(R.id.tvDuplicateEmailMessage)
        btnQuickLoginExisting = findViewById(R.id.btnQuickLoginExisting)
        btnLoginNow = findViewById(R.id.btnLoginNow)
    }

    private fun setupListeners() {
        btnBackRegister.setOnClickListener {
            if (isTaskRoot) startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        btnClearEmail.setOnClickListener {
            edtStudentEmail.setText("")
            boxRecognizedCampus.visibility = View.GONE
            cardDuplicateEmailError.visibility = View.GONE
        }

        edtStudentEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                cardDuplicateEmailError.visibility = View.GONE
                val email = s?.toString()?.lowercase()?.trim() ?: ""
                when {
                    email.contains("dut.udn.vn") -> {
                        boxRecognizedCampus.visibility = View.VISIBLE
                        tvRecognizedCampus.text = "Đã nhận diện: Đại học Bách khoa – ĐH Đà Nẵng"
                        tvSelectedUniversity.text = "Đại học Bách khoa – ĐH Đà Nẵng"
                    }
                    email.contains("ued.udn.vn") -> {
                        boxRecognizedCampus.visibility = View.VISIBLE
                        tvRecognizedCampus.text = "Đã nhận diện: Đại học Sư phạm – ĐH Đà Nẵng"
                        tvSelectedUniversity.text = "Đại học Sư phạm – ĐH Đà Nẵng"
                    }
                    email.contains("due.udn.vn") -> {
                        boxRecognizedCampus.visibility = View.VISIBLE
                        tvRecognizedCampus.text = "Đã nhận diện: Đại học Kinh tế – ĐH Đà Nẵng"
                        tvSelectedUniversity.text = "Đại học Kinh tế – ĐH Đà Nẵng"
                    }
                    email.contains("vku.udn.vn") -> {
                        boxRecognizedCampus.visibility = View.VISIBLE
                        tvRecognizedCampus.text = "Đã nhận diện: Đại học CNTT & TT Việt - Hàn"
                        tvSelectedUniversity.text = "Đại học CNTT & TT Việt - Hàn"
                    }
                    email.contains("gmail.com") -> {
                        boxRecognizedCampus.visibility = View.GONE
                    }
                    email.contains("@") -> {
                        boxRecognizedCampus.visibility = View.VISIBLE
                        tvRecognizedCampus.text = "Đã nhận diện: Đại học Đà Nẵng"
                    }
                    else -> {
                        boxRecognizedCampus.visibility = View.GONE
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        dropdownUniversity.setOnClickListener {
            val universities = arrayOf(
                "Đại học Bách khoa – ĐH Đà Nẵng",
                "Đại học Sư phạm – ĐH Đà Nẵng",
                "Đại học Kinh tế – ĐH Đà Nẵng",
                "Đại học Ngoại ngữ – ĐH Đà Nẵng",
                "Đại học CNTT & TT Việt - Hàn (VKU)",
                "Trường Y Dược – ĐH Đà Nẵng"
            )
            AlertDialog.Builder(this)
                .setTitle("Chọn trường Đại học / Cao đẳng")
                .setItems(universities) { _, which ->
                    tvSelectedUniversity.text = universities[which]
                }
                .show()
        }

        dropdownFaculty.setOnClickListener {
            val faculties = arrayOf(
                "Khoa Công nghệ Thông tin",
                "Khoa Khoa học & Kỹ thuật Máy tính",
                "Khoa Điện - Điện tử",
                "Khoa Cơ khí Giao thông",
                "Khoa Xây dựng",
                "Khoa Môi trường & Hóa học",
                "Khoa Quản trị Kinh doanh"
            )
            AlertDialog.Builder(this)
                .setTitle("Chọn Khoa / Viện trực thuộc")
                .setItems(faculties) { _, which ->
                    tvSelectedFaculty.text = faculties[which]
                }
                .show()
        }

        btnNextStep2.setOnClickListener { proceedToStep2() }
        btnSubStep2.setOnClickListener { proceedToStep2() }

        btnQuickLoginExisting.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        btnLoginNow.setOnClickListener {
            if (isTaskRoot) startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun proceedToStep2() {
        val name = edtFullName.text.toString().trim()
        val email = edtStudentEmail.text.toString().trim()
        val studentId = edtStudentID.text.toString().trim()
        val university = tvSelectedUniversity.text.toString().trim()
        val faculty = tvSelectedFaculty.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || !email.contains("@")) {
            Toast.makeText(this, "Vui lòng nhập họ tên và email hợp lệ", Toast.LENGTH_SHORT).show()
            return
        }
        if (studentId.isEmpty()) {
            edtStudentID.error = "Vui lòng nhập MSSV"
            return
        }

        // Check email duplication in DB before opening password step
        lifecycleScope.launch {
            val existing = AuthRepository.getUserByEmail(this@RegisterActivity, email)
            if (existing != null) {
                cardDuplicateEmailError.visibility = View.VISIBLE
                tvDuplicateEmailMessage.text = "Tài khoản $email đã đăng ký."
                Toast.makeText(this@RegisterActivity, "Email $email đã tồn tại trên hệ thống!", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val step2View = layoutInflater.inflate(R.layout.dialog_register_step2_password, null)
            val edtNewPass = step2View.findViewById<EditText>(R.id.edtNewPassword)
            val edtConfirmPass = step2View.findViewById<EditText>(R.id.edtConfirmPassword)
            val cbTerms = step2View.findViewById<CheckBox>(R.id.cbAcceptTerms)

            AlertDialog.Builder(this@RegisterActivity)
                .setTitle("Bước 2: Mật khẩu & Điều khoản")
                .setView(step2View)
                .setPositiveButton("Hoàn tất đăng ký") { _, _ ->
                    val p1 = edtNewPass.text.toString()
                    val p2 = edtConfirmPass.text.toString()
                    if (p1.length < 6) {
                        Toast.makeText(this@RegisterActivity, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    if (p1 != p2) {
                        Toast.makeText(this@RegisterActivity, "Mật khẩu xác nhận không trùng khớp", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    if (cbTerms != null && !cbTerms.isChecked) {
                        Toast.makeText(this@RegisterActivity, "Bạn cần đồng ý với Quy chế cộng đồng", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    lifecycleScope.launch {
                        val regResult = AuthRepository.register(
                            this@RegisterActivity, name, email, university, faculty, studentId, p1
                        )
                        when (regResult) {
                            is AuthResult.Success -> {
                                val user = regResult.user
                                UserProfileManager.syncCacheFromUser(
                                    this@RegisterActivity,
                                    user.fullName,
                                    user.nickname,
                                    user.faculty,
                                    user.batch,
                                    user.bio,
                                    user.preferredAddress
                                )
                                Toast.makeText(
                                    this@RegisterActivity,
                                    "🎉 Chúc mừng ${user.fullName} đã đăng ký tài khoản UniTrade thành công!",
                                    Toast.LENGTH_LONG
                                ).show()
                                val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                            }
                            is AuthResult.Error -> {
                                if (regResult.isDuplicateEmail) {
                                    cardDuplicateEmailError.visibility = View.VISIBLE
                                    tvDuplicateEmailMessage.text = "Tài khoản $email đã đăng ký."
                                }
                                Toast.makeText(this@RegisterActivity, regResult.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                .setNegativeButton("Quay lại", null)
                .show()
        }
    }
}
