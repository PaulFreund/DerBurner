package com.derburner.data

sealed interface MailMessageId {
    data class ImapUid(
        val folder: String,
        val uid: Long,
    ) : MailMessageId

    data class Pop3MessageNumber(
        val messageNumber: Int,
    ) : MailMessageId
}

