package com.medget.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.medget.Connectivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Ready<T>(val value: T) : Load<T>
    data class Failed(val error: Throwable) : Load<Nothing>
}

/** A server result kept for instant display, and when it was fetched. */
class Cached(val value: Any?, val at: Long = nowMillis())

/** Cached data younger than this is shown without asking the server again (e.g. on going back). */
private const val FRESH_MS = 30_000L

/** One screen's server data: loading, ready or failed, with retry and quiet refresh. */
@Stable
class Resource<T>(
    private val scope: CoroutineScope,
    private val cache: MutableMap<String, Cached>,
    private val cacheKey: String?,
    private val loader: suspend () -> T,
) {
    private val cached = cacheKey?.let { cache[it] }

    @Suppress("UNCHECKED_CAST")
    var state: Load<T> by mutableStateOf(cached?.let { Load.Ready(it.value as T) } ?: Load.Loading)
        private set

    /** The cached data is recent enough that opening the screen needs no refresh. */
    val fresh: Boolean = cached != null && nowMillis() - cached.at < FRESH_MS

    private var job: Job? = null

    val value: T? get() = (state as? Load.Ready<T>)?.value

    /** Loads again. A quiet reload keeps showing current data and ignores failures. */
    fun reload(quiet: Boolean = false) {
        job?.cancel()
        val keep = quiet && state is Load.Ready
        if (!keep) state = Load.Loading
        job = scope.launch {
            try {
                val result = loader()
                cacheKey?.let { cache[it] = Cached(result) }
                // Unchanged data leaves the screen untouched (no recomposition).
                val next = Load.Ready(result)
                if (next != state) state = next
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                if (!keep) state = Load.Failed(e)
            }
        }
    }

    fun update(transform: (T) -> T) {
        val current = value ?: return
        val next = transform(current)
        cacheKey?.let { cache[it] = Cached(next) }
        state = Load.Ready(next)
    }
}

/**
 * Loads [loader] for the given [keys]. Cached results (by [cacheKey]) appear immediately and are
 * refreshed quietly unless they are only seconds old; failures retry automatically when the
 * connection comes back; a change of [refreshKey] reloads quietly. [alwaysFresh] reloads on every open
 * even when the cached copy is recent, and [pollMs] reloads quietly on that interval while the screen is
 * showing (orders and notifications, whose status moves on while you look at them).
 */
@Composable
fun <T> rememberResource(
    vararg keys: Any?,
    cacheKey: String? = null,
    refreshKey: Any? = null,
    pollMs: Long = 0L,
    alwaysFresh: Boolean = false,
    loader: suspend () -> T,
): Resource<T> {
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    val resource = remember(*keys) { Resource(scope, store.cache, cacheKey, loader) }
    LaunchedEffect(resource) { if (alwaysFresh || !resource.fresh) resource.reload(quiet = true) }
    if (pollMs > 0) {
        LaunchedEffect(resource) {
            while (true) {
                kotlinx.coroutines.delay(pollMs)
                if (Connectivity.online.value) resource.reload(quiet = true)
            }
        }
    }
    var firstRefresh by remember(resource) { mutableStateOf(true) }
    LaunchedEffect(resource, refreshKey) {
        if (firstRefresh) firstRefresh = false else resource.reload(quiet = true)
    }
    val online by Connectivity.online.collectAsState()
    LaunchedEffect(resource, online) {
        if (online && resource.state is Load.Failed) resource.reload()
    }
    return resource
}
