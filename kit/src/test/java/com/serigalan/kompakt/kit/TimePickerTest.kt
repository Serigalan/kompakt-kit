package com.serigalan.kompakt.kit

import org.junit.Assert.assertEquals
import org.junit.Test

class TimePickerTest {

    @Test fun arrowsMoveToFullSteps() {
        assertEquals(9 * 60 + 45, stepMinute(9 * 60 + 30, 15, up = true))
        assertEquals(9 * 60 + 45, stepMinute(9 * 60 + 37, 15, up = true))
        assertEquals(9 * 60 + 15, stepMinute(9 * 60 + 30, 15, up = false))
        assertEquals(9 * 60 + 30, stepMinute(9 * 60 + 37, 15, up = false))
    }

    @Test fun midnightStartsOver() {
        assertEquals(0, stepMinute(23 * 60 + 50, 15, up = true))
        assertEquals(23 * 60 + 45, stepMinute(0, 15, up = false))
    }
}
