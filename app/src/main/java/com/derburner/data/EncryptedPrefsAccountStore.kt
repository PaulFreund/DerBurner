package com.derburner.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EncryptedPrefsAccountStore(
    private val appContext: Context,
) : AccountStore {
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            appContext,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    override suspend fun load(): MailAccountConfig? = withContext(Dispatchers.IO) {
        val protocolRaw = prefs.getString(KEY_PROTOCOL, null) ?: return@withContext null
        val securityRaw = prefs.getString(KEY_SECURITY, null) ?: return@withContext null
        val host = prefs.getString(KEY_HOST, null) ?: return@withContext null
        val port = prefs.getInt(KEY_PORT, -1)
        val username = prefs.getString(KEY_USERNAME, null) ?: return@withContext null
        val password = prefs.getString(KEY_PASSWORD, null) ?: return@withContext null
        val folder = prefs.getString(KEY_FOLDER, DEFAULT_FOLDER) ?: DEFAULT_FOLDER

        if (port <= 0) return@withContext null

        MailAccountConfig(
            protocol = MailProtocol.valueOf(protocolRaw),
            security = MailSecurity.valueOf(securityRaw),
            host = host,
            port = port,
            username = username,
            password = password,
            folder = folder,
        )
    }

    override suspend fun save(config: MailAccountConfig) = withContext(Dispatchers.IO) {
        prefs.edit()
            .putString(KEY_PROTOCOL, config.protocol.name)
            .putString(KEY_SECURITY, config.security.name)
            .putString(KEY_HOST, config.host)
            .putInt(KEY_PORT, config.port)
            .putString(KEY_USERNAME, config.username)
            .putString(KEY_PASSWORD, config.password)
            .putString(KEY_FOLDER, config.folder)
            .apply()
    }

    override suspend fun clear() = withContext(Dispatchers.IO) {
        prefs.edit().clear().apply()
    }

    private companion object {
        private const val PREFS_NAME = "derburner_account"

        private const val KEY_PROTOCOL = "protocol"
        private const val KEY_SECURITY = "security"
        private const val KEY_HOST = "host"
        private const val KEY_PORT = "port"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASSWORD = "password"
        private const val KEY_FOLDER = "folder"

        private const val DEFAULT_FOLDER = "INBOX"
    }
}

