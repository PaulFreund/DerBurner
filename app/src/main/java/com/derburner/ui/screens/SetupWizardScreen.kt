package com.derburner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.derburner.R
import com.derburner.data.MailProtocol
import com.derburner.data.MailSecurity
import com.derburner.ui.AccountFormState
import com.derburner.ui.WizardStep
import com.derburner.ui.asString
import com.derburner.ui.components.EnumDropdown

@Composable
fun SetupWizardScreen(
    step: WizardStep,
    form: AccountFormState,
    onProtocolChange: (MailProtocol) -> Unit,
    onSecurityChange: (MailSecurity) -> Unit,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onTest: () -> Unit,
    onSave: () -> Unit,
    paddingValues: PaddingValues,
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.wizard_welcome_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                when (step) {
                    WizardStep.Protocol -> stringResource(R.string.wizard_step_protocol)
                    WizardStep.Server -> stringResource(R.string.wizard_step_server)
                    WizardStep.Credentials -> stringResource(R.string.wizard_step_credentials)
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            when (step) {
                WizardStep.Protocol -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        EnumDropdown(
                            label = stringResource(R.string.label_protocol),
                            value = form.protocol,
                            values = MailProtocol.values().toList(),
                            onChange = onProtocolChange,
                            modifier = Modifier.weight(1f),
                            enabled = !form.isBusy,
                        )
                        EnumDropdown(
                            label = stringResource(R.string.label_security),
                            value = form.security,
                            values = MailSecurity.values().toList(),
                            onChange = onSecurityChange,
                            modifier = Modifier.weight(1f),
                            enabled = !form.isBusy,
                        )
                    }
                    Text(
                        text = stringResource(R.string.wizard_tip_imap),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                WizardStep.Server -> {
                    OutlinedTextField(
                        value = form.host,
                        onValueChange = onHostChange,
                        label = { Text(stringResource(R.string.label_host)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        enabled = !form.isBusy,
                    )
                    OutlinedTextField(
                        value = form.port,
                        onValueChange = onPortChange,
                        label = { Text(stringResource(R.string.label_port)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        enabled = !form.isBusy,
                    )
                }
                WizardStep.Credentials -> {
                    OutlinedTextField(
                        value = form.username,
                        onValueChange = onUsernameChange,
                        label = { Text(stringResource(R.string.label_username)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        enabled = !form.isBusy,
                    )
                    OutlinedTextField(
                        value = form.password,
                        onValueChange = onPasswordChange,
                        label = { Text(stringResource(R.string.label_password)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        enabled = !form.isBusy,
                    )
                    form.infoMessage?.let { Text(it.asString(), color = MaterialTheme.colorScheme.primary) }
                    form.errorMessage?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step != WizardStep.Protocol) {
                    Button(onClick = onBack, enabled = !form.isBusy) { Text(stringResource(R.string.button_back)) }
                }
                Spacer(Modifier.weight(1f))
                if (step != WizardStep.Credentials) {
                    Button(onClick = onNext, enabled = !form.isBusy) { Text(stringResource(R.string.button_next)) }
                } else {
                    Button(onClick = onTest, enabled = !form.isBusy) { Text(stringResource(R.string.button_test)) }
                    Button(onClick = onSave, enabled = !form.isBusy) { Text(stringResource(R.string.button_save_continue)) }
                }
            }
        }
    }
}
