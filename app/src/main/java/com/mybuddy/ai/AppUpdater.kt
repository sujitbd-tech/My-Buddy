package com.mybuddy.ai

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class BuddyUpdate(val versionName: String, val versionCode: Int, val apkUrl: String)

object AppUpdater {
    private const val RELEASE_INFO_URL =
        "https://raw.githubusercontent.com/sujitbd-tech/My-Buddy/main/update.json"

    fun check(context: Context, onUpdate: (BuddyUpdate?) -> Unit) {
        Thread {
            val result = runCatching {
                val connection = URL(RELEASE_INFO_URL).openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.setRequestProperty("Cache-Control", "no-cache")
                val json = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val data = JSONObject(json)
                val code = data.getInt("versionCode")
                if (code > context.packageManager.getPackageInfo(context.packageName, 0).let {
                        if (android.os.Build.VERSION.SDK_INT >= 28) it.longVersionCode.toInt() else it.versionCode
                    }) {
                    BuddyUpdate(data.getString("versionName"), code, data.getString("apkUrl"))
                } else null
            }.getOrNull()
            (context as? android.app.Activity)?.runOnUiThread { onUpdate(result) }
        }.start()
    }

    fun downloadAndInstall(context: Context, update: BuddyUpdate) {
        if (android.os.Build.VERSION.SDK_INT >= 26 &&
            !context.packageManager.canRequestPackageInstalls()) {
            Toast.makeText(context, "Allow My Buddy to install updates, then try again.", Toast.LENGTH_LONG).show()
            context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")))
            return
        }
        runCatching {
            val request = DownloadManager.Request(Uri.parse(update.apkUrl))
                .setTitle("My Buddy ${update.versionName}")
                .setDescription("Downloading app update")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "my-buddy-${update.versionCode}.apk")
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val id = manager.enqueue(request)
            Thread {
                var finished = false
                while (!finished) {
                    val query = DownloadManager.Query().setFilterById(id)
                    manager.query(query).use { cursor ->
                        if (cursor != null && cursor.moveToFirst()) {
                            when (cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))) {
                                DownloadManager.STATUS_SUCCESSFUL -> {
                                    val apk = manager.getUriForDownloadedFile(id)
                                    if (apk != null) (context as? android.app.Activity)?.runOnUiThread {
                                        val install = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(apk, "application/vnd.android.package-archive")
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(install)
                                    }
                                    finished = true
                                }
                                DownloadManager.STATUS_FAILED -> {
                                    (context as? android.app.Activity)?.runOnUiThread {
                                        Toast.makeText(context, "Update download failed. Please try again.", Toast.LENGTH_LONG).show()
                                    }
                                    finished = true
                                }
                            }
                        } else finished = true
                    }
                    if (!finished) Thread.sleep(1000)
                }
            }.start()
        }.onFailure {
            Toast.makeText(context, "Could not start update download.", Toast.LENGTH_LONG).show()
        }
    }
}