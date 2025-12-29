package com.derburner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.derburner.ui.asString
import com.derburner.ui.components.EnumDropdown

@Composable
fun SettingsScreen(
    form: AccountFormState,
    onProtocolChange: (MailProtocol) -> Unit,
    onSecurityChange: (MailSecurity) -> Unit,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTest: () -> Unit,
    onSave: () -> Unit,
    onSignOut: () -> Unit,
    paddingValues: PaddingValues,
) {
    AccountForm(
        title = stringResource(R.string.settings_mail_account),
        form = form,
        onProtocolChange = onProtocolChange,
        onSecurityChange = onSecurityChange,
        onHostChange = onHostChange,
        onPortChange = onPortChange,
        onUsernameChange = onUsernameChange,
        onPasswordChange = onPasswordChange,
        onTest = onTest,
        onSave = onSave,
        extraAction = {
            TextButton(onClick = onSignOut) { Text(stringResource(R.string.button_sign_out)) }
        },
        paddingValues = paddingValues,
    )
}

@Composable
private fun AccountForm(
    title: String,
    form: AccountFormState,
    onProtocolChange: (MailProtocol) -> Unit,
    onSecurityChange: (MailSecurity) -> Unit,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTest: () -> Unit,
    onSave: () -> Unit,
    extraAction: (@Composable (() -> Unit))?,
    paddingValues: PaddingValues,
) {
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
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

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onTest, enabled = !form.isBusy) { Text(stringResource(R.string.button_test)) }
            Button(onClick = onSave, enabled = !form.isBusy) { Text(stringResource(R.string.button_save)) }
            Spacer(Modifier.weight(1f))
            extraAction?.invoke()
        }
    }
}
