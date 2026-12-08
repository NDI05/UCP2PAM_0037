package com.nusadataindonesia.ucp2_pam.core

import androidx.annotation.StringRes
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/** Saluran pesan satu kali; SnackbarHost di root yang menampilkannya. */
class SnackbarController {
    private val channel = Channel<UiMessage>(capacity = Channel.BUFFERED)
    val messages: Flow<UiMessage> = channel.receiveAsFlow()

    fun show(@StringRes messageRes: Int) {
        channel.trySend(UiMessage(messageRes))
    }
}
