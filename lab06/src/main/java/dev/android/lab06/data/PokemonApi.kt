package dev.android.lab06.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

data class NamedResource(val name: String, val url: String = "")
data class PokemonPage(val count: Int, val next: String?, val results: List<NamedResource>)
data class Sprites(@SerializedName("front_default") val frontDefault: String?)
data class PokemonType(val type: NamedResource)
data class PokemonStat(@SerializedName("base_stat") val value: Int, val stat: NamedResource)
data class PokemonDto(val id: Int, val name: String, val sprites: Sprites, val types: List<PokemonType>,
    val stats: List<PokemonStat>, val height: Int, val weight: Int)
interface PokemonApi {
    @GET("pokemon") suspend fun getPage(@Query("limit") limit: Int = 20, @Query("offset") offset: Int): PokemonPage
    @GET("pokemon/{idOrName}/") suspend fun getDetail(@Path("idOrName") idOrName: String): PokemonDto
}
object NetworkClient {
    val api: PokemonApi by lazy {
        val client = OkHttpClient.Builder().connectTimeout(12, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS).build()
        Retrofit.Builder().baseUrl("https://pokeapi.co/api/v2/").client(client)
            .addConverterFactory(GsonConverterFactory.create()).build().create(PokemonApi::class.java)
    }
}
