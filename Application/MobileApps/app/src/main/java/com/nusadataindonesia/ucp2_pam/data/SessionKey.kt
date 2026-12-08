package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import java.util.Locale

/**
 * Identitas sesi yang dipakai sebagai kunci rekomposisi NavHost.
 *
 * Perubahan token atau email berarti akun/sesi baru, sehingga seluruh
 * ViewModel katalog, detail, dan formulir harus dibuang bersama NavHost lama.
 */
sealed interface SessionKey {
    data class Account(val email: String, val token: String) : SessionKey

    data class Guest(val reason: SessionEndReason) : SessionKey

    companion object {
        fun from(session: LoginSession): Account = Account(
            email = session.email.trim().lowercase(Locale.ROOT),
            token = session.token,
        )
    }
}

fun SessionState.sessionKey(): SessionKey = when (this) {
    is SessionState.Authenticated -> SessionKey.from(session)
    is SessionState.Unauthenticated -> SessionKey.Guest(reason)
}
