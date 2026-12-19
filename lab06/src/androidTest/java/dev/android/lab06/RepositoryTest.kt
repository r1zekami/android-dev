package dev.android.lab06

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import dev.android.lab06.data.*
import java.io.IOException

class RepositoryTest {
    private class FakeApi : PokemonApi {
        var offline = false
        var pageCalls = 0
        override suspend fun getPage(limit: Int, offset: Int): PokemonPage {
            pageCalls++
            if (offline) throw IOException("offline")
            return PokemonPage(1, null, listOf(NamedResource("bulbasaur", "https://pokeapi.co/api/v2/pokemon/1/")))
        }
        override suspend fun getDetail(idOrName: String): PokemonDto {
            if (offline) throw IOException("offline")
            return PokemonDto(1, "bulbasaur", Sprites("https://example.com/1.png"), listOf(PokemonType(NamedResource("grass"))),
                listOf(PokemonStat(45, NamedResource("hp"))), 7, 69)
        }
    }
    @Test fun perPageCacheDetailsFallbackAndDurableFavorites() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "test-pokedex-${System.nanoTime()}.db"
        fun open() = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        var db = open()
        try {
            val api = FakeApi()
            var repo = PokemonRepository(db, api)
            repo.getListPage(0); repo.getListPage(0)
            assertEquals(1, api.pageCalls)
            val detail = repo.getDetail("bulbasaur")
            assertFalse(detail.fromCache)
            repo.toggleFavorite(detail.pokemon)
            repo.getListPage(0, refresh = true)
            assertEquals(1, repo.observeFavorites().first().size)
            db.close(); db = open(); repo = PokemonRepository(db, api)
            api.offline = true
            assertEquals("bulbasaur", repo.getListPage(0).single().name)
            assertTrue(repo.getDetail("1").fromCache)
            assertTrue(repo.getDetail("bulbasaur").fromCache)
            assertEquals("bulbasaur", repo.observeFavorites().first().single().name)
            assertTrue(repo.isFavorite(1).first())
            repo.toggleFavorite(detail.pokemon)
            assertTrue(repo.observeFavorites().first().isEmpty())
            try { repo.getDetail("never-cached"); fail("Missing cache must not pretend success") }
            catch (_: IOException) { /* Network failure without a cache remains an error. */ }
        } finally { db.close(); context.deleteDatabase(name) }
    }
}
