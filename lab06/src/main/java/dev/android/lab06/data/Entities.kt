package dev.android.lab06.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_list", indices = [Index("pageOffset")])
data class PokemonListEntity(@PrimaryKey val name: String, val url: String, val pageOffset: Int)

@Entity(tableName = "pokemon_details")
data class PokemonDetailEntity(@PrimaryKey val id: Int, val name: String, val spriteUrl: String,
    val types: String, val statsJson: String, val height: Int, val weight: Int, val cachedAt: Long)

@Entity(tableName = "favorites")
data class FavoriteEntity(@PrimaryKey val pokemonId: Int, val name: String, val spriteUrl: String,
    val addedAt: Long = System.currentTimeMillis())
