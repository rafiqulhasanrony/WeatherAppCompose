package com.example.weatherapp.core.designsystem.foundation.textformat

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.res.stringResource

@Stable
abstract class TextData {

    @Composable
    abstract fun resolve(): String

    private data class RawText(
        val value: String,
    ) : TextData() {
        @Composable
        override fun resolve(): String = value
    }

    private data class ResourceText(
        @StringRes val resId: Int,
        val args: List<Any> = emptyList(),
    ) : TextData() {
        @Composable
        override fun resolve(): String {
            return stringResource(resId, *args.toTypedArray())
        }
    }

    private data class FormattedText(
        val template: String,
        val args: List<Any>,
    ) : TextData() {
        @Composable
        override fun resolve(): String {
            return String.format(template, *args.toTypedArray())
        }
    }

    companion object {
        fun of(value: String): TextData = RawText(value = value)
        fun of(
            @StringRes id: Int?,
            args: List<Any> = emptyList(),
        ): TextData = id?.let { ResourceText(resId = id) } ?: RawText("")
        fun of(template: String, args: List<Any>): TextData = FormattedText(template, args)
        fun empty(): TextData = of("")
    }
}
