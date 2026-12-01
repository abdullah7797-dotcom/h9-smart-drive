package com.h9smartdrive.app.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import java.text.Collator

data class InstalledApplication(
    val label: String,
    val packageName: String,
    val isSystem: Boolean,
    val canLaunch: Boolean,
)

enum class ApplicationFilter {
    ALL,
    LAUNCHABLE,
    SYSTEM,
}

@Suppress("DEPRECATION")
fun loadInstalledApplications(context: Context): List<InstalledApplication> {
    val packageManager = context.packageManager
    val collator = Collator.getInstance()
    return packageManager
        .getInstalledApplications(PackageManager.GET_META_DATA)
        .asSequence()
        .filter { info -> info.enabled && info.packageName != context.packageName }
        .map { info ->
            val packageName = info.packageName
            InstalledApplication(
                label = runCatching { packageManager.getApplicationLabel(info).toString() }
                    .getOrNull()
                    .orEmpty()
                    .ifBlank { packageName },
                packageName = packageName,
                isSystem = info.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0,
                canLaunch = packageManager.getLaunchIntentForPackage(packageName) != null,
            )
        }
        .filter(InstalledApplication::canLaunch)
        .distinctBy(InstalledApplication::packageName)
        .sortedWith { left, right -> collator.compare(left.label, right.label) }
        .toList()
}

fun filterInstalledApplications(
    applications: List<InstalledApplication>,
    query: String,
    filter: ApplicationFilter,
): List<InstalledApplication> {
    val normalizedQuery = query.trim()
    return applications.filter { application ->
        val matchesFilter = when (filter) {
            ApplicationFilter.ALL -> true
            ApplicationFilter.LAUNCHABLE -> application.canLaunch
            ApplicationFilter.SYSTEM -> application.isSystem
        }
        val matchesQuery = normalizedQuery.isEmpty() ||
            application.label.contains(normalizedQuery, ignoreCase = true) ||
            application.packageName.contains(normalizedQuery, ignoreCase = true)
        matchesFilter && matchesQuery
    }
}

fun launchInstalledApplication(context: Context, packageName: String): Boolean {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
    return runCatching {
        context.startActivity(Intent(launchIntent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess
}
