package com.derburner.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.derburner.R
import com.derburner.ui.components.BurnOverlay
import com.derburner.ui.screens.MailboxScreen
import com.derburner.ui.screens.SettingsScreen
import com.derburner.ui.screens.SetupWizardScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DerBurnerApp(viewModel: MainViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    if (!state.isConfigLoaded) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                when (state.screen) {
                    Screen.Wizard -> Unit
                    Screen.Mailbox -> MailboxTopBar(
                        onRefresh = viewModel::refreshMailbox,
                        onSettings = viewModel::goToSettings,
                    )
                    Screen.Settings -> SettingsTopBar(onBack = viewModel::goToMailbox)
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { paddingValues ->
            Box(Modifier.fillMaxSize()) {
                when (state.screen) {
                    Screen.Wizard -> SetupWizardScreen(
                        step = state.wizardStep,
                        form = state.accountForm,
                        onProtocolChange = viewModel::updateProtocol,
                        onSecurityChange = viewModel::updateSecurity,
                        onHostChange = viewModel::updateHost,
                        onPortChange = viewModel::updatePort,
                        onUsernameChange = viewModel::updateUsername,
                        onPasswordChange = viewModel::updatePassword,
                        onBack = viewModel::wizardBack,
                        onNext = viewModel::wizardNext,
                        onTest = viewModel::testConnection,
                        onSave = viewModel::saveAccountAndContinue,
                        paddingValues = paddingValues,
                    )
                    Screen.Mailbox -> MailboxScreen(
                        mailbox = state.mailbox,
                        onBurn = viewModel::requestBurn,
                        paddingValues = paddingValues,
                    )
                    Screen.Settings -> SettingsScreen(
                        form = state.accountForm,
                        onProtocolChange = viewModel::updateProtocol,
                        onSecurityChange = viewModel::updateSecurity,
                        onHostChange = viewModel::updateHost,
                        onPortChange = viewModel::updatePort,
                        onUsernameChange = viewModel::updateUsername,
                        onPasswordChange = viewModel::updatePassword,
                        onTest = viewModel::testConnection,
                        onSave = viewModel::saveAccountAndContinue,
                        onSignOut = viewModel::signOut,
                        paddingValues = paddingValues,
                    )
                }
            }
        }

        BurnOverlay(
            burn = state.burn,
            onCancel = viewModel::cancelBurn,
            onConfirm = viewModel::confirmBurn,
            onDone = viewModel::doneWithAshes,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MailboxTopBar(
    onRefresh: () -> Unit,
    onSettings: () -> Unit,
) {
    CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        actions = {
            IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.action_refresh)) }
            IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.action_settings)) }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTopBar(
    onBack: () -> Unit,
) {
    CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.title_settings)) },
        navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.nav_back)) }
        },
    )
}
