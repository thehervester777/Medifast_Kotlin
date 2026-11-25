package com.medget.data

/** Deployment settings. */
object AppConfig {
    /**
     * Base URL of the distributor's REST API (see docs/API.md), e.g. "https://api.example.com/v1/".
     * Leave empty to run on the built-in demo backend with sample data.
     */
    const val API_BASE_URL: String = ""

    /** How often the app checks for order-status changes while open. */
    const val ORDER_SYNC_SECONDS_DEMO = 15L
    const val ORDER_SYNC_SECONDS_LIVE = 60L
}
