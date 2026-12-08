package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.BuildConfig

/** Pemilihan repository khusus build debug; demo hanya aktif bila flag build true. */
object AppRepositories {
    fun create(sessionManager: SessionManager): HewanRepository =
        if (BuildConfig.DEMO_MODE) {
            DemoHewanRepository()
        } else {
            ApiHewanRepository(BuildConfig.API_BASE_URL, sessionManager)
        }
}
