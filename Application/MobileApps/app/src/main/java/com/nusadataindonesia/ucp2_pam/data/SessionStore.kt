package com.nusadataindonesia.ucp2_pam.data

import android.content.Context
import androidx.core.content.edit
import com.nusadataindonesia.ucp2_pam.data.model.LoginSession

/** Penyimpanan sesi. Implementasi produksi memakai SharedPreferences privat. */
interface SessionStore {
    fun readToken(): String?
    fun readEmail(): String
    fun save(session: LoginSession)
    fun clear()
}

/** Menyimpan hanya token sesi dan email. Kata sandi tidak pernah disimpan. */
class SharedPreferencesSessionStore(context: Context) : SessionStore {
    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun readToken(): String? =
        preferences.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() }

    override fun readEmail(): String =
        preferences.getString(KEY_EMAIL, null).orEmpty()

    override fun save(session: LoginSession) {
        preferences.edit {
            putString(KEY_TOKEN, session.token)
            putString(KEY_EMAIL, session.email)
        }
    }

    override fun clear() {
        preferences.edit {
            remove(KEY_TOKEN)
            remove(KEY_EMAIL)
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "ternakku_session"
        const val KEY_TOKEN = "token"
        const val KEY_EMAIL = "email"
    }
}
