package com.sajdatime.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sajdatime.app.data.AlertStyle
import com.sajdatime.app.data.BuiltInAdhan
import com.sajdatime.app.data.SettingsRepository
import com.sajdatime.app.notify.PrayerAlarmReceiver
import com.sajdatime.app.notify.PrayerAlarmScheduler
import com.sajdatime.core.PrayerSlot
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A real prayer alert on a real phone, for a person or a script listening (Ali, 30 Dec 2026: both new adhan sounds as a
 * notification and as an alarm, an alarm with the screen off, alarms under Xiaomi battery saving). Opt in only, with
 * `-e realAlert true`; skipped in every ordinary run so the suite stays silent and changes no settings.
 *
 * It sets the test copy's Asr alert to [AlertStyle] `-e style ALARM|NOTIFICATION` with the sound `-e sound madinah|takbir`,
 * then asks Android's AlarmManager to deliver the app's own prayer alarm (PrayerAlarmReceiver, ACTION_PRAYER) in
 * `-e inSeconds N` (default 60), the same way a scheduled prayer is delivered. It then waits `-e holdSeconds N`: Android
 * force-stops the app when an instrumentation run ends ("finished inst"), which cancels the alarm (found on the Xiaomi,
 * 30 Dec 2026), so the run must outlast the alert and its sound. Whether it played is read from the phone (`dumpsys audio`,
 * `dumpsys notification`). No settings are put back: run it on a test copy only.
 */
@RunWith(AndroidJUnit4::class)
class RealAlertDeviceTest {

    @Test
    fun deliver_a_real_asr_alert_soon() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        assumeTrue("only with -e realAlert true", args.getString("realAlert") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val style = AlertStyle.valueOf(args.getString("style") ?: "ALARM")
        val sound = when (args.getString("sound")) {
            "takbir" -> BuiltInAdhan.TAKBIR
            else -> BuiltInAdhan.MADINAH
        }.uri(context.packageName)
        val seconds = args.getString("inSeconds")?.toLongOrNull() ?: 60L

        val repository = SettingsRepository(context)
        repository.setAlert(PrayerSlot.ASR, style)
        if (style == AlertStyle.ALARM) repository.setAlarmSound(sound) else repository.setNotificationSound(sound)

        val at = System.currentTimeMillis() + seconds * 1_000
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
            .setAction(PrayerAlarmScheduler.ACTION_PRAYER)
            .putExtra(PrayerAlarmScheduler.EXTRA_SLOT, PrayerSlot.ASR.name)
            .putExtra(PrayerAlarmScheduler.EXTRA_AT_MILLIS, at)
        // A request code of its own, so it never replaces one of the app's scheduled prayers.
        val pending = PendingIntent.getBroadcast(context, 7_331, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val manager = context.getSystemService(AlarmManager::class.java)
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(at, pending), pending)
        Thread.sleep((args.getString("holdSeconds")?.toLongOrNull() ?: 0L) * 1_000)
    }
}
