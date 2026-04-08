package com.example.baseapp.core.testing

import kotlin.test.assertEquals

infix fun <T> T.shouldEqual(expected: T?): T = this.apply { assertEquals(expected, this) }
