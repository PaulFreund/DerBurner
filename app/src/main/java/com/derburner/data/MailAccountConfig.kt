package com.derburner.data

data class MailAccountConfig(
    val protocol: MailProtocol,
    val security: MailSecurity,
    val host: String,
    val port: Int,
    val username: String,
    val password: String,
    val folder: String = "INBOX",
)

