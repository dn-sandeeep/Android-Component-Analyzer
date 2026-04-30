package com.sandeep.componentanalyzer.scanner

import com.sandeep.componentanalyzer.model.VulnerableAppInfo
import kotlinx.coroutines.flow.Flow

/**
 * Main interface for the SDK.
 */
interface ComponentAnalyzer {
    /**
     * Returns a Flow representing the real-time scanning progress and final results.
     */
    fun scanVulnerableComponents(): Flow<Result<List<VulnerableAppInfo>>>

    /**
     * Calculates a 0-100 score based on the scan results.
     */
    fun calculateRiskScore(apps: List<VulnerableAppInfo>): Int
}
