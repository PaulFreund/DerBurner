package com.derburner.data

data class MailMessageSummary(
    val id: MailMessageId,
    val from: String,
    val subject: String,
    val receivedAtEpochMillis: Long?,
)

