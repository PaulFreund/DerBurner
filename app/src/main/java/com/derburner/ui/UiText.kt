package com.derburner.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

sealed interface UiText {
    data class Res(
        @StringRes val id: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    data class Raw(val value: String) : UiText

    fun resolve(context: Context): String {
        return when (this) {
            is Res -> context.getString(id, *args.toTypedArray())
            is Raw -> value
        }
    }
}

@Composable
fun UiText.asString(): String {
    val context = LocalContext.current
    return resolve(context)
}

