package app.zephium.browser

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import app.zephium.browser.data.ZephiumRepository

class ZephiumApplication : Application() {
    lateinit var repository: ZephiumRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = ZephiumRepository(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val downloadsChannel = NotificationChannel(
                CHANNEL_DOWNLOADS,
                getString(R.string.channel_downloads),
                NotificationManager.IMPORTANCE_LOW,
            )
            val focusChannel = NotificationChannel(
                CHANNEL_FOCUS,
                getString(R.string.channel_focus),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
            manager.createNotificationChannels(listOf(downloadsChannel, focusChannel))
        }
    }

    companion object {
        const val CHANNEL_DOWNLOADS = "zephium_downloads"
        const val CHANNEL_FOCUS = "zephium_focus"
    }
}
