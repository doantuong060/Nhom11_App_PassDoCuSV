package vn.edu.ute.apppasscsinhvin_nhom11.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemProductCardBinding
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import java.text.DecimalFormat

class ProductAdapter(
    private val products: MutableList<Product>,
    private val onProductClick: (Product) -> Unit,
    private val onFavoriteToggle: (Product, Boolean) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private val priceFormatter = DecimalFormat("#,###")

    inner class ProductViewHolder(private val binding: ItemProductCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.tvProductTitle.text = product.title
            binding.tvConditionTag.text = product.condition
            binding.tvLocation.text = product.location
            binding.tvTimeAgo.text = product.timeAgo

            // Real image binding (ưu tiên ảnh chụp/thư viện, fallback drawable)
            vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.bindImage(
                binding.ivProductImage,
                null,
                product.imageUri,
                product.imageResId ?: vn.edu.ute.apppasscsinhvin_nhom11.R.drawable.img_product_giai_tich
            )

            // Price & Free logic
            if (product.isFree || product.price == 0L) {
                binding.tvPrice.text = "0đ (MIỄN PHÍ)"
                binding.tvPrice.setTextColor(ContextCompat.getColor(binding.root.context, R.color.primary))
                binding.tvFreeBadge.visibility = View.VISIBLE
                binding.layoutVerifiedBadge.visibility = View.GONE
            } else {
                binding.tvPrice.text = "${priceFormatter.format(product.price)}đ"
                binding.tvPrice.setTextColor(ContextCompat.getColor(binding.root.context, R.color.primary))
                binding.tvFreeBadge.visibility = View.GONE
                binding.layoutVerifiedBadge.visibility = if (product.isVerifiedSeller) View.VISIBLE else View.GONE
            }

            // Original price & Discount percent
            if (product.originalPrice != null && product.originalPrice > product.price) {
                binding.tvOriginalPrice.visibility = View.VISIBLE
                binding.tvOriginalPrice.text = "${priceFormatter.format(product.originalPrice)}đ"
                binding.tvOriginalPrice.paintFlags = binding.tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                if (product.discountPercent != null && product.discountPercent > 0) {
                    binding.tvDiscountBadge.visibility = View.VISIBLE
                    binding.tvDiscountBadge.text = "-${product.discountPercent}%"
                } else {
                    binding.tvDiscountBadge.visibility = View.GONE
                }
            } else {
                binding.tvOriginalPrice.visibility = View.GONE
                binding.tvDiscountBadge.visibility = View.GONE
            }

            // Favorite Icon
            val isFav = vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.isFavorite(product)
            product.isFavorite = isFav
            updateFavoriteIcon(isFav)
            binding.btnFavorite.setOnClickListener {
                val newState = vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.toggleFavorite(product)
                updateFavoriteIcon(newState)
                onFavoriteToggle(product, newState)
            }

            // Card & Image Click
            val productClickListener = View.OnClickListener {
                onProductClick(product)
            }
            binding.root.setOnClickListener(productClickListener)
            binding.cardProduct.setOnClickListener(productClickListener)
            binding.ivProductImage.setOnClickListener(productClickListener)
            binding.tvProductTitle.setOnClickListener(productClickListener)
        }

        private fun updateFavoriteIcon(isFavorite: Boolean) {
            val iconRes = if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_heart_outline
            binding.btnFavorite.setImageResource(iconRes)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    fun updateData(newProducts: List<Product>) {
        products.clear()
        products.addAll(newProducts)
        notifyDataSetChanged()
    }
}
