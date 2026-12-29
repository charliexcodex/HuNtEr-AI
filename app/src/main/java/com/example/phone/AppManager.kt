package com.example.phone

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

data class AppInfo(
    val name: String,
    val packageName: String
)

class AppManager(private val context: Context) {

    fun getInstalledApps(): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        return resolveInfos.map {
            AppInfo(
                name = it.loadLabel(pm).toString(),
                packageName = it.activityInfo.packageName
            )
        }.distinctBy { it.packageName }.sortedBy { it.name }
    }

    fun launchApp(packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            val intent = pm.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun launchAppByName(appName: String): Boolean {
        val apps = getInstalledApps()
        val match = apps.firstOrNull { it.name.equals(appName, ignoreCase = true) }
            ?: apps.firstOrNull { it.name.contains(appName, ignoreCase = true) }
        return if (match != null) {
            launchApp(match.packageName)
        } else {
            // Try explicit common intents (YouTube, WhatsApp, Browser, etc.)
            val lower = appName.lowercase()
            val intent = when {
                lower.contains("youtube") -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
                lower.contains("whatsapp") -> context.packageManager.getLaunchIntentForPackage("com.whatsapp")
                lower.contains("chrome") -> context.packageManager.getLaunchIntentForPackage("com.android.chrome")
                lower.contains("settings") -> Intent(android.provider.Settings.ACTION_SETTINGS)
                else -> null
            }
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                false
            }
        }
    }
}
