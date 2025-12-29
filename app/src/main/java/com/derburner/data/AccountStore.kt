package com.derburner.data

interface AccountStore {
    suspend fun load(): MailAccountConfig?
    suspend fun save(config: MailAccountConfig)
    suspend fun clear()
}

