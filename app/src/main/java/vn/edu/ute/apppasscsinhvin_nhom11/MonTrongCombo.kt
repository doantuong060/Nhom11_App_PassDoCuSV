package vn.edu.ute.apppasscsinhvin_nhom11

data class MonTrongCombo(
    val id: Long = System.currentTimeMillis(),
    var tenMon: String = "",
    var tinhTrang: String = "Như mới", // Các giá trị: "Như mới", "Tốt", "Khá", "Cũ"
    var hinhAnhResId: Int = R.drawable.ic_launcher_background
)