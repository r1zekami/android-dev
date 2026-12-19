package dev.android.lab06.data

import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import androidx.room.withTransaction
import java.util.Locale

data class DetailResult(val pokemon: PokemonDetailEntity, val fromCache: Boolean)
class PokemonRepository(private val db: AppDatabase, private val api: PokemonApi = NetworkClient.api) {
    private val gson = Gson()
    fun observePage(offset: Int) = db.listDao().observePage(offset)
    suspend fun getListPage(offset: Int, refresh: Boolean = false): List<PokemonListEntity> {
        if (!refresh && db.listDao().hasPage(offset)) return db.listDao().getPage(offset)
        val page = api.getPage(offset = offset)
        val items = page.results.map { PokemonListEntity(it.name, it.url, offset) }
        db.listDao().replacePage(offset, items)
        return items
    }
    suspend fun cachedPage(offset: Int) = db.listDao().getPage(offset)
    suspend fun getDetail(idOrName: String): DetailResult {
        val key = idOrName.trim().lowercase(Locale.ROOT)
        try {
            val dto = api.getDetail(key)
            val entity = PokemonDetailEntity(dto.id, dto.name, dto.sprites.frontDefault.orEmpty(),
                dto.types.joinToString(", ") { it.type.name }, gson.toJson(dto.stats), dto.height, dto.weight, System.currentTimeMillis())
            db.detailDao().insert(entity)
            return DetailResult(entity, false)
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            val cached = key.toIntOrNull()?.let { db.detailDao().getById(it) } ?: db.detailDao().getByName(key)
            return cached?.let { DetailResult(it, true) } ?: throw e
        }
    }
    suspend fun favorite(id: Int) = db.favoriteDao().getById(id)
    fun isFavorite(id: Int) = db.favoriteDao().isFavorite(id)
    fun observeFavorites() = db.favoriteDao().observeAll()
    suspend fun toggleFavorite(pokemon: PokemonDetailEntity) {
        db.withTransaction {
            if (db.favoriteDao().getById(pokemon.id) != null) db.favoriteDao().delete(pokemon.id)
            else db.favoriteDao().insert(FavoriteEntity(pokemon.id, pokemon.name, pokemon.spriteUrl))
        }
    }
    suspend fun removeFavorite(id: Int) = db.favoriteDao().delete(id)
}
