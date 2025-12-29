package com.derburner.data

data class AccountFormState(
    val protocol: MailProtocol = MailProtocol.IMAP,
    val security: MailSecurity = MailSecurity.SSL_TLS,
    val host: String = "",
    val port: String = "",
    val username: String = "",
    val password: String = "",
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
)

