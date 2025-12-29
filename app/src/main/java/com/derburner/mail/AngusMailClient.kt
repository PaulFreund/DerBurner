package com.derburner.mail

import com.derburner.data.MailAccountConfig
import com.derburner.data.MailMessageId
import com.derburner.data.MailMessageSummary
import com.derburner.data.MailProtocol
import com.derburner.data.MailSecurity
import jakarta.mail.Flags
import jakarta.mail.Folder
import jakarta.mail.Message
import jakarta.mail.Session
import jakarta.mail.Store
import jakarta.mail.UIDFolder
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeUtility
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties

class AngusMailClient {
    suspend fun testConnection(config: MailAccountConfig) {
        withContext(Dispatchers.IO) {
            connectAndUseFolder(config) { folder -> folder.messageCount }
        }
    }

    suspend fun listMessages(
        config: MailAccountConfig,
        limit: Int = 50,
    ): List<MailMessageSummary> {
        require(limit > 0) { "limit must be > 0" }
        return withContext(Dispatchers.IO) {
            connectAndUseFolder(config) { folder ->
                val count = folder.messageCount
                if (count <= 0) return@connectAndUseFolder emptyList()

                val start = (count - limit + 1).coerceAtLeast(1)
                val messages = folder.getMessages(start, count)
                messages
                    .asSequence()
                    .map { message -> message.toSummary(config, folder) }
                    .toList()
                    .asReversed()
            }
        }
    }

    suspend fun deleteMessage(
        config: MailAccountConfig,
        id: MailMessageId,
    ) {
        withContext(Dispatchers.IO) {
            connectAndUseFolder(config, mode = Folder.READ_WRITE) { folder ->
                val message = when (id) {
                    is MailMessageId.ImapUid -> {
                        val uidFolder = folder as? UIDFolder
                            ?: error("IMAP UID deletion requires UIDFolder support")
                        uidFolder.getMessageByUID(id.uid) ?: error("Message not found (uid=${id.uid})")
                    }
                    is MailMessageId.Pop3MessageNumber -> {
                        folder.getMessage(id.messageNumber) ?: error("Message not found (msg=${id.messageNumber})")
                    }
                }

                message.setFlag(Flags.Flag.DELETED, true)
                folder.close(true)
            }
        }
    }

    private fun <T> connectAndUseFolder(
        config: MailAccountConfig,
        mode: Int = Folder.READ_ONLY,
        block: (Folder) -> T,
    ): T {
        val session = Session.getInstance(createProperties(config))
        var store: Store? = null
        var folder: Folder? = null
        try {
            store = session.getStore(protocolString(config.protocol, config.security))
            store.connect(config.host, config.port, config.username, config.password)
            folder = store.getFolder(config.folder)
            folder.open(mode)
            return block(folder)
        } finally {
            try {
                if (folder?.isOpen == true) folder.close(false)
            } catch (_: Exception) {
            }
            try {
                store?.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun createProperties(config: MailAccountConfig): Properties {
        val properties = Properties()
        properties["mail.debug"] = "false"

        when (config.protocol) {
            MailProtocol.IMAP -> {
                properties["mail.imap.connectiontimeout"] = TIMEOUT_MS.toString()
                properties["mail.imap.timeout"] = TIMEOUT_MS.toString()
                when (config.security) {
                    MailSecurity.SSL_TLS -> properties["mail.imap.ssl.enable"] = "true"
                    MailSecurity.STARTTLS -> properties["mail.imap.starttls.enable"] = "true"
                    MailSecurity.NONE -> Unit
                }
            }
            MailProtocol.POP3 -> {
                properties["mail.pop3.connectiontimeout"] = TIMEOUT_MS.toString()
                properties["mail.pop3.timeout"] = TIMEOUT_MS.toString()
                when (config.security) {
                    MailSecurity.SSL_TLS -> properties["mail.pop3.ssl.enable"] = "true"
                    MailSecurity.STARTTLS -> properties["mail.pop3.starttls.enable"] = "true"
                    MailSecurity.NONE -> Unit
                }
            }
        }

        return properties
    }

    private fun protocolString(protocol: MailProtocol, security: MailSecurity): String {
        return when (protocol) {
            MailProtocol.IMAP -> if (security == MailSecurity.SSL_TLS) "imaps" else "imap"
            MailProtocol.POP3 -> if (security == MailSecurity.SSL_TLS) "pop3s" else "pop3"
        }
    }

    private fun Message.toSummary(
        config: MailAccountConfig,
        folder: Folder,
    ): MailMessageSummary {
        val from = (from?.firstOrNull() as? InternetAddress)?.toUnicodeString() ?: "(unknown)"
        val subject = decodeHeaderText(subject ?: "(no subject)")
        val receivedAt = (receivedDate ?: sentDate)?.time
        val id: MailMessageId = when (config.protocol) {
            MailProtocol.IMAP -> {
                val uid = (folder as? UIDFolder)?.getUID(this)
                    ?: error("IMAP listing requires UIDFolder support")
                MailMessageId.ImapUid(folder = config.folder, uid = uid)
            }
            MailProtocol.POP3 -> MailMessageId.Pop3MessageNumber(messageNumber)
        }
        return MailMessageSummary(
            id = id,
            from = from,
            subject = subject,
            receivedAtEpochMillis = receivedAt,
        )
    }

    private fun decodeHeaderText(text: String): String {
        return try {
            MimeUtility.decodeText(text)
        } catch (_: Exception) {
            text
        }
    }

    private companion object {
        private const val TIMEOUT_MS = 15_000
    }
}
