package vn.edu.ute.apppasscsinhvin_nhom11.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DatabaseSeeder
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SessionManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.UniTradeDatabase
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.FavoriteEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import vn.edu.ute.apppasscsinhvin_nhom11.model.toProduct
import java.util.concurrent.ConcurrentHashMap

object FavoriteManager {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    private var appContext: Context? = null

    private val favoriteMap = ConcurrentHashMap<String, Product>()
    private val titleToIdMap = ConcurrentHashMap<String, String>()

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    suspend fun refreshFromDb(context: Context): List<Product> = withContext(Dispatchers.IO) {
        init(context)
        val db = UniTradeDatabase.getInstance(context)
        DatabaseSeeder.ensureSeeded(context, db)
        val userId = SessionManager.getCurrentUserId(context)
        val entities = db.catalogDao().getFavoriteListings(userId)

        val refreshed = LinkedHashMap<String, Product>()
        val titleMap = HashMap<String, String>()
        for (entity in entities) {
            val seller = db.userDao().getUserById(entity.sellerId)
            val isVerified = seller?.verificationStatus == "VERIFIED"
            val p = entity.toProduct(context, isVerifiedSeller = isVerified, isFavorite = true)
            refreshed[entity.id] = p
            titleMap[entity.title] = entity.id
        }

        favoriteMap.clear()
        favoriteMap.putAll(refreshed)
        titleToIdMap.clear()
        titleToIdMap.putAll(titleMap)

        refreshed.values.toList()
    }

    fun isFavorite(product: Product): Boolean {
        return favoriteMap.containsKey(product.id) || titleToIdMap.containsKey(product.title)
    }

    fun isFavorite(id: String, title: String): Boolean {
        return (id.isNotEmpty() && favoriteMap.containsKey(id)) ||
            (title.isNotEmpty() && titleToIdMap.containsKey(title))
    }

    fun isFavorite(key: String): Boolean {
        return favoriteMap.containsKey(key) || titleToIdMap.containsKey(key)
    }

    fun setFavorite(product: Product, isFav: Boolean) {
        product.isFavorite = isFav
        if (isFav) {
            val copy = product.copy(isFavorite = true)
            favoriteMap[product.id] = copy
            titleToIdMap[product.title] = product.id
        } else {
            favoriteMap.remove(product.id)
            titleToIdMap.remove(product.title)
        }
        persistFavoriteChangeAsync(product.id, product, isFav)
    }

    fun setFavorite(id: String, title: String, isFav: Boolean) {
        val resolvedId = when {
            id.isNotEmpty() -> id
            titleToIdMap.containsKey(title) -> titleToIdMap[title] ?: "fav_${title.hashCode()}"
            else -> "fav_${title.hashCode()}"
        }
        if (!isFav) {
            favoriteMap.remove(resolvedId)
            if (title.isNotEmpty()) titleToIdMap.remove(title)
            persistFavoriteChangeAsync(resolvedId, null, false)
        } else {
            if (!isFavorite(resolvedId, title)) {
                val resName = DrawableResolver.inferDrawableNameFromTitle(title)
                val resId = appContext?.let { DrawableResolver.resolveDrawableId(it, resName) }
                    ?: R.drawable.img_product_giai_tich
                val dummy = Product(
                    id = resolvedId,
                    title = title,
                    price = 100000L,
                    condition = "Tốt",
                    isFavorite = true,
                    location = "Ký túc xá",
                    timeAgo = "Vừa xong",
                    imageResId = resId
                )
                favoriteMap[dummy.id] = dummy
                titleToIdMap[dummy.title] = dummy.id
                persistFavoriteChangeAsync(dummy.id, dummy, true)
            }
        }
    }

    fun toggleFavorite(product: Product): Boolean {
        val newState = !isFavorite(product)
        setFavorite(product, newState)
        return newState
    }

    fun toggleFavorite(id: String, title: String): Boolean {
        val newState = !isFavorite(id, title)
        setFavorite(id, title, newState)
        return newState
    }

    fun getAllFavorites(): List<Product> {
        return favoriteMap.values.distinctBy { it.id }.toList()
    }

    fun getFavoriteCount(): Int = favoriteMap.size

    private fun persistFavoriteChangeAsync(listingId: String, fallbackProduct: Product?, isFav: Boolean) {
        val ctx = appContext ?: return
        ioScope.launch {
            val db = UniTradeDatabase.getInstance(ctx)
            DatabaseSeeder.ensureSeeded(ctx, db)
            val userId = SessionManager.getCurrentUserId(ctx)
            val existingListing = db.catalogDao().getListingById(listingId)
                ?: fallbackProduct?.let { db.catalogDao().getListingByTitle(it.title) }

            val targetListingId = existingListing?.id ?: run {
                if (!isFav || fallbackProduct == null) return@launch
                val resName = fallbackProduct.imageResId?.let { DrawableResolver.resolveResourceName(ctx, it) }
                    ?: DrawableResolver.inferDrawableNameFromTitle(fallbackProduct.title)
                val inserted = ListingEntity(
                    id = listingId,
                    sellerId = fallbackProduct.sellerId,
                    categoryId = fallbackProduct.categoryId,
                    campusId = fallbackProduct.campusId,
                    hubName = fallbackProduct.location,
                    listingType = fallbackProduct.listingType,
                    title = fallbackProduct.title,
                    normalizedTitle = SecurityUtils.normalizeText(fallbackProduct.title),
                    description = fallbackProduct.description,
                    condition = fallbackProduct.condition,
                    price = fallbackProduct.price,
                    originalPrice = fallbackProduct.originalPrice,
                    discountPercent = fallbackProduct.discountPercent,
                    isFree = fallbackProduct.isFree,
                    status = "ACTIVE",
                    primaryImageResName = resName,
                    timeAgoLabel = fallbackProduct.timeAgo
                )
                db.catalogDao().insertListing(inserted)
                inserted.id
            }

            if (isFav) {
                db.catalogDao().insertFavorite(FavoriteEntity(userId, targetListingId))
                db.catalogDao().adjustSaveCount(targetListingId, 1)
            } else {
                db.catalogDao().deleteFavorite(userId, targetListingId)
                db.catalogDao().adjustSaveCount(targetListingId, -1)
            }
        }
    }
}
