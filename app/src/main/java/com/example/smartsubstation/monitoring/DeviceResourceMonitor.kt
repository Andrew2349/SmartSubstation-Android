
package com.example.smartsubstation.monitoring

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.app.ActivityManager
import android.os.BatteryManager
import android.os.Debug
import android.os.Process
import java.io.File

data class ResourceInfo(
    val cpu: Float,
    val memory: Float,
    val battery: Float
)

class DeviceResourceMonitor(private val context: Context) {

    fun readResources(): ResourceInfo {
        val activityManager =
            context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val memory = if (memoryInfo.totalMem > 0) {
            ((memoryInfo.totalMem - memoryInfo.availMem).toFloat() /
                    memoryInfo.totalMem * 100f).coerceIn(0f, 100f)
        } else 0f

        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1

        val battery = if (level >= 0 && scale > 0) {
            level.toFloat() / scale * 100f
        } else 0f

        val cpu = readCpuUsage()

        return ResourceInfo(
            cpu = cpu,
            memory = memory,
            battery = battery
        )
    }

    private fun readCpuUsage(): Float {
        return try {
            val stat = File("/proc/stat").readLines().first()
            val values = stat.trim().split(Regex("\\s+")).drop(1).map { it.toLong() }

            val idle = values[3] + (values.getOrNull(4) ?: 0L)
            val total = values.sum()

            val previousTotal = lastTotal
            val previousIdle = lastIdle

            lastTotal = total
            lastIdle = idle

            if (previousTotal == 0L || total <= previousTotal) {
                0f
            } else {
                val totalDiff = total - previousTotal
                val idleDiff = idle - previousIdle

                ((totalDiff - idleDiff).toFloat() / totalDiff * 100f)
                    .coerceIn(0f, 100f)
            }
        } catch (e: Exception) {
            0f
        }
    }

    private var lastTotal = 0L
    private var lastIdle = 0L
}
