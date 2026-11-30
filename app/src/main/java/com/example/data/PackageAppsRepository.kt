package com.example.data

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.model.HomeAppInfo
import com.example.model.TvAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PackageAppsRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<TvAppInfo> = withContext(Dispatchers.IO) {
        val ownPackage = context.packageName
        val merged = linkedMapOf<String, TvAppInfo>()

        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val leanbackList = queryActivitiesCompat(leanbackIntent)
        for (info in leanbackList) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == ownPackage) continue
            merged[pkg] = TvAppInfo(
                packageName = pkg,
                activityName = activityInfo.name,
                label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg,
                isTvNative = true,
                isSystemApp = isSystemApplication(activityInfo.applicationInfo)
            )
        }

        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val standardList = queryActivitiesCompat(launcherIntent)
        for (info in standardList) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == ownPackage || merged.containsKey(pkg)) continue
            merged[pkg] = TvAppInfo(
                packageName = pkg,
                activityName = activityInfo.name,
                label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg,
                isTvNative = false,
                isSystemApp = isSystemApplication(activityInfo.applicationInfo)
            )
        }

        merged.values.sortedBy { it.label.lowercase() }
    }

    suspend fun loadHomeLaunchers(): Pair<List<HomeAppInfo>, Boolean> = withContext(Dispatchers.IO) {
        val ownPackage = context.packageName
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val defaultResolve = resolveActivityCompat(homeIntent)
        val defaultPkg = defaultResolve?.activityInfo?.packageName

        val holdsHomeRole = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val roleManager = context.getSystemService(RoleManager::class.java)
                roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }
        val isLiteTvDefault = holdsHomeRole || (defaultPkg == ownPackage)

        val allHomes = queryActivitiesCompat(homeIntent)
        val others = allHomes.mapNotNull { info ->
            val act = info.activityInfo ?: return@mapNotNull null
            val pkg = act.packageName ?: return@mapNotNull null
            if (pkg == ownPackage) return@mapNotNull null
            val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
            HomeAppInfo(
                packageName = pkg,
                activityName = act.name,
                label = label,
                isCurrentDefault = (pkg == defaultPkg)
            )
        }.distinctBy { "${it.packageName}/${it.activityName}" }

        others to isLiteTvDefault
    }

    /**
     * Returns an Android 10+ (including Android 14) native system prompt Intent to set LiteTV
     * as the default Home role holder when available and not already held.
     */
    fun createRequestHomeRoleIntent(): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return try {
            val roleManager = context.getSystemService(RoleManager::class.java) ?: return null
            if (roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun launchApp(app: TvAppInfo): Boolean {
        val componentIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(if (app.isTvNative) Intent.CATEGORY_LEANBACK_LAUNCHER else Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        if (tryStartActivity(componentIntent)) return true

        val leanbackFallback = pm.getLeanbackLaunchIntentForPackage(app.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (leanbackFallback != null && tryStartActivity(leanbackFallback)) return true

        val standardFallback = pm.getLaunchIntentForPackage(app.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return standardFallback != null && tryStartActivity(standardFallback)
    }

    fun launchOriginalHome(homeApp: HomeAppInfo): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            component = ComponentName(homeApp.packageName, homeApp.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        if (tryStartActivity(intent)) return true

        val pkgFallback = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            setPackage(homeApp.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(pkgFallback)
    }

    fun openHomeSettings(): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_HOME_SETTINGS),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        return candidates.any { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            tryStartActivity(intent)
        }
    }

    fun openWifiSettings(): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_WIFI_SETTINGS),
            Intent(Settings.ACTION_WIRELESS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        return candidates.any { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            tryStartActivity(intent)
        }
    }

    fun switchToHdmiInput(portNumber: Int): Boolean {
        try {
            val tvInputManager = context.getSystemService(Context.TV_INPUT_SERVICE) as? TvInputManager
            val inputs = tvInputManager?.tvInputList.orEmpty()
            val hdmiInputs = inputs
                .filter { it.type == TvInputInfo.TYPE_HDMI }
                .sortedBy {
                    val custom = it.loadCustomLabel(context)?.toString().orEmpty()
                    val label = it.loadLabel(context)?.toString().orEmpty()
                    (custom.ifEmpty { label }).ifEmpty { it.id }.lowercase()
                }

            if (hdmiInputs.isNotEmpty()) {
                val targetByLabel = hdmiInputs.firstOrNull { input ->
                    val label = input.loadLabel(context)?.toString().orEmpty()
                    val customLabel = input.loadCustomLabel(context)?.toString().orEmpty()
                    val combined = "$label $customLabel ${input.id}"
                    combined.contains("HDMI $portNumber", ignoreCase = true) ||
                        combined.contains("HDMI$portNumber", ignoreCase = true) ||
                        combined.contains("HDMI_$portNumber", ignoreCase = true)
                }
                val chosen = targetByLabel ?: hdmiInputs.getOrNull(portNumber - 1)
                if (chosen != null) {
                    val passthroughUri = TvContract.buildChannelUriForPassthroughInput(chosen.id)
                    val tvIntent = Intent(Intent.ACTION_VIEW, passthroughUri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    if (tryStartActivity(tvIntent)) return true
                }
            }
        } catch (_: Exception) {
            // TvInputManager or passthrough URI unavailable on this device
        }

        val channelsIntent = Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(channelsIntent)
    }

    fun openAppInfo(packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(intent)
    }

    fun openStorageSettings(): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS),
            Intent(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        return candidates.any { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            tryStartActivity(intent)
        }
    }

    fun openSystemSettings(): Boolean {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(intent)
    }

    private fun tryStartActivity(intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun isSystemApplication(appInfo: ApplicationInfo?): Boolean {
        if (appInfo == null) return false
        val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
        return isSystem || isUpdatedSystem
    }

    private fun queryActivitiesCompat(intent: Intent): List<ResolveInfo> {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun resolveActivityCompat(intent: Intent): ResolveInfo? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveActivity(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        } catch (_: Exception) {
            null
        }
    }
}
