package com.nusadataindonesia.ucp2_pam

import android.app.Application
import android.content.Context
import com.nusadataindonesia.ucp2_pam.core.SnackbarController
import com.nusadataindonesia.ucp2_pam.data.AppRepositories
import com.nusadataindonesia.ucp2_pam.data.SessionManager
import com.nusadataindonesia.ucp2_pam.data.SessionStore
import com.nusadataindonesia.ucp2_pam.data.SharedPreferencesSessionStore

class AppContainer(context: Context) {
    val sessionStore: SessionStore = SharedPreferencesSessionStore(context)
    val sessionManager = SessionManager(sessionStore)
    val snackbarController = SnackbarController()
    val repository = AppRepositories.create(sessionManager)
}

class TernakKuApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
