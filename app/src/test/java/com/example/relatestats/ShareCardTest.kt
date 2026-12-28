package com.example.relatestats

import org.junit.Assert.assertEquals
import org.junit.Test

class ShareCardTest {
    @Test fun percentsAlwaysAddUpTo100() {
        listOf(listOf(1, 1, 1), listOf(333, 333, 334), listOf(1), listOf(999_999, 1), List(7) { 5 }).forEach {
            assertEquals(it.toString(), 100, percentsOf(it).sum())
        }
        assertEquals(listOf(34, 33, 33), percentsOf(listOf(1, 1, 1)))
    }

    @Test fun nothingToShare() {
        assertEquals(listOf(0, 0), percentsOf(listOf(0, 0)))
        assertEquals(emptyList<Int>(), percentsOf(emptyList()))
    }
}
