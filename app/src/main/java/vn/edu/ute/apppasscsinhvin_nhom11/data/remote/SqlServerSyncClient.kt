package vn.edu.ute.apppasscsinhvin_nhom11.data.remote

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ComboItemEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Cầu nối HTTP REST gửi dữ liệu đăng bài, combo, cập nhật và kiểm duyệt
 * từ app Android sang AppPassDoCuSinhVien_API -> SQL Server (.\MSSQLSERVER02).
 */
object SqlServerSyncClient {

    private const val TAG = "SqlServerSync"
    private const val PREF_NAME = "unitrade_api_sync"
    private const val KEY_BASE_URL = "api_base_url"
    private const val DEFAULT_EMULATOR_URL = "http://10.0.2.2:5090"
    private const val DEFAULT_ADB_REVERSE_URL = "http://127.0.0.1:5090"

    @Volatile
    private var cachedWorkingUrl: String? = null

    fun getBaseUrl(context: Context): String {
        val saved = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BASE_URL, null)
            ?.trim()
            ?.trimEnd('/')
        return if (!saved.isNullOrBlank()) saved else (cachedWorkingUrl ?: DEFAULT_EMULATOR_URL)
    }

    private fun candidateBaseUrls(context: Context): List<String> {
        val saved = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BASE_URL, null)
            ?.trim()
            ?.trimEnd('/')
        return listOfNotNull(
            saved?.takeIf { it.isNotBlank() },
            cachedWorkingUrl,
            DEFAULT_ADB_REVERSE_URL,
            DEFAULT_EMULATOR_URL
        ).distinct()
    }

    fun setBaseUrl(context: Context, url: String) {
        val cleaned = url.trim().trimEnd('/')
        cachedWorkingUrl = cleaned.takeIf { it.isNotBlank() }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BASE_URL, cleaned)
            .apply()
    }

    suspend fun syncSingleListing(
        context: Context,
        entity: ListingEntity,
        seller: UserEntity?
    ): Boolean = withContext(Dispatchers.IO) {
        val body = buildListingJson(entity, emptyList(), seller)
        postWithFallback(context, "/api/TinDang/donle", "POST", body.toString())
    }

    suspend fun syncComboListing(
        context: Context,
        entity: ListingEntity,
        items: List<ComboItemEntity>,
        seller: UserEntity?
    ): Boolean = withContext(Dispatchers.IO) {
        val body = buildListingJson(entity, items, seller)
        postWithFallback(context, "/api/TinDang/combo", "POST", body.toString())
    }

    suspend fun syncListingStatus(
        context: Context,
        listingId: String,
        status: String,
        note: String? = null,
        byAdmin: Boolean = false,
        listingTitle: String? = null,
        listingType: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("status", status)
            if (!note.isNullOrBlank()) put("note", note) else put("note", JSONObject.NULL)
            put("byAdmin", byAdmin)
            if (!listingTitle.isNullOrBlank()) put("listingTitle", listingTitle)
            if (!listingType.isNullOrBlank()) put("listingType", listingType)
        }
        postWithFallback(context, "/api/TinDang/$listingId/trangthai", "PATCH", body.toString())
    }

    suspend fun deleteListing(
        context: Context,
        listingId: String
    ): Boolean = withContext(Dispatchers.IO) {
        postWithFallback(context, "/api/TinDang/$listingId", "DELETE", null)
    }

    suspend fun syncBatchListings(
        context: Context,
        items: List<Triple<ListingEntity, List<ComboItemEntity>, UserEntity?>>
    ): Boolean = withContext(Dispatchers.IO) {
        if (items.isEmpty()) return@withContext true
        val arr = JSONArray()
        items.forEach { (entity, comboItems, seller) ->
            arr.put(buildListingJson(entity, comboItems, seller).apply {
                put("writeNotification", false)
            })
        }
        postWithFallback(context, "/api/TinDang/batch", "POST", arr.toString())
    }

    private fun postWithFallback(context: Context, path: String, method: String, jsonBody: String?): Boolean {
        for (base in candidateBaseUrls(context)) {
            if (postJson("$base$path", method, jsonBody)) {
                cachedWorkingUrl = base
                return true
            }
        }
        return false
    }

    private fun buildListingJson(
        entity: ListingEntity,
        items: List<ComboItemEntity>,
        seller: UserEntity?
    ): JSONObject {
        val itemArray = JSONArray()
        items.forEach { it ->
            itemArray.put(JSONObject().apply {
                put("itemTitle", it.itemTitle)
                put("itemCondition", it.itemCondition)
                put("imageResName", it.imageResName)
                if (!it.imageUri.isNullOrBlank()) put("imageUri", it.imageUri) else put("imageUri", JSONObject.NULL)
                put("estimatedPrice", it.estimatedPrice)
                put("sortOrder", it.sortOrder)
            })
        }

        val sellerObj = seller?.let { u ->
            JSONObject().apply {
                put("id", u.id)
                put("email", u.email)
                put("fullName", u.fullName)
                put("nickname", u.nickname)
                put("studentId", u.studentId)
                put("university", u.university)
                put("campusId", u.campusId)
                put("faculty", u.faculty)
                put("batch", u.batch)
                put("bio", u.bio)
                put("preferredAddress", u.preferredAddress)
                put("phone", u.phone)
                put("avatarResName", u.avatarResName)
                if (!u.avatarUri.isNullOrBlank()) put("avatarUri", u.avatarUri) else put("avatarUri", JSONObject.NULL)
                put("verificationStatus", u.verificationStatus)
                put("isAdmin", u.isAdmin)
            }
        }

        return JSONObject().apply {
            put("id", entity.id)
            put("sellerId", entity.sellerId)
            if (sellerObj != null) put("seller", sellerObj)
            put("categoryId", entity.categoryId)
            put("campusId", entity.campusId)
            put("hubName", entity.hubName)
            put("listingType", entity.listingType)
            put("title", entity.title)
            put("normalizedTitle", entity.normalizedTitle)
            put("description", entity.description)
            put("condition", entity.condition)
            put("price", entity.price)
            if (entity.originalPrice != null) put("originalPrice", entity.originalPrice) else put("originalPrice", JSONObject.NULL)
            if (entity.discountPercent != null) put("discountPercent", entity.discountPercent) else put("discountPercent", JSONObject.NULL)
            put("isFree", entity.isFree)
            put("status", entity.status)
            if (!entity.revisionNote.isNullOrBlank()) put("revisionNote", entity.revisionNote) else put("revisionNote", JSONObject.NULL)
            put("aiFlagged", entity.aiFlagged)
            if (!entity.aiFlagReason.isNullOrBlank()) put("aiFlagReason", entity.aiFlagReason) else put("aiFlagReason", JSONObject.NULL)
            put("viewCount", entity.viewCount)
            put("saveCount", entity.saveCount)
            put("meetingSpotsCsv", entity.meetingSpotsCsv)
            put("availableTimesCsv", entity.availableTimesCsv)
            put("primaryImageResName", entity.primaryImageResName)
            if (!entity.primaryImageUri.isNullOrBlank()) put("primaryImageUri", entity.primaryImageUri) else put("primaryImageUri", JSONObject.NULL)
            put("galleryImagesCsv", entity.galleryImagesCsv)
            put("specsText", entity.specsText)
            put("createdAtMillis", entity.createdAt)
            put("timeAgoLabel", entity.timeAgoLabel)
            put("comboItems", itemArray)
            put("writeNotification", true)
        }
    }

    private fun postJson(endpoint: String, method: String, jsonBody: String?): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 5000
                readTimeout = 8000
                setRequestProperty("Accept", "application/json")
                if (jsonBody != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
            }
            if (jsonBody != null) {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(jsonBody)
                    writer.flush()
                }
            }
            val code = conn.responseCode
            val ok = code in 200..299
            Log.d(TAG, "$method $endpoint -> HTTP $code")
            ok
        } catch (ex: Exception) {
            Log.d(TAG, "Skip/offline API sync ($endpoint): ${ex.message}")
            false
        } finally {
            conn?.disconnect()
        }
    }
}
