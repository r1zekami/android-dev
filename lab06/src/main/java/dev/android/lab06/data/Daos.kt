package dev.android.lab06.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao abstract class PokemonListDao {
    @Query("SELECT * FROM pokemon_list WHERE pageOffset = :offset ORDER BY rowid")
    abstract fun observePage(offset: Int): Flow<List<PokemonListEntity>>
    @Query("SELECT * FROM pokemon_list WHERE pageOffset = :offset ORDER BY rowid")
    abstract suspend fun getPage(offset: Int): List<PokemonListEntity>
    @Query("SELECT EXISTS(SELECT 1 FROM pokemon_list WHERE pageOffset = :offset)")
    abstract suspend fun hasPage(offset: Int): Boolean
    @Insert(onConflict = OnConflictStrategy.REPLACE) abstract suspend fun insert(items: List<PokemonListEntity>)
    @Query("DELETE FROM pokemon_list WHERE pageOffset = :offset") abstract suspend fun deletePage(offset: Int)
    @Transaction open suspend fun replacePage(offset: Int, items: List<PokemonListEntity>) { deletePage(offset); insert(items) }
}
@Dao interface PokemonDetailDao {
    @Query("SELECT * FROM pokemon_details WHERE id = :id") suspend fun getById(id: Int): PokemonDetailEntity?
    @Query("SELECT * FROM pokemon_details WHERE name = :name LIMIT 1") suspend fun getByName(name: String): PokemonDetailEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(item: PokemonDetailEntity)
}
@Dao interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC") fun observeAll(): Flow<List<FavoriteEntity>>
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE pokemonId = :id)") fun isFavorite(id: Int): Flow<Boolean>
    @Query("SELECT * FROM favorites WHERE pokemonId = :id") suspend fun getById(id: Int): FavoriteEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(item: FavoriteEntity)
    @Query("DELETE FROM favorites WHERE pokemonId = :id") suspend fun delete(id: Int)
}
