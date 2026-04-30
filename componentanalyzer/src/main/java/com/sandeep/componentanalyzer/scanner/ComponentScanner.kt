package com.sandeep.componentanalyzer.scanner

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.sandeep.componentanalyzer.model.VulnerableAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Implementation of ComponentAnalyzer that scans the device for vulnerable apps.
 */
class ComponentScanner(private val context: Context) : ComponentAnalyzer {

    override fun scanVulnerableComponents(): Flow<Result<List<VulnerableAppInfo>>> = flow {
        try {
            val pm = context.packageManager
            val flags = PackageManager.GET_ACTIVITIES or 
                        PackageManager.GET_SERVICES or 
                        PackageManager.GET_RECEIVERS
            
            val packages: List<PackageInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                pm.getInstalledPackages(flags)
            }

            val vulnerableApps = mutableListOf<VulnerableAppInfo>()

            for (pack in packages) {
                // Filter out system applications
                val isSystemApp = (pack.applicationInfo?.flags ?: 0) and 
                        (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                
                if (isSystemApp) continue

                val appName = pack.applicationInfo?.loadLabel(pm)?.toString() ?: pack.packageName
                
                val exportedActivities = pack.activities?.filter { 
                    it.exported && it.permission.isNullOrBlank() 
                }?.map { it.name } ?: emptyList()

                val exportedServices = pack.services?.filter { 
                    it.exported && it.permission.isNullOrBlank() 
                }?.map { it.name } ?: emptyList()

                val exportedReceivers = pack.receivers?.filter { 
                    it.exported && it.permission.isNullOrBlank() 
                }?.map { it.name } ?: emptyList()

                if (exportedActivities.isNotEmpty() || exportedServices.isNotEmpty() || exportedReceivers.isNotEmpty()) {
                    vulnerableApps.add(
                        VulnerableAppInfo(
                            packageName = pack.packageName,
                            appName = appName,
                            exportedActivities = exportedActivities,
                            exportedServices = exportedServices,
                            exportedReceivers = exportedReceivers
                        )
                    )
                }
            }

            emit(Result.success(vulnerableApps))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    override fun calculateRiskScore(apps: List<VulnerableAppInfo>): Int {
        if (apps.isEmpty()) return 0
        
        val totalVulnerabilities = apps.sumOf { it.totalVulnerabilities }
        
        // Logic: each vulnerable component adds 5 points, max 100.
        return (totalVulnerabilities * 5).coerceAtMost(100)
    }
}
