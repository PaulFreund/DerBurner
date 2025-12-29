package com.derburner.ui

import com.derburner.data.MailProtocol
import com.derburner.data.MailSecurity

data class AccountFormState(
    val protocol: MailProtocol = MailProtocol.IMAP,
    val security: MailSecurity = MailSecurity.SSL_TLS,
    val host: String = "",
    val port: String = "",
    val username: String = "",
    val password: String = "",
    val isBusy: Boolean = false,
    val errorMessage: UiText? = null,
    val infoMessage: UiText? = null,
)
