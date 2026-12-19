package dev.android.lab05.data
import retrofit2.http.GET
interface UserApi { @GET("users") suspend fun getUsers(): List<User> }
