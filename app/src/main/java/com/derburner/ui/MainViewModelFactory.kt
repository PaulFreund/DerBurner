package com.derburner.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.derburner.data.EncryptedPrefsAccountStore
import com.derburner.mail.AngusMailClient

class MainViewModelFactory(
    private val app: Application,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            val accountStore = EncryptedPrefsAccountStore(app.applicationContext)
            val mailClient = AngusMailClient()
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(accountStore, mailClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

