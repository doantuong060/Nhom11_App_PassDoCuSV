package vn.edu.ute.apppasscsinhvin_nhom11.data

import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import java.text.Normalizer
import java.util.regex.Pattern

object ProductRepository {

    fun normalize(s: String): String {
        val nfd = Normalizer.normalize(s, Normalizer.Form.NFD)
        return Pattern.compile("\\p{InCombiningDiacriticalMarks}+")
            .matcher(nfd)
            .replaceAll("")
            .replace('đ', 'd')
            .replace('Đ', 'D')
            .lowercase()
            .trim()
    }

    private val masterProducts: List<Product> = listOf(
        // === NHÓM 1: MÁY TÍNH CASIO FX-580 & MÁY TÍNH BỎ TÚI ===
        Product(
            id = "casio1",
            title = "Máy tính Casio fx-580VN X chính hãng Bitex",
            price = 380000,
            originalPrice = 650000,
            discountPercent = 42,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "KTX Khu A",
            timeAgo = "10p trước",
            imageResId = R.drawable.img_detail_rel_2
        ),
        Product(
            id = "casio2",
            title = "Máy tính Casio fx-580VN X ClassWiz",
            price = 350000,
            originalPrice = 650000,
            discountPercent = 46,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "KTX Khu A",
            timeAgo = "30p trước",
            imageResId = R.drawable.img_detail_rel_2
        ),
        Product(
            id = "casio3",
            title = "Máy tính Casio fx-580VN X màu hồng pastel",
            price = 420000,
            originalPrice = 680000,
            discountPercent = 38,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "Sảnh KTX Khu A",
            timeAgo = "1h trước",
            imageResId = R.drawable.img_detail_rel_2
        ),
        Product(
            id = "casio4",
            title = "Máy tính Casio fx 580 VNX còn bảo hành Bitex",
            price = 390000,
            originalPrice = 670000,
            discountPercent = 41,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "Giảng đường Khu B",
            timeAgo = "2h trước",
            imageResId = R.drawable.img_detail_rel_2
        ),
        Product(
            id = "casio5",
            title = "Máy tính Casio fx-580VN X tặng kèm bao da",
            price = 370000,
            originalPrice = 650000,
            discountPercent = 43,
            condition = "Như mới",
            isVerifiedSeller = true,
            location = "Thư viện trung tâm",
            timeAgo = "3h trước",
            imageResId = R.drawable.img_detail_rel_2
        ),
        Product(
            id = "casio6",
            title = "Máy tính Casio fx-570VN Plus 2nd Edition",
            price = 180000,
            originalPrice = 450000,
            discountPercent = 60,
            condition = "Khá",
            isVerifiedSeller = false,
            location = "KTX Khu A",
            timeAgo = "Hôm qua",
            imageResId = R.drawable.img_detail_rel_2
        ),

        // === NHÓM 2: GIÁO TRÌNH C++ & LẬP TRÌNH ===
        Product(
            id = "cpp1",
            title = "Giáo trình C++ & Lập trình hướng đối tượng",
            price = 65000,
            originalPrice = 120000,
            discountPercent = 46,
            condition = "Như mới",
            isVerifiedSeller = true,
            location = "KTX Khu A",
            timeAgo = "15p trước",
            imageResId = R.drawable.img_search_res_1
        ),
        Product(
            id = "cpp2",
            title = "Giáo trình C++ nâng cao ĐH Bách Khoa",
            price = 50000,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "Sảnh KTX Khu A",
            timeAgo = "1h trước",
            imageResId = R.drawable.img_search_res_2
        ),
        Product(
            id = "cpp3",
            title = "Sách bài tập & giáo trình C++ cơ bản",
            price = 0,
            isFree = true,
            condition = "Tốt",
            isVerifiedSeller = false,
            location = "KTX Khu A",
            timeAgo = "Hôm nay",
            imageResId = R.drawable.img_search_res_3
        ),
        Product(
            id = "cpp4",
            title = "Giáo trình C++ thầy Trần Đan Thư",
            price = 80000,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "Thư viện KTX",
            timeAgo = "3h trước",
            imageResId = R.drawable.img_search_res_4
        ),
        Product(
            id = "cpp5",
            title = "Combo Đề cương & Giáo trình C++",
            price = 55000,
            condition = "Khá",
            isVerifiedSeller = true,
            location = "KTX Khu A",
            timeAgo = "Hôm qua",
            imageResId = R.drawable.img_search_res_5
        ),
        Product(
            id = "cpp6",
            title = "Giáo trình C++ Primer Plus (Tiếng Việt)",
            price = 110000,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "Sảnh KTX Khu A",
            timeAgo = "2 ngày trước",
            imageResId = R.drawable.img_search_res_6
        ),

        // === NHÓM 3: SÁCH & GIÁO TRÌNH ĐẠI CƯƠNG KHÁC ===
        Product(
            id = "p1",
            title = "Giáo trình Giải tích 1 & 2 ĐHBK",
            price = 100000,
            originalPrice = 180000,
            discountPercent = 44,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "Thư viện ĐH Bách khoa",
            timeAgo = "2h trước",
            imageResId = R.drawable.img_product_giai_tich
        ),
        Product(
            id = "p3",
            title = "Bộ tài liệu Ôn thi Triết & Đề cương",
            price = 0,
            condition = "Khá",
            isVerifiedSeller = false,
            isFree = true,
            location = "Cổng KTX",
            timeAgo = "30p trước",
            imageResId = R.drawable.img_product_tai_lieu_triet
        ),
        Product(
            id = "p8",
            title = "Giáo trình Cấu trúc dữ liệu & Giải thuật",
            price = 55000,
            originalPrice = 110000,
            discountPercent = 50,
            condition = "Như mới",
            isVerifiedSeller = true,
            location = "Giảng đường Khu B",
            timeAgo = "4h trước",
            imageResId = R.drawable.img_search_res_4
        ),
        Product(
            id = "p10",
            title = "Giáo trình Đại số tuyến tính",
            price = 45000,
            originalPrice = 90000,
            discountPercent = 50,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "KTX Khu A",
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
            location = "KTX Khu A",
            timeAgo = "8h trước",
            imageResId = R.drawable.img_detail_rel_4
        ),

        // === NHÓM 4: ĐỒ DÙNG HỌC TẬP & KỸ THUẬT ===
        Product(
            id = "p7",
            title = "Bộ dụng cụ vẽ Kỹ thuật & Thước chữ T",
            price = 75000,
            originalPrice = 130000,
            discountPercent = 42,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "KTX Khu A",
            timeAgo = "3h trước",
            imageResId = R.drawable.img_product_dung_cu_ve
        ),
        Product(
            id = "p5",
            title = "Bàn học gấp gọn sinh viên",
            price = 220000,
            condition = "Như mới",
            isVerifiedSeller = true,
            location = "Sảnh KTX Khu A",
            timeAgo = "Hôm nay",
            imageResId = R.drawable.img_product_ban_hoc_gap
        ),
        Product(
            id = "p14",
            title = "Đèn học LED chống cận cắm USB",
            price = 85000,
            originalPrice = 160000,
            discountPercent = 47,
            condition = "Tốt",
            isVerifiedSeller = false,
            location = "KTX Khu A",
            timeAgo = "Hôm qua",
            imageResId = R.drawable.img_combo_lamp
        ),

        // === NHÓM 5: GIA DỤNG KTX & THIẾT BỊ ===
        Product(
            id = "p2",
            title = "Bình giữ nhiệt Lock&Lock 500ml Inox",
            price = 80000,
            originalPrice = 150000,
            discountPercent = 47,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "KTX Khu A",
            timeAgo = "1h trước",
            imageResId = R.drawable.img_product_binh_giu_nhiet
        ),
        Product(
            id = "p4",
            title = "Nồi cơm điện mini 1L Lock&Lock",
            price = 180000,
            originalPrice = 350000,
            discountPercent = 48,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "KTX Khu A",
            timeAgo = "Hôm qua",
            imageResId = R.drawable.img_product_noi_com_dien
        ),
        Product(
            id = "p6",
            title = "Tai nghe Type-C chống ồn nhẹ",
            price = 60000,
            condition = "Tốt",
            isVerifiedSeller = false,
            location = "KTX Khu A",
            timeAgo = "Hôm qua",
            imageResId = R.drawable.img_product_tai_nghe
        ),
        Product(
            id = "p16",
            title = "Áo khoác đồng phục trường ĐHBK size L",
            price = 90000,
            originalPrice = 180000,
            discountPercent = 50,
            condition = "Tốt",
            isVerifiedSeller = true,
            location = "Giảng đường Khu B",
            timeAgo = "2 ngày trước",
            imageResId = R.drawable.img_search_res_6
        )
    )

    fun getAllProducts(): List<Product> = masterProducts

    fun searchProducts(
        query: String?,
        priceRange: String? = null,
        condition: String? = null,
        campus: String? = null,
        verifiedOnly: Boolean = false,
        sortOption: String = "Phù hợp nhất"
    ): List<Product> {
        val normQuery = if (!query.isNullOrBlank()) normalize(query) else ""
        val queryTokens = if (normQuery.isNotEmpty()) {
            normQuery.split("\\s+".toRegex()).filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        val filtered = masterProducts.filter { product ->
            val normTitle = normalize(product.title)
            val normLoc = normalize(product.location)

            // 1. Text Query Matching
            val matchesQuery = if (queryTokens.isEmpty()) {
                true
            } else {
                queryTokens.all { token ->
                    normTitle.contains(token) || normLoc.contains(token)
                }
            }
            if (!matchesQuery) return@filter false

            // 2. Price Filter
            val matchesPrice = when {
                priceRange == null || priceRange.contains("Mọi", true) || priceRange.contains("Tất cả", true) -> true
                priceRange.contains("0đ", true) || priceRange.contains("Tặng", true) -> product.isFree || product.price == 0L
                priceRange.contains("Dưới", true) || priceRange.contains("< 50", true) -> product.price in 1..49999
                priceRange.contains("50k – 200k", true) || priceRange.contains("50k - 200k", true) -> product.price in 50000..200000
                priceRange.contains("200k – 500k", true) || priceRange.contains("200k - 500k", true) -> product.price in 200000..500000
                priceRange.contains("50k – 500k", true) || priceRange.contains("50k - 500k", true) -> product.price in 50000..500000
                else -> true
            }
            if (!matchesPrice) return@filter false

            // 3. Condition Filter
            val matchesCondition = when {
                condition == null || condition.contains("Tất cả", true) -> true
                condition.contains("Như mới", true) -> product.condition.contains("Như mới", true) || product.condition.contains("mới 9", true)
                condition.contains("Tốt", true) -> product.condition.contains("Tốt", true) || product.condition.contains("Như mới", true)
                condition.contains("Khá", true) -> true // Khá or better
                else -> product.condition.contains(condition, true)
            }
            if (!matchesCondition) return@filter false

            // 4. Campus / Location Filter
            val matchesCampus = when {
                campus == null || campus.contains("Tất cả", true) -> true
                campus.contains("Khu A", true) -> normLoc.contains("khu a") || (normLoc.contains("ktx") && !normLoc.contains("khu b"))
                campus.contains("Khu B", true) -> normLoc.contains("khu b") || normLoc.contains("giang duong")
                campus.contains("Thư viện", true) -> normLoc.contains("thu vien")
                else -> normLoc.contains(normalize(campus))
            }
            if (!matchesCampus) return@filter false

            // 5. Verified Seller Filter
            if (verifiedOnly && !product.isVerifiedSeller) {
                return@filter false
            }

            true
        }

        // 6. Sorting
        return when {
            sortOption.contains("thấp đến cao", true) -> filtered.sortedBy { it.price }
            sortOption.contains("cao đến thấp", true) -> filtered.sortedByDescending { it.price }
            sortOption.contains("Mới đăng", true) -> filtered.sortedByDescending { it.id }
            else -> filtered
        }
    }
}
