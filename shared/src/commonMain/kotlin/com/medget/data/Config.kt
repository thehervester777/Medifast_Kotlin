package com.medget.data

/** Deployment settings. */
object AppConfig {
    /**
     * Base URL of the distributor's REST API (see docs/API.md), e.g. "https://api.example.com/v1/".
     * Leave empty to run on the built-in demo backend with sample data.
     *
     * Android sets this at start-up from the build (`-PmedgetApiUrl=…`, see scripts/release.ps1), so
     * one codebase can be built against the offline demo or a live server such as the MediFast admin
     * panel's API (`http://<computer>:3000/api/v1/`).
     */
    var API_BASE_URL: String = ""

    /** How often the app checks for order-status changes while open. */
    const val ORDER_SYNC_SECONDS_DEMO = 15L
    const val ORDER_SYNC_SECONDS_LIVE = 60L
}