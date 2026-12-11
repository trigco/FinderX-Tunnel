package com.finderx.tunnel.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

/** FinderX-style updater: checks latest.json on GitHub Releases. */
object Updater {
    private const val LATEST_URL =
        "https://github.com/trigco/FinderX-Tunnel/releases/latest/download/latest.json"

    data class UpdateInfo(val versionName: String, val versionCode: Int, val apkUrl: String, val notes: String)

    suspend fun check(currentCode: Int): UpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val json = JSONObject(URL(LATEST_URL).readText())
            val code = json.optInt("versionCode", 0)
            if (code <= currentCode) return@runCatching null
            UpdateInfo(
                versionName = json.optString("versionName"),
                versionCode = code,
                apkUrl = json.optString("apkUrl"),
                notes = json.optString("notes")
            )
        }.getOrNull()
    }

    fun openDownload(context: Context, url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
