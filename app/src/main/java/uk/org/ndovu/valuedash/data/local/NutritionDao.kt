package uk.org.ndovu.valuedash.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface NutritionDao {
    @Query("SELECT * FROM nutritional_items WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): NutritionalItem?

    @Query("SELECT * FROM nutritional_items WHERE name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    suspend fun searchByNameOrCategory(query: String): List<NutritionalItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<NutritionalItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(item: NutritionalItem)

    @Query("SELECT COUNT(*) FROM nutritional_items")
    suspend fun getCount(): Int
}
