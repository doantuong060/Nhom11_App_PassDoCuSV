package vn.edu.ute.apppasscsinhvin_nhom11.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CampusEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CampusHubEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CategoryEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ComboItemEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.FavoriteEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.PriceTrackingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SavedSellerEntity

@Dao
interface CatalogDao {

    // Campuses & Hubs & Categories
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampuses(campuses: List<CampusEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHubs(hubs: List<CampusHubEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Query("SELECT * FROM campuses ORDER BY sortOrder ASC")
    suspend fun getAllCampuses(): List<CampusEntity>

    @Query("SELECT * FROM campus_hubs WHERE campusId = :campusId ORDER BY sortOrder ASC")
    suspend fun getHubsByCampus(campusId: String): List<CampusHubEntity>

    @Query("SELECT * FROM campus_hubs ORDER BY sortOrder ASC")
    suspend fun getAllHubs(): List<CampusHubEntity>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    suspend fun getAllCategories(): List<CategoryEntity>

    // Listings (Single + Combo)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: ListingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListings(listings: List<ListingEntity>)

    @Update
    suspend fun updateListing(listing: ListingEntity)

    @Query("SELECT * FROM listings WHERE status = 'ACTIVE' ORDER BY createdAt DESC")
    suspend fun getAllActiveListings(): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE status = 'ACTIVE' AND listingType = :listingType ORDER BY createdAt DESC")
    suspend fun getActiveListingsByType(listingType: String): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE id = :id LIMIT 1")
    suspend fun getListingById(id: String): ListingEntity?

    @Query("SELECT * FROM listings WHERE LOWER(title) = LOWER(:title) ORDER BY createdAt DESC LIMIT 1")
    suspend fun getListingByTitle(title: String): ListingEntity?

    @Query("SELECT * FROM listings WHERE sellerId = :sellerId ORDER BY createdAt DESC")
    suspend fun getListingsBySeller(sellerId: String): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE sellerId = :sellerId AND listingType = :type ORDER BY createdAt DESC")
    suspend fun getListingsBySellerAndType(sellerId: String, type: String): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE sellerId = :sellerId AND status = :status ORDER BY createdAt DESC")
    suspend fun getListingsBySellerAndStatus(sellerId: String, status: String): List<ListingEntity>

    @Query("SELECT COUNT(*) FROM listings WHERE sellerId = :sellerId AND status = 'ACTIVE'")
    suspend fun countActiveListingsBySeller(sellerId: String): Int

    @Query("SELECT COUNT(*) FROM listings WHERE sellerId = :sellerId AND listingType = 'COMBO'")
    suspend fun countCombosBySeller(sellerId: String): Int

    @Query("SELECT * FROM listings WHERE listingType = 'COMBO' AND (status = 'PENDING' OR aiFlagged = 1) ORDER BY createdAt DESC")
    suspend fun getPendingOrFlaggedCombos(): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE status = :status ORDER BY createdAt DESC")
    suspend fun getListingsByStatus(status: String): List<ListingEntity>

    @Query("SELECT COUNT(*) FROM listings WHERE status = :status")
    suspend fun countListingsByStatus(status: String): Int

    @Query("UPDATE listings SET status = :status, revisionNote = :revisionNote WHERE id = :listingId")
    suspend fun updateListingStatus(listingId: String, status: String, revisionNote: String?)

    @Query("UPDATE listings SET status = :status, aiFlagged = :aiFlagged, aiFlagReason = CASE WHEN :aiFlagged = 0 THEN NULL ELSE aiFlagReason END, revisionNote = :revisionNote WHERE id = :listingId")
    suspend fun updateListingModeration(listingId: String, status: String, aiFlagged: Boolean, revisionNote: String?)

    @Query("SELECT * FROM listings WHERE listingType = 'SINGLE' AND status = :status ORDER BY createdAt DESC")
    suspend fun getSingleListingsByStatus(status: String): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE listingType = 'SINGLE' AND aiFlagged = 1 AND status IN ('PENDING', 'REVISION') ORDER BY createdAt DESC")
    suspend fun getAiFlaggedSingleListings(): List<ListingEntity>

    @Query("SELECT COUNT(*) FROM listings WHERE listingType = 'SINGLE' AND status = :status")
    suspend fun countSingleListingsByStatus(status: String): Int

    @Query("SELECT COUNT(*) FROM listings WHERE listingType = 'SINGLE' AND aiFlagged = 1 AND status IN ('PENDING', 'REVISION')")
    suspend fun countAiFlaggedSingleListings(): Int

    @Query("SELECT COUNT(*) FROM listings WHERE listingType = 'COMBO' AND (status = 'PENDING' OR aiFlagged = 1)")
    suspend fun countPendingCombos(): Int

    @Query("SELECT COUNT(*) FROM listings")
    suspend fun countAllListings(): Int

    @Query("SELECT createdAt FROM listings")
    suspend fun getAllListingTimestamps(): List<Long>

    @Query("SELECT * FROM listings WHERE aiFlagged = 1 OR status = 'PENDING' ORDER BY aiFlagged DESC, createdAt DESC LIMIT 6")
    suspend fun getTopModerationCandidates(): List<ListingEntity>

    @Query("UPDATE listings SET viewCount = viewCount + 1 WHERE id = :listingId")
    suspend fun incrementViewCount(listingId: String)

    @Query("UPDATE listings SET saveCount = MAX(0, saveCount + :delta) WHERE id = :listingId")
    suspend fun adjustSaveCount(listingId: String, delta: Int)

    @Query("DELETE FROM listings WHERE id = :listingId")
    suspend fun deleteListing(listingId: String)

    // Combo Items
    @Query("SELECT * FROM combo_items WHERE comboListingId = :comboId ORDER BY sortOrder ASC")
    suspend fun getComboItems(comboId: String): List<ComboItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComboItems(items: List<ComboItemEntity>)

    @Query("DELETE FROM combo_items WHERE comboListingId = :comboId")
    suspend fun deleteComboItems(comboId: String)

    // Favorites
    @Query("SELECT listingId FROM favorites WHERE userId = :userId")
    suspend fun getFavoriteListingIds(userId: String): List<String>

    @Query(
        """
        SELECT l.* FROM listings l
        INNER JOIN favorites f ON l.id = f.listingId
        WHERE f.userId = :userId
        ORDER BY f.createdAt DESC
        """
    )
    suspend fun getFavoriteListings(userId: String): List<ListingEntity>

    @Query("SELECT COUNT(*) FROM favorites WHERE userId = :userId")
    suspend fun countFavorites(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorites(favorites: List<FavoriteEntity>)

    @Query("DELETE FROM favorites WHERE userId = :userId AND listingId = :listingId")
    suspend fun deleteFavorite(userId: String, listingId: String)

    // Saved Sellers
    @Query("SELECT COUNT(*) > 0 FROM saved_sellers WHERE userId = :userId AND sellerId = :sellerId")
    suspend fun isSellerSaved(userId: String, sellerId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedSeller(entry: SavedSellerEntity)

    @Query("DELETE FROM saved_sellers WHERE userId = :userId AND sellerId = :sellerId")
    suspend fun deleteSavedSeller(userId: String, sellerId: String)

    // Price Trackings
    @Query("SELECT * FROM price_trackings WHERE userId = :userId AND listingId = :listingId AND status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveTracking(userId: String, listingId: String): PriceTrackingEntity?

    @Query("SELECT COUNT(*) FROM price_trackings WHERE userId = :userId AND status = 'ACTIVE'")
    suspend fun countActiveTrackings(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPriceTracking(tracking: PriceTrackingEntity)

    @Query("UPDATE price_trackings SET status = 'CANCELLED' WHERE userId = :userId AND listingId = :listingId")
    suspend fun cancelPriceTracking(userId: String, listingId: String)

    @Query("SELECT * FROM listings ORDER BY createdAt DESC")
    suspend fun getAllListingsRaw(): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE id LIKE 'post_%' OR (id LIKE 'combo_%' AND id NOT IN ('combo_admin_1', 'combo_active_1', 'combo_rev_2', 'combo_sold_3')) ORDER BY createdAt DESC")
    suspend fun getUserCreatedListings(): List<ListingEntity>
}
