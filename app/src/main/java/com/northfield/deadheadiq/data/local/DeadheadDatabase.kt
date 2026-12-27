package com.northfield.deadheadiq.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "load_quotes")
data class LoadQuoteEntity(
    @PrimaryKey val id: String,
    val origin: String,
    val destination: String,
    val brokerName: String,
    val loadedMiles: Double,
    val deadheadMiles: Double,
    val grossLinehaul: Double,
    val mpg: Double,
    val avgDieselPrice: Double,
    val fixedDailyOverhead: Double,
    val tripDays: Double,
    val factoringPct: Double,
    val lumperAndTolls: Double,
    val targetNetRpm: Double,
    val netProfit: Double,
    val effectiveAllInRpm: Double,
    val breakEvenCpm: Double,
    val profitGrade: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "ifta_fuel_stops")
data class IftaFuelStopEntity(
    @PrimaryKey val id: String,
    val quarterId: String,
    val stateCode: String,
    val milesDriven: Double,
    val fuelGallonsPurchased: Double,
    val pricePerGallon: Double,
    val stationName: String,
    val customTaxRatePerGallon: Double?,
    val loggedAtEpochMs: Long,
)

@Entity(tableName = "truck_profiles")
data class TruckProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val mpg: Double,
    val avgDieselPrice: Double,
    val fixedDailyOverhead: Double,
    val factoringPct: Double,
    val targetNetRpm: Double,
    val isDefault: Boolean,
    val updatedAtEpochMs: Long,
)

@Dao
interface DeadheadDao {
    @Query("SELECT * FROM load_quotes ORDER BY createdAtEpochMs DESC")
    fun observeLoadQuotes(): Flow<List<LoadQuoteEntity>>

    @Query("SELECT * FROM load_quotes ORDER BY createdAtEpochMs DESC")
    suspend fun getAllLoadQuotes(): List<LoadQuoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLoadQuote(entity: LoadQuoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLoadQuotes(entities: List<LoadQuoteEntity>)

    @Query("DELETE FROM load_quotes WHERE id = :id")
    suspend fun deleteLoadQuote(id: String)

    @Query("SELECT * FROM ifta_fuel_stops ORDER BY loggedAtEpochMs DESC")
    fun observeAllFuelStops(): Flow<List<IftaFuelStopEntity>>

    @Query("SELECT * FROM ifta_fuel_stops WHERE quarterId = :quarterId ORDER BY loggedAtEpochMs DESC")
    fun observeFuelStopsForQuarter(quarterId: String): Flow<List<IftaFuelStopEntity>>

    @Query("SELECT * FROM ifta_fuel_stops ORDER BY loggedAtEpochMs DESC")
    suspend fun getAllFuelStops(): List<IftaFuelStopEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFuelStop(entity: IftaFuelStopEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFuelStops(entities: List<IftaFuelStopEntity>)

    @Query("DELETE FROM ifta_fuel_stops WHERE id = :id")
    suspend fun deleteFuelStop(id: String)

    @Query("SELECT * FROM truck_profiles ORDER BY isDefault DESC, updatedAtEpochMs DESC")
    fun observeTruckProfiles(): Flow<List<TruckProfileEntity>>

    @Query("SELECT * FROM truck_profiles ORDER BY isDefault DESC, updatedAtEpochMs DESC")
    suspend fun getAllTruckProfiles(): List<TruckProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTruckProfile(entity: TruckProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTruckProfiles(entities: List<TruckProfileEntity>)

    @Query("DELETE FROM truck_profiles WHERE id = :id")
    suspend fun deleteTruckProfile(id: String)

    @Transaction
    suspend fun replaceBackupData(
        quotes: List<LoadQuoteEntity>,
        fuelStops: List<IftaFuelStopEntity>,
        profiles: List<TruckProfileEntity>,
    ) {
        if (quotes.isNotEmpty()) upsertLoadQuotes(quotes)
        if (fuelStops.isNotEmpty()) upsertFuelStops(fuelStops)
        if (profiles.isNotEmpty()) upsertTruckProfiles(profiles)
    }
}

@Database(
    entities = [
        LoadQuoteEntity::class,
        IftaFuelStopEntity::class,
        TruckProfileEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class DeadheadDatabase : RoomDatabase() {
    abstract fun deadheadDao(): DeadheadDao

    companion object {
        @Volatile
        private var instance: DeadheadDatabase? = null

        fun getInstance(context: Context): DeadheadDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeadheadDatabase::class.java,
                    "deadhead_iq.db",
                ).build().also { instance = it }
            }
        }
    }
}
