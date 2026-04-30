package com.sandeep.componentanalyzer.scanner

import com.sandeep.componentanalyzer.model.VulnerableAppInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class VulnerableAppInfoTest {

    @Test
    fun testTotalVulnerabilitiesCalculation() {
        val info = VulnerableAppInfo(
            packageName = "com.example.test",
            appName = "Test App",
            exportedActivities = listOf("Activity1", "Activity2"),
            exportedServices = listOf("Service1"),
            exportedReceivers = listOf("Receiver1", "Receiver2", "Receiver3")
        )

        // 2 activities + 1 service + 3 receivers = 6 total
        assertEquals(6, info.totalVulnerabilities)
    }

    @Test
    fun testEmptyVulnerabilities() {
        val info = VulnerableAppInfo(
            packageName = "com.example.empty",
            appName = "Empty App",
            exportedActivities = emptyList(),
            exportedServices = emptyList(),
            exportedReceivers = emptyList()
        )

        assertEquals(0, info.totalVulnerabilities)
    }
}
