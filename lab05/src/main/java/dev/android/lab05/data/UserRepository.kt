package dev.android.lab05.data
class UserRepository(private val api: UserApi = NetworkClient.api) {
    suspend fun getUsers(): List<User> = api.getUsers()
}
