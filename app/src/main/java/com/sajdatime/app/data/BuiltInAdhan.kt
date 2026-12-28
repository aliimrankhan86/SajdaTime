package com.sajdatime.app.data

import androidx.annotation.StringRes
import com.sajdatime.app.R
import com.sajdatime.core.Sect

/**
 * The adhan recordings that ship inside the app (1.5.0, owner decisions 17 Oct 2026), one per school,
 * offered as an alarm sound. Sources, licences and hashes: docs/licences/ADHAN.md.
 *
 *  - [ADHAN], Sunni: "Beautiful adhan.ogg", CC0, recorded by its uploader. The owner listened and
 *    approved it.
 *  - [SHIA_ADHAN], Shia: "AzaanMaahur.ogg", CC BY-SA 4.0, sung by its uploader, Saeed
 *    Hatamzadeh-Varmazyar. Checked by transcription (whisper.cpp, medium model) to be a complete Shia
 *    adhan in order: "ashhadu anna aliyyan waliyyullah", "hayya ala khayr al-amal" twice, closing
 *    "la ilaha illallah" twice. Studio clean (noise floor about -92 dB, no clipping). CC BY-SA needs the
 *    credit and a link to the licence, which About gives.
 *
 * Since 7 Nov 2026 both files are SHORTENED copies (Sunni 1.75x, Shia pauses cut then 1.5x, Ali's choice
 * after listening); About says so, and the Shia copy stays CC BY-SA. Method: docs/licences/ADHAN.md.
 *
 * 1.8.3 (Ali, 28 Dec 2026): two more for Sunni users, from his own recording at Masjid an-Nabawi (Isha, 28 Dec
 * 2026, his S23): [MADINAH], the full adhan cleaned and 1.8x (110 s), and [TAKBIR], its first "Allahu Akbar,
 * Allahu Akbar" alone (9 s) for people who want a short sound. The takbir is offered to BOTH schools (Ali, 28 Dec
 * 2026): the words open the Sunni and the Shia adhan alike. The full Madinah adhan stays Sunni only, as the Shia adhan
 * differs. Ali decided to include them knowing the
 * voice is the muezzin's and the November permission email is unanswered. Method: docs/licences/ADHAN.md.
 * Each school's own full adhan stays first in its list: it is what the suhoor reminder and a change of school use.
 *
 * Each school sees only its own. Do not add a recording without a licence
 * that allows it in an app, checked on its source page, and without the owner's approval: he listened
 * to the Sunni one; for the Shia one he delegated the choice ("use the best possible, high quality and
 * free to use adhans", 17 Oct 2026), so it was checked by transcription and measurement, and he ruled
 * that no listening check is needed. Sources already rejected are in HANDOVER §11.
 *
 * A choice is stored as an ordinary sound address, `android.resource://<package>/raw/<name>`, in
 * the same setting as a phone sound, so the alarm channel, Do Not Disturb, "Play on silent", volume
 * and dismissing all work exactly as they do for a phone sound: the channel id is a hash of the
 * address (Notifications.alarmChannelId), so a new choice is a new channel, the existing pattern.
 * By name, not by resource id, because ids move between builds and the address is persisted. The
 * names are kept from resource shrinking by res/raw/keep.xml, since only this string refers to them.
 */
enum class BuiltInAdhan(val resourceName: String, @StringRes val labelRes: Int, val sects: Set<Sect>) {
    ADHAN("adhan", R.string.adhan_builtin, setOf(Sect.SUNNI)),
    SHIA_ADHAN("adhan_shia", R.string.adhan_builtin, setOf(Sect.SHIA)),
    MADINAH("adhan_madinah", R.string.adhan_madinah, setOf(Sect.SUNNI)),
    TAKBIR("adhan_takbir", R.string.adhan_takbir, setOf(Sect.SUNNI, Sect.SHIA)),
    ;

    fun uri(packageName: String): String = "android.resource://$packageName/raw/$resourceName"

    companion object {
        /** The built-in adhan [uri] points at, or null for a phone sound or the default. */
        fun of(uri: String): BuiltInAdhan? =
            entries.firstOrNull { uri.startsWith("android.resource://") && uri.endsWith("/raw/${it.resourceName}") }

        /** The built-in adhans a user of [sect] is offered. */
        fun forSect(sect: Sect): List<BuiltInAdhan> = entries.filter { sect in it.sects }
    }
}

/**
 * The alarm sound after a change of school. A built-in adhan chosen under the old school becomes the
 * new school's adhan: the person asked for "the adhan", not for one school's recording. If the new
 * school had none it would fall back to the phone sound chosen before it, or the default. Anything else
 * is left exactly as it was. Pure, so it is tested.
 */
internal fun alarmSoundForSect(sect: Sect, current: String, phoneSound: String, packageName: String): String {
    val chosen = BuiltInAdhan.of(current) ?: return current
    // Offered to the new school too (the short takbir): keep it, the person asked for a short sound.
    if (sect in chosen.sects) return current
    return BuiltInAdhan.forSect(sect).firstOrNull()?.uri(packageName) ?: phoneSound
}
