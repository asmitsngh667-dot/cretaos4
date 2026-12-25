package com.cretaos.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingTest {
    @Test fun simulatedValuesAreMarked() =
        assertEquals("40 (simulated)", Reading.Simulated(40).label())

    @Test fun missingValuesSayUnavailable() =
        assertEquals("Unavailable", Reading.Unavailable.label())
}
