package dev.android.lab06

import android.widget.FrameLayout
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import coil.Coil
import coil.ImageLoader
import coil.request.CachePolicy
import coil.request.ErrorResult
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.runBlocking
import okhttp3.Call
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.android.lab06.ui.PokemonAdapter
import dev.android.lab06.ui.PokemonRow
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.ServerSocket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class FavoriteImageTest {
    @Test fun missingFavoriteSpriteDoesNotConnectToNetwork() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val connections = AtomicInteger()
        val requestSeen = AtomicReference<ImageRequest>()
        var completed = CountDownLatch(1)
        val port = ServerSocket(0).use { it.localPort }
        val url = "https://sprite-cache-miss.invalid:$port/sprite.png"
        val client = OkHttpClient.Builder()
            .dns(object : okhttp3.Dns {
                override fun lookup(hostname: String): List<InetAddress> = listOf(InetAddress.getLoopbackAddress())
            })
            .connectTimeout(500, TimeUnit.MILLISECONDS)
            .readTimeout(1, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .eventListener(object : okhttp3.EventListener() {
                override fun connectStart(call: Call, address: InetSocketAddress, proxy: Proxy) {
                    connections.incrementAndGet()
                }
            })
            .build()
        val loader = ImageLoader.Builder(context)
            .okHttpClient(client)
            .memoryCachePolicy(CachePolicy.DISABLED)
            .diskCachePolicy(CachePolicy.DISABLED)
            .eventListener(object : coil.EventListener {
                override fun onStart(request: ImageRequest) { requestSeen.set(request) }
                override fun onError(request: ImageRequest, result: ErrorResult) { completed.countDown() }
                override fun onSuccess(request: ImageRequest, result: SuccessResult) { completed.countDown() }
            })
            .build()
        try {
            runBlocking {
                loader.execute(ImageRequest.Builder(context).data(url).size(64)
                    .networkCachePolicy(CachePolicy.ENABLED).build())
            }
            assertTrue("The control request must attempt a loopback connection", connections.get() > 0)
            connections.set(0)
            completed = CountDownLatch(1)
            Coil.setImageLoader(loader)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                scenario.onActivity { activity ->
                    val root = FrameLayout(activity)
                    activity.setContentView(root)
                    val adapter = PokemonAdapter(onClick = {}, onRemove = {})
                    adapter.submitList(listOf(PokemonRow("test-pokemon", "Test Pokemon", url)))
                    val holder = adapter.onCreateViewHolder(root, 0)
                    root.addView(holder.itemView)
                    adapter.onBindViewHolder(holder, 0)
                }
                assertTrue("The uncached favorite image request must complete", completed.await(10, TimeUnit.SECONDS))
                assertEquals(CachePolicy.DISABLED, requestSeen.get().networkCachePolicy)
                assertEquals("An uncached favorite must not attempt a connection", 0, connections.get())
            }
        } finally {
            Coil.reset()
            loader.shutdown()
        }
    }
}
