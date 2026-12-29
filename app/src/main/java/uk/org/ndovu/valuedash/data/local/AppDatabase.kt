package uk.org.ndovu.valuedash.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [NutritionalItem::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun nutritionDao(): NutritionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** v2 (Dec 2026): full EU nutrition label + Nutri-Score; existing rows keep their values. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE nutritional_items ADD COLUMN energyKjPer100g REAL")
                db.execSQL("ALTER TABLE nutritional_items ADD COLUMN saturatedFatPer100g REAL")
                db.execSQL("ALTER TABLE nutritional_items ADD COLUMN sugarsPer100g REAL")
                db.execSQL("ALTER TABLE nutritional_items ADD COLUMN fibrePer100g REAL")
                db.execSQL("ALTER TABLE nutritional_items ADD COLUMN saltPer100g REAL")
                db.execSQL("ALTER TABLE nutritional_items ADD COLUMN nutriscoreGrade TEXT")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "valuedash_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(DatabaseSeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseSeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedNutritionalDatabase(database.nutritionDao())
                    }
                }
            }
        }

        suspend fun seedNutritionalDatabase(dao: NutritionDao) {
            val seedStaples = listOf(
                NutritionalItem("5000128001234", "Eggs (Large, 10 Pack)", "FarmFresh", "Dairy & Eggs", 12.6, 0.7, 9.9, 143.0, 4.8),
                NutritionalItem("5000128001235", "Chicken Breast Fillets (1kg)", "Butcher's Choice", "Meat & Poultry", 31.0, 0.0, 3.6, 165.0, 4.9),
                NutritionalItem("5000128001236", "Rolled Oats (1kg)", "MorningField", "Grains & Cereals", 13.5, 60.0, 7.0, 389.0, 4.6),
                NutritionalItem("5000128001237", "Whole Milk (2L)", "DairyPure", "Dairy & Eggs", 3.4, 4.8, 3.7, 66.0, 3.5),
                NutritionalItem("5000128001238", "Lean Beef Mince 5% (500g)", "PrimeCut", "Meat & Poultry", 20.8, 0.0, 5.0, 131.0, 4.7),
                NutritionalItem("5000128001239", "Long Grain White Rice (1kg)", "GoldenGrain", "Grains & Cereals", 7.1, 79.0, 0.7, 360.0, 3.8),
                NutritionalItem("5000128001240", "Canned Black Beans (400g)", "SunHarvest", "Canned Goods", 8.9, 16.0, 0.5, 114.0, 4.3),
                NutritionalItem("5000128001241", "Tuna Chunks in Springwater (160g)", "OceanCatch", "Fish & Seafood", 25.0, 0.0, 0.8, 110.0, 4.7),
                NutritionalItem("5000128001242", "Whole Wheat Pasta (500g)", "BellaItalia", "Grains & Cereals", 13.0, 67.0, 2.0, 348.0, 4.2),
                NutritionalItem("5000128001243", "Natural Greek Yogurt 0% (500g)", "Olympus", "Dairy & Eggs", 10.3, 4.0, 0.2, 59.0, 4.5),
                NutritionalItem("5000128001244", "Peanut Butter Smooth (1kg)", "NuttyWorld", "Spreads & Condiments", 25.0, 12.0, 50.0, 590.0, 4.6),
                NutritionalItem("5000128001245", "Frozen Broccoli Florets (1kg)", "GreenValley", "Produce & Frozen", 3.0, 4.0, 0.5, 34.0, 4.1),
                NutritionalItem("5000128001246", "Canned Chopped Tomatoes (400g)", "SunHarvest", "Canned Goods", 1.2, 3.5, 0.1, 22.0, 3.2),
                NutritionalItem("5000128001247", "Bananas (Bunch, 1kg)", "Tropico", "Produce & Frozen", 1.1, 23.0, 0.3, 89.0, 3.6),
                NutritionalItem("5000128001248", "Extra Virgin Olive Oil (1L)", "Mediterraneo", "Oils & Sauces", 0.0, 0.0, 91.0, 824.0, 3.9),
                NutritionalItem("5000128001249", "Cheddar Cheese Block (400g)", "ValleyFarm", "Dairy & Eggs", 25.0, 0.1, 34.0, 416.0, 4.4),
                NutritionalItem("5000128001250", "Firm Tofu (400g)", "SoyaHealth", "Vegetarian & Vegan", 14.0, 2.0, 8.0, 137.0, 4.5)
            )
            dao.insertAll(seedStaples)
        }
    }
}
