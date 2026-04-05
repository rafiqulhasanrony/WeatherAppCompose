package com.example.baseapp.core.testing

import androidx.annotation.StringRes
import androidx.test.platform.app.InstrumentationRegistry

fun getResourceString(@StringRes stringId: Int): String = InstrumentationRegistry
    .getInstrumentation()
    .targetContext.resources
    .getString(stringId)

fun getResourceString(@StringRes stringId: Int, vararg formatArgs: Any): String = InstrumentationRegistry
    .getInstrumentation()
    .targetContext.resources
    .getString(stringId, *formatArgs)

fun getResourceString(@StringRes stringId: Int, @StringRes vararg formatArgs: Int): String {
    val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
    val args = formatArgs.map {
        resources.getString(it)
    }
    return resources.getString(stringId, *args.toTypedArray())
}
