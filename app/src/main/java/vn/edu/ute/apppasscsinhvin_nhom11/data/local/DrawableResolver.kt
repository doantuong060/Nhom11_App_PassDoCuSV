package vn.edu.ute.apppasscsinhvin_nhom11.data.local

import android.content.Context
import android.widget.ImageView
import androidx.core.net.toUri
import vn.edu.ute.apppasscsinhvin_nhom11.R

object DrawableResolver {

    fun resolveDrawableId(context: Context, resName: String?, fallbackResId: Int = R.drawable.img_product_giai_tich): Int {
        if (resName.isNullOrBlank()) return fallbackResId
        val id = context.resources.getIdentifier(resName, "drawable", context.packageName)
        return if (id != 0) id else fallbackResId
    }

    fun resolveResourceName(context: Context, resId: Int, fallbackName: String = "img_product_giai_tich"): String {
        return try {
            context.resources.getResourceEntryName(resId)
        } catch (_: Exception) {
            fallbackName
        }
    }

    fun bindImage(
        @Suppress("UNUSED_PARAMETER") context: Context,
        imageView: ImageView,
        resName: String?,
        imageUri: String? = null,
        fallbackResId: Int = R.drawable.img_product_giai_tich
    ) {
        bindImage(imageView, resName, imageUri, fallbackResId)
    }

    fun bindImage(
        imageView: ImageView,
        resName: String?,
        imageUri: String? = null,
        fallbackResId: Int = R.drawable.img_product_giai_tich
    ) {
        if (!imageUri.isNullOrBlank()) {
            try {
                imageView.setImageDrawable(null)
                imageView.setImageURI(imageUri.toUri())
                if (imageView.drawable != null) return
            } catch (_: Exception) {
                // Fallback to bundled drawable if URI is no longer readable
            }
        }
        imageView.setImageResource(resolveDrawableId(imageView.context, resName, fallbackResId))
    }

    fun inferDrawableNameFromTitle(title: String): String {
        return when {
            title.contains("casio", true) || title.contains("máy tính", true) -> "img_detail_rel_2"
            title.contains("c++", true) -> "img_search_res_1"
            title.contains("đại số", true) -> "img_detail_rel_1"
            title.contains("giải tích", true) && title.contains("combo", true) -> "img_detail_rel_4"
            title.contains("giải tích", true) -> "img_product_giai_tich"
            title.contains("vật lý", true) || title.contains("vở", true) -> "img_detail_rel_3"
            title.contains("đề cương", true) -> "img_listing_de_cuong"
            title.contains("cấu trúc", true) -> "img_search_res_4"
            title.contains("bình", true) || title.contains("lock", true) -> "img_product_binh_giu_nhiet"
            title.contains("nồi cơm", true) -> "img_product_noi_com_dien"
            title.contains("bàn", true) -> "img_product_ban_hoc_gap"
            title.contains("đèn", true) -> "img_combo_lamp"
            title.contains("tai nghe", true) -> "img_product_tai_nghe"
            title.contains("triết", true) -> "img_product_tai_lieu_triet"
            title.contains("vẽ", true) || title.contains("dụng cụ", true) -> "img_product_dung_cu_ve"
            title.contains("combo", true) -> "img_combo_preview_hero"
            else -> "img_product_giai_tich"
        }
    }
}
