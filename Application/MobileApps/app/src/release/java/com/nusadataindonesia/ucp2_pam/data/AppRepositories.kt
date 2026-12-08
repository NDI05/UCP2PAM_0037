package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.BuildConfig

/** Build release selalu memakai jalur REST; tidak ada fixture runtime. */
object AppRepositories {
    fun create(sessionManager: SessionManager): HewanRepository =
        ApiHewanRepository(BuildConfig.API_BASE_URL, sessionManager)
}
