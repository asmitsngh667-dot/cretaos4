package com.cretaos.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleTest {
    @Test fun demoNeverClaimsToBeLive() =
        assertTrue(DemoDataProvider(true).read(3).values.all { it is Reading.Simulated })

    @Test fun noAdapterMeansUnavailable() =
        assertTrue(NoDataProvider.read(0).values.all { it == Reading.Unavailable })
}
