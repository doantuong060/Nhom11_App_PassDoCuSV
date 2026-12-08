package vn.edu.ute.apppasscsinhvin_nhom11.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DatabaseSeeder
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SessionManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.UniTradeDatabase
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CampusEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CampusHubEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CategoryEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ComboItemEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.PriceTrackingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SupportTicketEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.TransactionEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product
import vn.edu.ute.apppasscsinhvin_nhom11.model.toProduct

data class ListingDetailBundle(
    val listing: ListingEntity,
    val seller: UserEntity?,
    val comboItems: List<ComboItemEntity>,
    val relatedProducts: List<Product>,
    val isFavorite: Boolean,
    val activeTracking: PriceTrackingEntity?
)

data class ComboDraftInput(
    val id: String? = null,
    var title: String = "",
    var categoryName: String = "Tài liệu + Đồ dùng",
    var categoryId: String = "books",
    var items: MutableList<ComboItemEntity> = mutableListOf(),
    var comboPrice: Long = 220000L,
    var estimatedRetailPrice: Long = 350000L,
    var description: String = "",
    var meetingSpots: List<String> = listOf("Căng tin KTX", "Thư viện trung tâm")
)

object ProductRepository {

    var currentComboDraft = ComboDraftInput()

    fun normalize(s: String): String = SecurityUtils.normalizeText(s)

    private suspend fun db(context: Context): UniTradeDatabase {
        val database = UniTradeDatabase.getInstance(context)
        DatabaseSeeder.ensureSeeded(context, database)
        return database
    }

    suspend fun getCampuses(context: Context): List<CampusEntity> = withContext(Dispatchers.IO) {
        db(context).catalogDao().getAllCampuses()
    }

    suspend fun getHubsForCampus(context: Context, campusId: String): List<CampusHubEntity> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val hubs = if (campusId == "campus_all") {
                listOf(
                    CampusHubEntity("hub_all", "campus_all", "Tất cả điểm hẹn", "", 0)
                ) + database.catalogDao().getAllHubs().filter { it.id != "hub_all" }.take(6)
            } else {
                listOf(
                    CampusHubEntity("hub_all", campusId, "Tất cả điểm hẹn", "", 0)
                ) + database.catalogDao().getHubsByCampus(campusId)
            }
            hubs
        }

    suspend fun getCategories(context: Context): List<CategoryEntity> = withContext(Dispatchers.IO) {
        db(context).catalogDao().getAllCategories()
    }

    suspend fun getActiveProductsFromDb(context: Context): List<Product> = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        val favIds = database.catalogDao().getFavoriteListingIds(userId).toSet()
        database.catalogDao().getAllActiveListings().map { entity ->
            val seller = database.userDao().getUserById(entity.sellerId)
            entity.toProduct(
                context = context,
                isVerifiedSeller = seller?.verificationStatus == "VERIFIED",
                isFavorite = entity.id in favIds
            )
        }
    }

    suspend fun getSellerActiveProducts(context: Context, sellerId: String): List<Product> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            val favIds = database.catalogDao().getFavoriteListingIds(userId).toSet()
            val seller = database.userDao().getUserById(sellerId)
            val isVerified = seller?.verificationStatus == "VERIFIED"
            database.catalogDao().getListingsBySellerAndStatus(sellerId, "ACTIVE").map { entity ->
                entity.toProduct(context, isVerifiedSeller = isVerified, isFavorite = entity.id in favIds)
            }
        }

    suspend fun searchProductsFromDb(
        context: Context,
        query: String? = null,
        priceRange: String? = null,
        condition: String? = null,
        campus: String? = null,
        categoryId: String? = null,
        hubName: String? = null,
        verifiedOnly: Boolean = false,
        sortOption: String = "Phù hợp nhất"
    ): List<Product> = withContext(Dispatchers.IO) {
        val all = getActiveProductsFromDb(context)
        filterProductList(all, query, priceRange, condition, campus, categoryId, hubName, verifiedOnly, sortOption)
    }

    fun filterProductList(
        source: List<Product>,
        query: String? = null,
        priceRange: String? = null,
        condition: String? = null,
        campus: String? = null,
        categoryId: String? = null,
        hubName: String? = null,
        verifiedOnly: Boolean = false,
        sortOption: String = "Phù hợp nhất"
    ): List<Product> {
        val normQuery = if (!query.isNullOrBlank()) normalize(query) else ""
        val queryTokens = if (normQuery.isNotEmpty()) {
            normQuery.split("\\s+".toRegex()).filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        val filtered = source.filter { product ->
            val normTitle = normalize(product.title)
            val normLoc = normalize(product.location)

            val matchesQuery = if (queryTokens.isEmpty()) {
                true
            } else {
                queryTokens.all { token -> normTitle.contains(token) || normLoc.contains(token) }
            }
            if (!matchesQuery) return@filter false

            val matchesCategory = categoryId.isNullOrBlank() || categoryId == "all" || product.categoryId == categoryId
            if (!matchesCategory) return@filter false

            val matchesHub = hubName.isNullOrBlank() || hubName.contains("Tất cả", true) ||
                normLoc.contains(normalize(hubName))
            if (!matchesHub) return@filter false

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

            val matchesCondition = when {
                condition == null || condition.contains("Tất cả", true) -> true
                condition.contains("Như mới", true) -> product.condition.contains("Như mới", true) || product.condition.contains("mới 9", true)
                condition.contains("Tốt", true) -> product.condition.contains("Tốt", true) || product.condition.contains("Như mới", true) || product.condition.contains("mới 9", true)
                condition.contains("Khá", true) -> true
                else -> product.condition.contains(condition, true)
            }
            if (!matchesCondition) return@filter false

            val matchesCampus = when {
                campus == null || campus.contains("Tất cả", true) -> true
                campus.contains("Bách khoa", true) -> product.campusId == "campus_bk" || normLoc.contains("bach khoa")
                campus.contains("Khu A", true) -> normLoc.contains("khu a") || (normLoc.contains("ktx") && !normLoc.contains("khu b"))
                campus.contains("Khu B", true) -> normLoc.contains("khu b") || normLoc.contains("giang duong")
                campus.contains("Thư viện", true) -> normLoc.contains("thu vien")
                campus.contains("Sư phạm", true) || campus.contains("UTE", true) -> product.campusId == "campus_ute" || normLoc.contains("ute")
                campus.contains("VKU", true) -> product.campusId == "campus_vku" || normLoc.contains("vku")
                campus.contains("Kinh tế", true) || campus.contains("DUE", true) -> product.campusId == "campus_due" || normLoc.contains("due")
                else -> product.campusId == campus || normLoc.contains(normalize(campus))
            }
            if (!matchesCampus) return@filter false

            if (verifiedOnly && !product.isVerifiedSeller) return@filter false

            true
        }

        return when {
            sortOption.contains("thấp đến cao", true) -> filtered.sortedBy { it.price }
            sortOption.contains("cao đến thấp", true) -> filtered.sortedByDescending { it.price }
            sortOption.contains("Mới đăng", true) -> filtered.sortedByDescending { it.id }
            else -> filtered
        }
    }

    suspend fun getListingById(context: Context, listingId: String): ListingEntity? =
        withContext(Dispatchers.IO) {
            db(context).catalogDao().getListingById(listingId)
        }

    suspend fun getListingDetail(
        context: Context,
        listingId: String?,
        titleFallback: String?
    ): ListingDetailBundle? = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)

        val listing = when {
            !listingId.isNullOrBlank() -> database.catalogDao().getListingById(listingId)
            else -> null
        } ?: titleFallback?.takeIf { it.isNotBlank() }?.let {
            database.catalogDao().getListingByTitle(it)
                ?: database.catalogDao().getAllActiveListings().firstOrNull { l ->
                    l.title.contains(it, ignoreCase = true) || it.contains(l.title, ignoreCase = true)
                }
        } ?: database.catalogDao().getAllActiveListings().firstOrNull()
            ?: return@withContext null

        database.catalogDao().incrementViewCount(listing.id)
        val seller = database.userDao().getUserById(listing.sellerId)
        val comboItems = if (listing.listingType == "COMBO") {
            database.catalogDao().getComboItems(listing.id)
        } else {
            emptyList()
        }
        val favIds = database.catalogDao().getFavoriteListingIds(userId).toSet()
        val related = database.catalogDao().getAllActiveListings()
            .filter { it.id != listing.id }
            .sortedByDescending { it.categoryId == listing.categoryId }
            .take(8)
            .map {
                val relSeller = database.userDao().getUserById(it.sellerId)
                it.toProduct(context, relSeller?.verificationStatus == "VERIFIED", it.id in favIds)
            }
        val tracking = database.catalogDao().getActiveTracking(userId, listing.id)

        ListingDetailBundle(
            listing = listing.copy(viewCount = listing.viewCount + 1),
            seller = seller,
            comboItems = comboItems,
            relatedProducts = related,
            isFavorite = listing.id in favIds,
            activeTracking = tracking
        )
    }

    suspend fun createSingleListing(
        context: Context,
        title: String,
        categoryId: String,
        condition: String,
        price: Long,
        isFree: Boolean,
        hubName: String,
        description: String,
        imageResId: Int,
        imageUri: String? = null
    ): ListingEntity = withContext(Dispatchers.IO) {
        val database = db(context)
        val user = database.userDao().getUserById(SessionManager.getCurrentUserId(context))
        val sellerId = user?.id ?: DatabaseSeeder.DEFAULT_USER_ID
        val isVerified = user?.verificationStatus == "VERIFIED"
        val now = System.currentTimeMillis()
        val id = "post_${now}"
        val resName = DrawableResolver.resolveResourceName(context, imageResId)
        val status = if (isVerified) "ACTIVE" else "PENDING"
        val campusId = when {
            hubName.contains("KTX", true) -> "campus_ktx"
            hubName.contains("UTE", true) -> "campus_ute"
            hubName.contains("VKU", true) -> "campus_vku"
            hubName.contains("DUE", true) -> "campus_due"
            else -> user?.campusId ?: "campus_bk"
        }

        val entity = ListingEntity(
            id = id,
            sellerId = sellerId,
            categoryId = categoryId,
            campusId = campusId,
            hubName = hubName,
            listingType = "SINGLE",
            title = title.trim(),
            normalizedTitle = normalize(title),
            description = description.trim().ifBlank { "$title tình trạng $condition, giao dịch tại $hubName." },
            condition = condition,
            price = if (isFree) 0L else price,
            originalPrice = if (!isFree && price > 0) (price * 1.6).toLong() else null,
            discountPercent = if (!isFree && price > 0) 38 else null,
            isFree = isFree || price == 0L,
            status = status,
            primaryImageResName = resName,
            primaryImageUri = imageUri,
            galleryImagesCsv = resName,
            createdAt = now,
            timeAgoLabel = "Vừa đăng"
        )
        database.catalogDao().insertListing(entity)

        database.engagementDao().insertNotification(
            NotificationEntity(
                id = "noti_post_${now}",
                userId = sellerId,
                category = "LISTING",
                type = if (status == "ACTIVE") "MODERATION_APPROVED" else "MODERATION_REVISION",
                tagLabel = if (status == "ACTIVE") "Đã lên sàn" else "Đang kiểm duyệt",
                title = if (status == "ACTIVE") "Tin đăng đã lên sàn Campus" else "Tin đăng đang chờ duyệt",
                body = "Tin \"${entity.title}\" của bạn đã được ghi nhận vào hệ thống UniTrade.",
                refType = "LISTING",
                refId = entity.id,
                extraMeta = if (status == "ACTIVE") "Đang mở bán" else "Chờ duyệt",
                isRead = false,
                timeBucket = "HÔM NAY",
                timeLabel = "Vừa xong"
            )
        )
        entity
    }

    suspend fun getMyListings(context: Context, statusTab: String? = null, searchQuery: String = ""): List<ListingEntity> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            val all = database.catalogDao().getListingsBySeller(userId)
            val normQ = normalize(searchQuery)
            all.filter { item ->
                val matchesStatus = statusTab.isNullOrBlank() || statusTab == "ALL" || item.status == statusTab
                val matchesQuery = normQ.isEmpty() || item.normalizedTitle.contains(normQ)
                matchesStatus && matchesQuery
            }
        }

    suspend fun updateListing(
        context: Context,
        listingId: String,
        title: String,
        categoryId: String,
        condition: String,
        price: Long,
        description: String,
        meetingSpotsCsv: String,
        availableTimesCsv: String,
        asDraft: Boolean
    ): ListingEntity? = withContext(Dispatchers.IO) {
        val database = db(context)
        val existing = database.catalogDao().getListingById(listingId) ?: return@withContext null
        val updated = existing.copy(
            title = title.trim(),
            normalizedTitle = normalize(title),
            categoryId = categoryId,
            condition = condition,
            price = price,
            isFree = price == 0L,
            description = description.trim(),
            meetingSpotsCsv = meetingSpotsCsv,
            availableTimesCsv = availableTimesCsv,
            status = if (asDraft) "DRAFT" else "ACTIVE",
            revisionNote = if (asDraft) existing.revisionNote else null,
            timeAgoLabel = "Vừa cập nhật"
        )
        database.catalogDao().updateListing(updated)
        updated
    }

    suspend fun markListingCompleted(
        context: Context,
        listingId: String,
        partnerId: String?,
        partnerName: String,
        soldOutsideApp: Boolean,
        isGiveAway: Boolean = false
    ): TransactionEntity? = withContext(Dispatchers.IO) {
        val database = db(context)
        val listing = database.catalogDao().getListingById(listingId) ?: return@withContext null
        val newStatus = if (isGiveAway || listing.isFree) "GIVEN" else "SOLD"
        database.catalogDao().updateListingStatus(listingId, newStatus, null)
        val tx = TransactionEntity(
            id = "tx_${System.currentTimeMillis()}",
            listingId = listingId,
            listingTitle = listing.title,
            priceText = if (listing.isFree || listing.price == 0L) "Miễn phí 0đ" else SecurityUtils.formatVndCompact(listing.price),
            priceAmount = listing.price,
            sellerId = listing.sellerId,
            buyerId = if (soldOutsideApp) null else partnerId,
            partnerName = partnerName,
            location = listing.hubName,
            soldOutsideApp = soldOutsideApp,
            completedAt = System.currentTimeMillis()
        )
        database.engagementDao().insertTransaction(tx)
        database.userDao().incrementTradedStats(listing.sellerId, 1.8)
        tx
    }

    suspend fun repostListing(context: Context, listingId: String) = withContext(Dispatchers.IO) {
        val database = db(context)
        database.catalogDao().updateListingStatus(listingId, "ACTIVE", null)
    }

    suspend fun deleteListing(context: Context, listingId: String) = withContext(Dispatchers.IO) {
        db(context).catalogDao().deleteListing(listingId)
    }

    suspend fun submitListingAppeal(context: Context, listingId: String, appealReason: String) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.engagementDao().insertSupportTicket(
                SupportTicketEntity(
                    id = "appeal_${System.currentTimeMillis()}",
                    userId = SessionManager.getCurrentUserId(context),
                    type = "LISTING_APPEAL",
                    refId = listingId,
                    message = appealReason.trim()
                )
            )
            database.catalogDao().updateListingStatus(listingId, "PENDING", "Đang xem xét khiếu nại: $appealReason")
        }

    // ==================== COMBOS ====================

    suspend fun submitComboDraft(context: Context, draft: ComboDraftInput, asDraft: Boolean = false): ListingEntity =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val user = database.userDao().getUserById(SessionManager.getCurrentUserId(context))
            val sellerId = user?.id ?: DatabaseSeeder.DEFAULT_USER_ID
            val now = System.currentTimeMillis()
            val id = draft.id ?: "combo_${now}"
            val retail = if (draft.estimatedRetailPrice > draft.comboPrice) draft.estimatedRetailPrice else (draft.comboPrice * 1.4).toLong()
            val discount = if (retail > 0) (((retail - draft.comboPrice) * 100) / retail).toInt().coerceIn(5, 90) else 30
            val firstImage = draft.items.firstOrNull()?.imageResName ?: "img_combo_preview_hero"
            val status = if (asDraft) "DRAFT" else "PENDING"

            val entity = ListingEntity(
                id = id,
                sellerId = sellerId,
                categoryId = draft.categoryId,
                campusId = user?.campusId ?: "campus_ktx",
                hubName = draft.meetingSpots.firstOrNull() ?: "Sảnh KTX Khu A",
                listingType = "COMBO",
                title = draft.title.trim().ifBlank { "Combo ${draft.items.size} món sinh viên" },
                normalizedTitle = normalize(draft.title.ifBlank { "Combo sinh viên" }),
                description = draft.description.trim().ifBlank { "Trọn bộ ${draft.items.size} món tiết kiệm cho sinh viên." },
                condition = "Tốt",
                price = draft.comboPrice,
                originalPrice = retail,
                discountPercent = discount,
                isFree = false,
                status = status,
                meetingSpotsCsv = draft.meetingSpots.joinToString(","),
                primaryImageResName = firstImage,
                galleryImagesCsv = draft.items.joinToString(",") { it.imageResName },
                createdAt = now,
                timeAgoLabel = "Vừa tạo"
            )
            database.catalogDao().insertListing(entity)
            database.catalogDao().deleteComboItems(id)
            val boundItems = draft.items.mapIndexed { idx, item ->
                item.copy(id = 0, comboListingId = id, sortOrder = idx)
            }
            database.catalogDao().insertComboItems(boundItems)

            if (!asDraft) {
                database.engagementDao().insertNotification(
                    NotificationEntity(
                        id = "noti_combo_${now}",
                        userId = sellerId,
                        category = "LISTING",
                        type = "MODERATION_REVISION",
                        tagLabel = "Combo chờ duyệt",
                        title = "Đã gửi combo \"${entity.title}\"",
                        body = "Combo gồm ${boundItems.size} món đang chờ BQT kiểm duyệt trước khi hiển thị.",
                        refType = "LISTING",
                        refId = id,
                        isRead = false,
                        timeBucket = "HÔM NAY",
                        timeLabel = "Vừa xong"
                    )
                )
            }
            entity
        }

    suspend fun getMyCombos(context: Context): List<Pair<ListingEntity, List<ComboItemEntity>>> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            val combos = database.catalogDao().getListingsBySellerAndType(userId, "COMBO")
            combos.map { it to database.catalogDao().getComboItems(it.id) }
        }

    suspend fun getComboItems(context: Context, comboId: String): List<ComboItemEntity> =
        withContext(Dispatchers.IO) {
            db(context).catalogDao().getComboItems(comboId)
        }

    suspend fun relistCombo(context: Context, originalComboId: String): ListingEntity? =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val orig = database.catalogDao().getListingById(originalComboId) ?: return@withContext null
            val items = database.catalogDao().getComboItems(originalComboId)
            val now = System.currentTimeMillis()
            val copy = orig.copy(
                id = "combo_re_${now}",
                status = "ACTIVE",
                viewCount = 0,
                saveCount = 0,
                revisionNote = null,
                createdAt = now,
                timeAgoLabel = "Vừa đăng lại"
            )
            database.catalogDao().insertListing(copy)
            database.catalogDao().insertComboItems(items.mapIndexed { i, it ->
                it.copy(id = 0, comboListingId = copy.id, sortOrder = i)
            })
            copy
        }

    // ==================== PRICE TRACKING ====================

    suspend fun startPriceTracking(
        context: Context,
        listingId: String,
        notifyPriceDrop: Boolean,
        notifyBelowPrice: Boolean,
        targetPrice: Long,
        notifyCheaperSimilar: Boolean,
        durationDays: Int
    ): Int = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        val now = System.currentTimeMillis()
        database.catalogDao().cancelPriceTracking(userId, listingId)
        database.catalogDao().upsertPriceTracking(
            PriceTrackingEntity(
                id = "trk_${now}",
                userId = userId,
                listingId = listingId,
                notifyPriceDrop = notifyPriceDrop,
                notifyBelowPrice = notifyBelowPrice,
                targetPrice = targetPrice,
                notifyCheaperSimilar = notifyCheaperSimilar,
                durationDays = durationDays,
                status = "ACTIVE",
                createdAt = now,
                expiresAt = now + durationDays.toLong() * 86_400_000L
            )
        )
        database.catalogDao().countActiveTrackings(userId)
    }

    suspend fun getActiveTrackingCount(context: Context): Int = withContext(Dispatchers.IO) {
        db(context).catalogDao().countActiveTrackings(SessionManager.getCurrentUserId(context))
    }

    suspend fun getActiveTrackingForListing(context: Context, listingId: String): PriceTrackingEntity? =
        withContext(Dispatchers.IO) {
            db(context).catalogDao().getActiveTracking(SessionManager.getCurrentUserId(context), listingId)
        }
}
