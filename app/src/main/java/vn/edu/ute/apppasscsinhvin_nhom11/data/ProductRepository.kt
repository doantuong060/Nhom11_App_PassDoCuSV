package vn.edu.ute.apppasscsinhvin_nhom11.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.AdminSystemPrefs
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
import vn.edu.ute.apppasscsinhvin_nhom11.data.remote.SqlServerSyncClient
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
    var comboPrice: Long = 0L,
    var estimatedRetailPrice: Long = 0L,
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

    fun getCategoryDisplayName(categoryId: String?): String = when (categoryId) {
        "books" -> "Sách & Giáo trình"
        "tools" -> "Dụng cụ học tập"
        "electronics" -> "Đồ điện tử"
        "dorm" -> "Đồ phòng trọ / KTX"
        "fashion" -> "Quần áo / Đồng phục"
        "vehicles" -> "Xe đạp / Phụ kiện"
        else -> "Tất cả danh mục"
    }

    private fun getCategorySearchKeywords(categoryId: String): String = when (categoryId) {
        "books" -> "books sach giao trinh tai lieu vo bai tap de thi"
        "tools" -> "tools dung cu hoc tap may tinh casio thuoc compa but"
        "electronics" -> "electronics do dien tu phu kien tai nghe sac den led"
        "dorm" -> "dorm do phong tro ktx gia dung sinh hoat noi com binh giu nhiet"
        "fashion" -> "fashion quan ao dong phuc ao khoac thoi trang"
        "vehicles" -> "vehicles xe dap phu kien phuong tien"
        else -> categoryId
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
            normQuery.split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        val filtered = source.filter { product ->
            val normTitle = normalize(product.title)
            val normLoc = normalize(product.location)
            val normCategory = getCategorySearchKeywords(product.categoryId)

            val matchesQuery = if (queryTokens.isEmpty()) {
                true
            } else {
                queryTokens.all { token -> normTitle.contains(token) || normLoc.contains(token) } ||
                        queryTokens.all { token -> normCategory.contains(token) }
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

    private val flaggedKeywords = listOf(
        "rep 1:1", "replica", "super fake", "fake", "nhái", "hàng lậu", "lậu",
        "đề thi", "phao thi", "tài liệu mật", "thuốc lá", "vape", "pod", "tinh dầu",
        "rượu", "bia", "netflix", "crack", "key lậu", "cá độ", "vay tiền", "cầm đồ"
    )

    fun getFlaggedKeywords(): List<String> = flaggedKeywords

    fun evaluateListingAiModeration(
        title: String,
        description: String,
        price: Long,
        checkKeywords: Boolean = true,
        checkPrice: Boolean = true
    ): Pair<Boolean, String?> {
        if (checkKeywords) {
            val combined = "${title.lowercase()} ${description.lowercase()}"
            val matchedKeyword = flaggedKeywords.firstOrNull { combined.contains(it) }
            if (matchedKeyword != null) {
                return true to "AI phát hiện từ khóa nhạy cảm ('$matchedKeyword') cần Admin xác minh."
            }
        }
        if (checkPrice && price in 1L..999L) {
            return true to "Giá bán bất thường (${SecurityUtils.formatVnd(price)}) có thể là tin câu tương tác."
        }
        if (title.trim().length < 5) {
            return true to "Tiêu đề quá ngắn, thiếu mô tả chi tiết cho người mua."
        }
        return false to null
    }

    data class ListingValidationResult(
        val isValid: Boolean,
        val titleError: String? = null,
        val priceError: String? = null,
        val descriptionError: String? = null,
        val parsedPrice: Long = 0L
    )

    fun validateListingInput(
        title: String,
        priceText: String,
        isFree: Boolean,
        description: String
    ): ListingValidationResult {
        val cleanTitle = title.trim()
        val titleError = when {
            cleanTitle.isEmpty() -> "Vui lòng nhập tên sản phẩm"
            cleanTitle.length < 5 -> "Tên sản phẩm phải từ 5 ký tự trở lên"
            cleanTitle.length > 100 -> "Tên sản phẩm không vượt quá 100 ký tự"
            cleanTitle.all { !it.isLetter() } -> "Tên sản phẩm phải chứa chữ cái mô tả"
            else -> null
        }

        val cleanPriceRaw = priceText.trim()
        var parsedPrice = 0L
        val priceError = if (isFree) {
            parsedPrice = 0L
            null
        } else {
            val digitsOnly = cleanPriceRaw.replace(".", "").replace(",", "").replace("đ", "", true).trim()
            val number = digitsOnly.toLongOrNull()
            when {
                cleanPriceRaw.isEmpty() -> "Vui lòng nhập giá bán hoặc bật Tặng 0đ"
                cleanPriceRaw.startsWith("-") || number == null -> "Giá bán phải là số nguyên dương hợp lệ"
                number == 0L -> "Nếu tặng miễn phí, hãy bật công tắc Tặng 0đ; nếu bán giá tối thiểu 1.000đ"
                number < 1000L -> "Giá bán tối thiểu là 1.000đ"
                number > 50_000_000L -> "Giá bán đồ cũ sinh viên không vượt quá 50.000.000đ"
                else -> {
                    parsedPrice = number
                    null
                }
            }
        }

        val cleanDesc = description.trim()
        val descriptionError = when {
            cleanDesc.isEmpty() -> "Vui lòng nhập mô tả tình trạng sản phẩm"
            cleanDesc.length < 15 -> "Mô tả chi tiết phải có ít nhất 15 ký tự"
            cleanDesc.length > 1000 -> "Mô tả không vượt quá 1000 ký tự"
            else -> null
        }

        return ListingValidationResult(
            isValid = titleError == null && priceError == null && descriptionError == null,
            titleError = titleError,
            priceError = priceError,
            descriptionError = descriptionError,
            parsedPrice = parsedPrice
        )
    }

    fun buildListingAiSummary(listing: ListingEntity): Pair<Boolean, String> {
        val evaluated = evaluateListingAiModeration(listing.title, listing.description, listing.price)
        return if (listing.aiFlagged || evaluated.first) {
            true to (evaluated.second ?: "Hệ thống AI gắn cờ kiểm tra thủ công trước khi hiển thị công khai.")
        } else {
            false to "AI kiểm tra tự động: Nội dung hợp lệ, không phát hiện từ khóa vi phạm hay giá bất thường."
        }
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
        val now = System.currentTimeMillis()
        val id = "post_${now}"
        val resName = DrawableResolver.resolveResourceName(context, imageResId)
        val aiCheck = evaluateListingAiModeration(
            title = title,
            description = description,
            price = price,
            checkKeywords = AdminSystemPrefs.isKeywordModerationEnabled(context),
            checkPrice = AdminSystemPrefs.isPriceAnomalyCheckEnabled(context)
        )
        val requirePreApproval = AdminSystemPrefs.isPreApprovalRequired(context)
        val status = if (requirePreApproval || aiCheck.first) "PENDING" else "ACTIVE"
        val aiFlagged = aiCheck.first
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
            aiFlagged = aiFlagged,
            aiFlagReason = aiCheck.second,
            primaryImageResName = resName,
            primaryImageUri = imageUri,
            galleryImagesCsv = imageUri?.takeIf { it.isNotBlank() } ?: resName,
            createdAt = now,
            timeAgoLabel = "Vừa đăng"
        )
        database.catalogDao().insertListing(entity)

        database.engagementDao().insertNotification(
            NotificationEntity(
                id = "noti_post_${now}",
                userId = sellerId,
                category = "LISTING",
                type = if (status == "ACTIVE") "MODERATION_APPROVED" else "MODERATION_PENDING",
                tagLabel = when {
                    status == "ACTIVE" -> "Đã lên sàn"
                    aiFlagged -> "AI cần kiểm tra"
                    else -> "Đang kiểm duyệt"
                },
                title = if (status == "ACTIVE") {
                    "Tin đăng \"${entity.title}\" đã lên sàn Campus!"
                } else {
                    "Đã gửi tin đăng tới Ban Quản trị"
                },
                body = when {
                    status == "ACTIVE" -> "Bài đăng của bạn hiện đã hiển thị công khai cho toàn bộ sinh viên Campus."
                    aiFlagged -> "Tin \"${entity.title}\" đang chờ Admin kiểm tra thêm: ${aiCheck.second ?: "cần rà soát nội dung"}."
                    else -> "Tin \"${entity.title}\" đã vào hàng đợi kiểm duyệt và sẽ lên sàn sau khi Admin phê duyệt."
                },
                refType = "LISTING",
                refId = entity.id,
                extraMeta = when {
                    status == "ACTIVE" -> "Đang mở bán"
                    aiFlagged -> "AI gắn cờ"
                    else -> "Chờ Admin duyệt"
                },
                isRead = false,
                timeBucket = "HÔM NAY",
                timeLabel = "Vừa xong"
            )
        )
        SqlServerSyncClient.syncSingleListing(context, entity, user)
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
        asDraft: Boolean,
        imageUri: String? = null
    ): ListingEntity? = withContext(Dispatchers.IO) {
        val database = db(context)
        val existing = database.catalogDao().getListingById(listingId) ?: return@withContext null
        val aiCheck = if (asDraft) {
            false to null
        } else {
            evaluateListingAiModeration(
                title = title,
                description = description,
                price = price,
                checkKeywords = AdminSystemPrefs.isKeywordModerationEnabled(context),
                checkPrice = AdminSystemPrefs.isPriceAnomalyCheckEnabled(context)
            )
        }
        val requirePreApproval = AdminSystemPrefs.isPreApprovalRequired(context)
        val newStatus = when {
            asDraft -> "DRAFT"
            requirePreApproval || aiCheck.first -> "PENDING"
            else -> "ACTIVE"
        }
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
            primaryImageUri = imageUri?.takeIf { it.isNotBlank() } ?: existing.primaryImageUri,
            galleryImagesCsv = if (!imageUri.isNullOrBlank() && existing.listingType != "COMBO") imageUri else existing.galleryImagesCsv,
            status = newStatus,
            aiFlagged = aiCheck.first,
            aiFlagReason = aiCheck.second,
            revisionNote = if (asDraft) existing.revisionNote else null,
            timeAgoLabel = if (asDraft) "Bản nháp đã lưu" else "Vừa gửi lại duyệt"
        )
        database.catalogDao().updateListing(updated)
        val seller = database.userDao().getUserById(updated.sellerId)
        if (updated.listingType == "COMBO") {
            val comboItems = database.catalogDao().getComboItems(updated.id)
            SqlServerSyncClient.syncComboListing(context, updated, comboItems, seller)
        } else {
            SqlServerSyncClient.syncSingleListing(context, updated, seller)
        }
        if (!asDraft) {
            val now = System.currentTimeMillis()
            database.engagementDao().insertNotification(
                NotificationEntity(
                    id = "noti_resubmit_${now}",
                    userId = updated.sellerId,
                    category = "LISTING",
                    type = "MODERATION_PENDING",
                    tagLabel = "Chờ duyệt lại",
                    title = "Đã gửi lại tin \"${updated.title}\" chờ Admin duyệt",
                    body = "Chỉnh sửa của bạn đã được gửi lại tới Ban Quản trị để xem xét đưa lên sàn.",
                    refType = "LISTING",
                    refId = updated.id,
                    extraMeta = "Chờ Admin duyệt",
                    isRead = false,
                    timeBucket = "HÔM NAY",
                    timeLabel = "Vừa xong"
                )
            )
        }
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
        SqlServerSyncClient.syncListingStatus(
            context = context,
            listingId = listingId,
            status = newStatus,
            note = "Giao dịch hoàn tất cùng $partnerName",
            listingTitle = listing.title,
            listingType = listing.listingType
        )
        tx
    }

    suspend fun repostListing(context: Context, listingId: String) = withContext(Dispatchers.IO) {
        val database = db(context)
        database.catalogDao().updateListingModeration(listingId, "PENDING", false, null)
        SqlServerSyncClient.syncListingStatus(context, listingId, "PENDING")
    }

    suspend fun deleteListing(context: Context, listingId: String) = withContext(Dispatchers.IO) {
        db(context).catalogDao().deleteListing(listingId)
        SqlServerSyncClient.deleteListing(context, listingId)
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
            val note = "Đang xem xét khiếu nại: $appealReason"
            database.catalogDao().updateListingStatus(listingId, "PENDING", note)
            SqlServerSyncClient.syncListingStatus(context, listingId, "PENDING", note)
        }

    fun isValidLifecycleStatus(status: String): Boolean {
        return status in setOf("ACTIVE", "SOLD", "HIDDEN")
    }
    fun getLifecycleStatusLabel(status: String): String = when (status) {
        "ACTIVE" -> "Đang bán"
        "SOLD" -> "Đã bán"
        "HIDDEN" -> "Đã ẩn"
        else -> status
    }
    suspend fun updateProductStatus(
        context: Context,
        listingId: String,
        newStatus: String
    ): Boolean = withContext(Dispatchers.IO) {
        if (!isValidLifecycleStatus(newStatus)) return@withContext false
        val database = db(context)
        val listing = database.catalogDao().getListingById(listingId) ?: return@withContext false
        val note = when (newStatus) {
            "ACTIVE" -> null
            "SOLD" -> "Người bán cập nhật trạng thái: Đã bán"
            "HIDDEN" -> "Người bán tạm ẩn sản phẩm"
            else -> null
        }
        database.catalogDao().updateListingStatus(listingId, newStatus, note)
        SqlServerSyncClient.syncListingStatus(
            context = context,
            listingId = listingId,
            status = newStatus,
            note = note,
            listingTitle = listing.title,
            listingType = listing.listingType
        )
        true
    }
    suspend fun syncLocalUserPostsToServer(context: Context) = withContext(Dispatchers.IO) {
        val database = db(context)
        val userPosts = database.catalogDao().getUserCreatedListings()
        if (userPosts.isEmpty()) return@withContext
        val batch = userPosts.map { entity ->
            val items = if (entity.listingType == "COMBO") {
                database.catalogDao().getComboItems(entity.id)
            } else {
                emptyList()
            }
            val seller = database.userDao().getUserById(entity.sellerId)
            Triple(entity, items, seller)
        }
        SqlServerSyncClient.syncBatchListings(context, batch)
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
            val firstImageUri = draft.items.firstOrNull { !it.imageUri.isNullOrBlank() }?.imageUri
                ?: draft.items.firstOrNull()?.imageUri
            val aiCheck = if (asDraft) {
                false to null
            } else {
                evaluateListingAiModeration(
                    title = draft.title,
                    description = draft.description,
                    price = draft.comboPrice,
                    checkKeywords = AdminSystemPrefs.isKeywordModerationEnabled(context),
                    checkPrice = AdminSystemPrefs.isPriceAnomalyCheckEnabled(context)
                )
            }
            val requirePreApproval = AdminSystemPrefs.isPreApprovalRequired(context)
            val status = when {
                asDraft -> "DRAFT"
                !aiCheck.first && !requirePreApproval -> "ACTIVE"
                else -> "PENDING"
            }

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
                aiFlagged = aiCheck.first,
                aiFlagReason = aiCheck.second,
                meetingSpotsCsv = draft.meetingSpots.joinToString(","),
                primaryImageResName = firstImage,
                primaryImageUri = firstImageUri,
                galleryImagesCsv = draft.items.joinToString(",") {
                    it.imageUri?.takeIf(String::isNotBlank) ?: it.imageResName
                },
                createdAt = now,
                timeAgoLabel = "Vừa tạo"
            )
            database.catalogDao().insertListing(entity)
            database.catalogDao().deleteComboItems(id)
            val boundItems = draft.items.mapIndexed { idx, item ->
                item.copy(id = 0, comboListingId = id, sortOrder = idx)
            }
            database.catalogDao().insertComboItems(boundItems)
            SqlServerSyncClient.syncComboListing(context, entity, boundItems, user)

            if (!asDraft) {
                database.engagementDao().insertNotification(
                    NotificationEntity(
                        id = "noti_combo_${now}",
                        userId = sellerId,
                        category = "LISTING",
                        type = if (status == "ACTIVE") "MODERATION_APPROVED" else "MODERATION_PENDING",
                        tagLabel = if (status == "ACTIVE") "Combo đã duyệt" else "Combo chờ duyệt",
                        title = if (status == "ACTIVE") {
                            "Combo \"${entity.title}\" đã được duyệt!"
                        } else {
                            "Đã gửi combo \"${entity.title}\""
                        },
                        body = if (status == "ACTIVE") {
                            "Combo gồm ${boundItems.size} món đã hợp lệ và hiển thị ngay trên sàn UniTrade."
                        } else {
                            "Combo gồm ${boundItems.size} món đang chờ BQT kiểm duyệt trước khi hiển thị."
                        },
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
            val origAi = evaluateListingAiModeration(orig.title, orig.description, orig.price)
            val copy = orig.copy(
                id = "combo_re_${now}",
                status = "PENDING",
                aiFlagged = origAi.first,
                aiFlagReason = origAi.second,
                viewCount = 0,
                saveCount = 0,
                revisionNote = null,
                createdAt = now,
                timeAgoLabel = "Vừa đăng lại"
            )
            database.catalogDao().insertListing(copy)
            val copiedItems = items.mapIndexed { i, it ->
                it.copy(id = 0, comboListingId = copy.id, sortOrder = i)
            }
            database.catalogDao().insertComboItems(copiedItems)
            val seller = database.userDao().getUserById(copy.sellerId)
            SqlServerSyncClient.syncComboListing(context, copy, copiedItems, seller)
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