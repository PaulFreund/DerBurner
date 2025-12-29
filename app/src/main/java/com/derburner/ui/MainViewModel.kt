package com.derburner.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.derburner.R
import com.derburner.data.AccountStore
import com.derburner.data.MailAccountConfig
import com.derburner.data.MailMessageSummary
import com.derburner.data.MailProtocol
import com.derburner.data.MailSecurity
import com.derburner.mail.AngusMailClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val accountStore: AccountStore,
    private val mailClient: AngusMailClient,
) : ViewModel() {
    private val mutableState = MutableStateFlow(MainUiState())
    val state: StateFlow<MainUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val config = accountStore.load()
            mutableState.update {
                it.copy(
                    isConfigLoaded = true,
                    account = config,
                    screen = if (config == null) Screen.Wizard else Screen.Mailbox,
                    accountForm = it.accountForm.fromConfigOrDefault(config),
                )
            }
            if (config != null) refreshMailbox()
        }
    }

    fun goToSettings() {
        mutableState.update {
            it.copy(
                screen = Screen.Settings,
                accountForm = it.accountForm.fromConfigOrDefault(it.account),
            )
        }
    }

    fun goToMailbox() {
        mutableState.update { it.copy(screen = if (it.account == null) Screen.Wizard else Screen.Mailbox) }
    }

    fun signOut() {
        viewModelScope.launch {
            accountStore.clear()
            mutableState.update {
                it.copy(
                    account = null,
                    screen = Screen.Wizard,
                    mailbox = MailboxUiState(),
                    burn = BurnUiState.Idle,
                    accountForm = AccountFormState(
                        protocol = MailProtocol.IMAP,
                        security = MailSecurity.SSL_TLS,
                        port = defaultPort(MailProtocol.IMAP, MailSecurity.SSL_TLS).toString(),
                    ),
                )
            }
        }
    }

    fun updateProtocol(protocol: MailProtocol) {
        mutableState.update {
            val security = it.accountForm.security
            it.copy(
                accountForm = it.accountForm.copy(
                    protocol = protocol,
                    port = defaultPort(protocol, security).toString(),
                    infoMessage = null,
                    errorMessage = null,
                ),
            )
        }
    }

    fun updateSecurity(security: MailSecurity) {
        mutableState.update {
            val protocol = it.accountForm.protocol
            it.copy(
                accountForm = it.accountForm.copy(
                    security = security,
                    port = defaultPort(protocol, security).toString(),
                    infoMessage = null,
                    errorMessage = null,
                ),
            )
        }
    }

    fun updateHost(host: String) = mutableState.update { it.copy(accountForm = it.accountForm.copy(host = host, infoMessage = null, errorMessage = null)) }
    fun updatePort(port: String) = mutableState.update { it.copy(accountForm = it.accountForm.copy(port = port, infoMessage = null, errorMessage = null)) }
    fun updateUsername(username: String) = mutableState.update { it.copy(accountForm = it.accountForm.copy(username = username, infoMessage = null, errorMessage = null)) }
    fun updatePassword(password: String) = mutableState.update { it.copy(accountForm = it.accountForm.copy(password = password, infoMessage = null, errorMessage = null)) }

    fun wizardNext() = mutableState.update { it.copy(wizardStep = it.wizardStep.next()) }
    fun wizardBack() = mutableState.update { it.copy(wizardStep = it.wizardStep.prev()) }

    fun testConnection() {
        val config = mutableState.value.accountForm.toConfigOrNull()
        if (config == null) {
            mutableState.update { it.copy(accountForm = it.accountForm.copy(errorMessage = UiText.Res(R.string.error_fill_all_fields))) }
            return
        }

        viewModelScope.launch {
            mutableState.update { it.copy(accountForm = it.accountForm.copy(isBusy = true, errorMessage = null, infoMessage = null)) }
            try {
                mailClient.testConnection(config)
                mutableState.update { it.copy(accountForm = it.accountForm.copy(isBusy = false, infoMessage = UiText.Res(R.string.info_connection_ok))) }
            } catch (e: Exception) {
                val message = e.message?.takeIf { it.isNotBlank() }?.let { UiText.Raw(it) }
                    ?: UiText.Res(R.string.error_connection_failed)
                mutableState.update { it.copy(accountForm = it.accountForm.copy(isBusy = false, errorMessage = message)) }
            }
        }
    }

    fun saveAccountAndContinue() {
        val config = mutableState.value.accountForm.toConfigOrNull()
        if (config == null) {
            mutableState.update { it.copy(accountForm = it.accountForm.copy(errorMessage = UiText.Res(R.string.error_fill_all_fields))) }
            return
        }

        viewModelScope.launch {
            mutableState.update { it.copy(accountForm = it.accountForm.copy(isBusy = true, errorMessage = null, infoMessage = null)) }
            try {
                mailClient.testConnection(config)
                accountStore.save(config)
                mutableState.update {
                    it.copy(
                        account = config,
                        screen = Screen.Mailbox,
                        wizardStep = WizardStep.Protocol,
                        accountForm = it.accountForm.copy(isBusy = false, infoMessage = UiText.Res(R.string.info_saved)),
                    )
                }
                refreshMailbox()
            } catch (e: Exception) {
                val message = e.message?.takeIf { it.isNotBlank() }?.let { UiText.Raw(it) }
                    ?: UiText.Res(R.string.error_save_failed)
                mutableState.update { it.copy(accountForm = it.accountForm.copy(isBusy = false, errorMessage = message)) }
            }
        }
    }

    fun refreshMailbox() {
        val config = mutableState.value.account ?: return
        viewModelScope.launch {
            mutableState.update { it.copy(mailbox = it.mailbox.copy(isLoading = true, errorMessage = null)) }
            try {
                val messages = mailClient.listMessages(config, limit = 50)
                mutableState.update { it.copy(mailbox = it.mailbox.copy(isLoading = false, messages = messages, errorMessage = null)) }
            } catch (e: Exception) {
                val message = e.message?.takeIf { it.isNotBlank() }?.let { UiText.Raw(it) }
                    ?: UiText.Res(R.string.error_mailbox_load_failed)
                mutableState.update { it.copy(mailbox = it.mailbox.copy(isLoading = false, errorMessage = message)) }
            }
        }
    }

    fun requestBurn(message: MailMessageSummary) {
        mutableState.update { it.copy(burn = BurnUiState.Confirm(message)) }
    }

    fun cancelBurn() {
        mutableState.update { it.copy(burn = BurnUiState.Idle) }
    }

    fun confirmBurn() {
        val current = mutableState.value
        val config = current.account ?: return
        val message = (current.burn as? BurnUiState.Confirm)?.message ?: return
        mutableState.update { it.copy(burn = BurnUiState.Burning(message)) }

        viewModelScope.launch {
            val startedAt = SystemClock.elapsedRealtime()
            try {
                mailClient.deleteMessage(config, message.id)
                val elapsed = SystemClock.elapsedRealtime() - startedAt
                if (elapsed < BurnAnimation.DURATION_MS) delay(BurnAnimation.DURATION_MS - elapsed)
                mutableState.update {
                    it.copy(
                        burn = BurnUiState.Ashes(message),
                        mailbox = it.mailbox.copy(messages = it.mailbox.messages.filterNot { m -> m.id == message.id }),
                    )
                }
            } catch (e: Exception) {
                val error = e.message?.takeIf { it.isNotBlank() }?.let { UiText.Raw(it) }
                    ?: UiText.Res(R.string.error_burn_failed)
                mutableState.update { it.copy(burn = BurnUiState.Error(message, error)) }
            }
        }
    }

    fun doneWithAshes() {
        mutableState.update { it.copy(burn = BurnUiState.Idle) }
        refreshMailbox()
    }

    private fun AccountFormState.fromConfigOrDefault(config: MailAccountConfig?): AccountFormState {
        if (config == null) {
            val protocol = MailProtocol.IMAP
            val security = MailSecurity.SSL_TLS
            return AccountFormState(
                protocol = protocol,
                security = security,
                port = defaultPort(protocol, security).toString(),
            )
        }
        return copy(
            protocol = config.protocol,
            security = config.security,
            host = config.host,
            port = config.port.toString(),
            username = config.username,
            password = config.password,
            isBusy = false,
            errorMessage = null,
            infoMessage = null,
        )
    }

    private fun AccountFormState.toConfigOrNull(): MailAccountConfig? {
        val hostValue = host.trim()
        val usernameValue = username.trim()
        val passwordValue = password
        val portValue = port.trim().toIntOrNull()

        if (hostValue.isBlank() || usernameValue.isBlank() || passwordValue.isBlank() || portValue == null || portValue <= 0) return null

        return MailAccountConfig(
            protocol = protocol,
            security = security,
            host = hostValue,
            port = portValue,
            username = usernameValue,
            password = passwordValue,
        )
    }

    private fun defaultPort(protocol: MailProtocol, security: MailSecurity): Int {
        return when (protocol) {
            MailProtocol.IMAP -> when (security) {
                MailSecurity.SSL_TLS -> 993
                MailSecurity.STARTTLS -> 143
                MailSecurity.NONE -> 143
            }
            MailProtocol.POP3 -> when (security) {
                MailSecurity.SSL_TLS -> 995
                MailSecurity.STARTTLS -> 110
                MailSecurity.NONE -> 110
            }
        }
    }

}

data class MainUiState(
    val isConfigLoaded: Boolean = false,
    val screen: Screen = Screen.Wizard,
    val wizardStep: WizardStep = WizardStep.Protocol,
    val account: MailAccountConfig? = null,
    val accountForm: AccountFormState = AccountFormState(port = "993"),
    val mailbox: MailboxUiState = MailboxUiState(),
    val burn: BurnUiState = BurnUiState.Idle,
)

enum class Screen {
    Wizard,
    Mailbox,
    Settings,
}

enum class WizardStep {
    Protocol,
    Server,
    Credentials,
    ;

    fun next(): WizardStep = when (this) {
        Protocol -> Server
        Server -> Credentials
        Credentials -> Credentials
    }

    fun prev(): WizardStep = when (this) {
        Protocol -> Protocol
        Server -> Protocol
        Credentials -> Server
    }
}

data class MailboxUiState(
    val isLoading: Boolean = false,
    val messages: List<MailMessageSummary> = emptyList(),
    val errorMessage: UiText? = null,
)

sealed interface BurnUiState {
    data object Idle : BurnUiState
    data class Confirm(val message: MailMessageSummary) : BurnUiState
    data class Burning(val message: MailMessageSummary) : BurnUiState
    data class Ashes(val message: MailMessageSummary) : BurnUiState
    data class Error(val message: MailMessageSummary, val errorMessage: UiText) : BurnUiState
}
