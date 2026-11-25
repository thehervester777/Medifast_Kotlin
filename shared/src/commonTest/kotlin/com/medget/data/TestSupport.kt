package com.medget.data

import com.medget.KeyValueStore
import com.medget.data.api.FakeMedgetApi

/** In-memory storage so each test starts clean. */
class MemoryStore : KeyValueStore {
    val values = mutableMapOf<String, String>()
    override fun get(key: String): String? = values[key]
    override fun put(key: String, value: String) {
        values[key] = value
    }
    override fun remove(key: String) {
        values.remove(key)
    }
}

/** A fixed moment so date-based rules (New Products, order progress) are deterministic. */
const val NOW = 1_800_000_000_000L

const val DEMO_PHONE = "01919795774"

/** A valid number with no account behind it. */
const val UNKNOWN_PHONE = "01899999999"

/** The demo backend with no network delay and a clock the test controls. */
class TestBackend(val store: MemoryStore = MemoryStore()) {
    var now = NOW
    var token: String? = null
    val api = FakeMedgetApi(store, { token }, simulateLatency = false, clock = { now })
}
