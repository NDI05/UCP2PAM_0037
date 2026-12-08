package com.nusadataindonesia.ucp2_pam.testutil

import com.nusadataindonesia.ucp2_pam.data.SessionStore
import com.nusadataindonesia.ucp2_pam.data.model.LoginSession

class MemorySessionStore(initial: LoginSession? = null) : SessionStore {
    var stored: LoginSession? = initial
        private set

    override fun readToken(): String? = stored?.token

    override fun readEmail(): String = stored?.email.orEmpty()

    override fun save(session: LoginSession) {
        stored = session
    }

    override fun clear() {
        stored = null
    }
}
