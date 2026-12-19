package dev.android.lab06.data

import android.content.Context
import androidx.room.*
@Database(entities = [PokemonListEntity::class, PokemonDetailEntity::class, FavoriteEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun listDao(): PokemonListDao
    abstract fun detailDao(): PokemonDetailDao
    abstract fun favoriteDao(): FavoriteDao
    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "pokedex.db")
                .build().also { instance = it }
        }
    }
}
