package dev.android.lab05

import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import dev.android.lab05.data.*
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun cleanup() { Dispatchers.resetMain() }
    @Test fun errorCanBeRetriedWithoutRecreatingViewModel() = runTest(dispatcher) {
        var calls = 0
        val api = object : UserApi {
            override suspend fun getUsers(): List<User> {
                calls++
                if (calls == 1) throw IOException("offline")
                return listOf(User(7, "Иван", "ivan@example.com", "+7 000"))
            }
        }
        val vm = UserViewModel(UserRepository(api))
        assertEquals(UserState.Loading, vm.state.value)
        advanceUntilIdle()
        assertTrue(vm.state.value is UserState.Error)
        vm.load(); advanceUntilIdle()
        assertEquals("Иван", (vm.state.value as UserState.Content).users.single().name)
        assertEquals(2, calls)
    }
    @Test fun retryCancelsPreviousRequest() = runTest(dispatcher) {
        var calls = 0
        val api = object : UserApi {
            override suspend fun getUsers(): List<User> {
                val request = ++calls
                if (request == 1) delay(10000)
                return listOf(User(request, "Запрос $request", "", ""))
            }
        }
        val vm = UserViewModel(UserRepository(api)); runCurrent()
        vm.load(); advanceUntilIdle()
        assertEquals(2, (vm.state.value as UserState.Content).users.single().id)
    }
}
