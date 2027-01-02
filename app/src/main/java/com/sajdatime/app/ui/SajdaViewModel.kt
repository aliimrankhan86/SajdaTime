package com.sajdatime.app.ui

import com.sajdatime.app.data.placeName
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sajdatime.core.CalcMethod
import com.sajdatime.core.Coordinates
import com.sajdatime.core.DayPrayerTimes
import com.sajdatime.core.EidDay
import com.sajdatime.core.HijriCalendar
import com.sajdatime.core.Madhab
import com.sajdatime.core.NextPrayer
import com.sajdatime.core.Night
import com.sajdatime.core.CurrentWindow
import com.sajdatime.core.DuhaWindow
import com.sajdatime.core.NightTimes
import com.sajdatime.core.PlaceLabelPolicy
import com.sajdatime.core.PrayerEngine
import com.sajdatime.core.PrayerSlot
import com.sajdatime.core.currentForDisplay
import com.sajdatime.core.QiblaEngine
import com.sajdatime.core.QiblaGuidance
import com.sajdatime.core.Sect
import com.sajdatime.app.data.AlertStyle
import com.sajdatime.app.data.BuiltInAdhan
import com.sajdatime.app.ui.theme.ThemeChoice
import com.sajdatime.app.data.AppSettings
import com.sajdatime.app.data.CityLookup
import com.sajdatime.core.CompassAccuracy
import com.sajdatime.app.data.CompassRepository
import com.sajdatime.app.data.LocationRepository
import com.sajdatime.app.data.FirebaseUsageSink
import com.sajdatime.app.data.Permission
import com.sajdatime.app.data.Screen
import com.sajdatime.app.data.SettingsRepository
import com.sajdatime.app.data.SetupStep
import com.sajdatime.app.data.TrackerData
import com.sajdatime.app.data.TrackerFileCodec
import com.sajdatime.app.data.TrackerRepository
import com.sajdatime.core.TickState
import com.sajdatime.core.JamaahPlan
import com.sajdatime.core.JamaahResult
import com.sajdatime.core.JamaahRule
import com.sajdatime.core.DayKind
import com.sajdatime.core.TrackerLogic
import com.sajdatime.app.data.UsageCounts
import com.sajdatime.app.R
import com.sajdatime.app.data.WatchSync
import com.sajdatime.app.notify.DailyRescheduleWorker
import com.sajdatime.app.notify.Notifications
import com.sajdatime.app.notify.PrayerAlarmScheduler
import com.sajdatime.app.pdf.PrayerPdfExporter
import com.sajdatime.app.widget.WidgetUpdater
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** What went wrong while trying to establish a location, if anything. */
enum class LocationProblem {
    PERMISSION_DENIED,
    NO_FIX,
    CITY_NOT_FOUND,
    /** City search failed and the phone has no network: "not found" would be untrue. */
    OFFLINE,
}

/**
 * The result of an export, delivered to the UI once and then cleared.
 *
 * [Failed] exists because the previous version swallowed every export error: the user
 * tapped "Save timetable as PDF", chose a range, and absolutely nothing happened.
 */
/**
 * What happened to a save or load of the prayer record, shown once as a message and then cleared,
 * the same way as [ExportEvent].
 */
sealed interface TrackerEvent {
    data class Saved(val fileName: String) : TrackerEvent
    /** [fasts]: the new fasts to make up number when the file changed it, so a count-only file is not "0 days added". */
    data class Loaded(val days: Int, val fasts: Int? = null) : TrackerEvent
    data object SaveFailed : TrackerEvent
    data class LoadFailed(val tooNew: Boolean) : TrackerEvent
}

/**
 * The prayer record as the Times screen and the history sheet draw it. Present only while the
 * tracker is on, so nothing about it reaches the Times screen otherwise.
 */
data class TrackerState(
    val data: TrackerData,
    val today: LocalDate,
    val streak: Int,
    /**
     * The first day the record covers: days before it are "before tracking began" (no ring, not
     * selectable). Worked out once here, not in a getter: up to 49 rings ask for it on every
     * recomposition, and the screen recomposes each second for the clock (review, 23 Oct 2026).
     */
    val started: LocalDate = today,
) {
    val paused: Boolean get() = TrackerLogic.isPaused(today, data.pauses)

    fun state(date: LocalDate, slot: PrayerSlot, due: Boolean): TickState =
        TrackerLogic.tickState(data.records[date], slot, due, TrackerLogic.isPaused(date, data.pauses))

    fun isPaused(date: LocalDate): Boolean = TrackerLogic.isPaused(date, data.pauses)

    /** What a day's ring shows in the week card and the grid (a rule, so it lives in :core). */
    fun dayKind(date: LocalDate): DayKind = TrackerLogic.dayKind(date, today, started, data.pauses)

    companion object {
        fun build(data: TrackerData, today: LocalDate) = TrackerState(
            data, today, TrackerLogic.streak(data.records, data.pauses, today),
            TrackerLogic.started(data.startedOn, data.records, data.pauses, today),
        )
    }
}

/**
 * What the tracker's controls do, as one parameter rather than eight threaded through every screen.
 * MainActivity binds it to this ViewModel and to the system's save and open dialogs.
 */
interface TrackerActions {
    fun setEnabled(on: Boolean)
    fun setShowStreak(on: Boolean)
    fun tick(date: LocalDate, slot: PrayerSlot, ticked: Boolean)
    fun pause(fromYesterday: Boolean)
    fun resume()
    /** +1 or -1 on the stored number. */
    fun adjustFastsToMakeUp(delta: Int)
    fun save()
    fun load()
    fun delete()
}

/**
 * What the bell on a prayer row and the "Allow notifications" notice do (1.6.0 step 3). MainActivity binds
 * it to this ViewModel and to the system's permission ask.
 */
interface BellActions {
    /** Turns [slot] off in one edit; true if a reminder that would have fired went off with it. */
    suspend fun off(slot: PrayerSlot): Boolean

    /** The user's own tap: on, then, if the phone blocks notifications, the permission door. */
    fun on(slot: PrayerSlot)

    /** Undo: on again, never the door. */
    fun undo(slot: PrayerSlot)

    /** The notice's Allow: the same door the bell opens. */
    fun allow()
    fun dismissNotice()
}

/** What the Jama'ah times screen changes. Bound to this ViewModel by MainActivity. */
interface JamaahActions {
    /** null clears that prayer. */
    fun setRule(slot: PrayerSlot, rule: JamaahRule?)
    fun setJumuah(time: java.time.LocalTime?)
}

sealed interface ExportEvent {
    data class Saved(val fileName: String) : ExportEvent
    data class Share(val uri: Uri) : ExportEvent
    data object Failed : ExportEvent
}

data class UiState(
    val loading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val today: DayPrayerTimes? = null,
    val next: NextPrayer? = null,
    /**
     * The prayer whose window is open right now, or null between sunrise and Dhuhr when
     * none is. Separate from [next] on purpose: they are never the same prayer, and the
     * question "what can I still pray" is not the question "what is coming".
     */
    val current: PrayerSlot? = null,
    val now: Instant = Instant.now(),
    val problem: LocationProblem? = null,
    val resolvingLocation: Boolean = false,
    val exportEvent: ExportEvent? = null,
    /** Device heading in degrees from true north. Null when there is no compass. */
    val compassHeading: Double? = null,
    val compassAccuracy: CompassAccuracy = CompassAccuracy.UNAVAILABLE,
    /** Qibla bearing in degrees from true north. Null until a location is known. */
    val qiblaBearing: Double? = null,
    val qiblaDistanceKm: Double? = null,
    /**
     * The Qibla screen's own reading (LocationRepository.qiblaFix), with its own time. Kept in memory while the app runs, also
     * when the screen closes, and judged by its age (QiblaRules.aged), so reopening points at once. Never saved to disk.
     */
    val qiblaFix: com.sajdatime.app.data.QiblaFix? = null,
    val qiblaFixStatus: QiblaFixStatus = QiblaFixStatus.FINDING,
    /** A search for a reading is running. */
    val qiblaSearching: Boolean = false,
    /**
     * A search since the screen opened ended without a reading good enough to point from. Until a good one comes, automatic
     * retries keep the message that search ended with (review, 30 Dec 2026: it flickered back to "finding" every 5 s).
     */
    val qiblaSearchFailed: Boolean = false,
    /** When (elapsed realtime) the compass last started; its first readings are not called doubtful (QiblaScreen). */
    val compassStartedAt: Long = 0L,
    /** The person chose to point from the saved place after a fresh fix could not be read. This visit only. */
    val qiblaUseSaved: Boolean = false,
    /**
     * When (elapsed realtime) Android took the reading the saved place was last set from in this app session (it can be
     * another app's reading from before the session); null for a searched city or a place set in an earlier session. "Use saved place" is offered while finding only if it is recent
     * (QiblaRules.offersSavedPlace).
     */
    val savedPlaceReadAt: Long? = null,
    val precisePermission: Boolean = false,
    /**
     * Present only while the user's own calendar is inside Ramadan or in the 3 days before it
     * ([com.sajdatime.core.RamadanInfo.showsNotice]). Null the rest of the year, so nothing
     * about Ramadan reaches the Times screen then.
     */
    val ramadan: RamadanState? = null,
    /**
     * The Eid whose day it is on the user's own calendar, or null on every other day. Computed
     * from the same date and the same Islamic date shift as the Home header, so the greeting and
     * the header cannot disagree.
     */
    val eid: EidDay? = null,
    /**
     * Today's jama'ah for each prayer that has one set, already checked against its window
     * ([JamaahPlan]). Empty for everyone who has set none.
     */
    val jamaah: Map<PrayerSlot, JamaahResult> = emptyMap(),
    /** Midnight and the last third of the night now on, or null with the setting off or no usable night. */
    val night: NightTimes? = null,
    /** What the Now row counts to (1.7.0), or null when no prayer is current. */
    val window: CurrentWindow? = null,
    /** The Duha window for today, or null with the row off, a Shia user, or no usable window. */
    val duha: DuhaWindow? = null,
    /** The prayer record, while "My prayers" is on. See [TrackerState]. */
    val tracker: TrackerState? = null,
    /** True when a record exists, even with the tracker off, so Settings can always offer Delete. */
    val trackerHasData: Boolean = false,
    /**
     * The record has been read once. Until then My prayers draws nothing: drawn from the empty
     * record first, every ring would animate up when the real one arrived (no entrance animation).
     */
    val trackerLoaded: Boolean = false,
    val trackerEvent: TrackerEvent? = null,
)

/** Where the Qibla screen's fresh position stands. FINDING is the default so nothing points before the first answer. */
enum class QiblaFixStatus { FINDING, HAVE, FAILED, NOT_ALLOWED }

/** How often the Qibla screen checks whether its reading is still good enough by its age (movement: [QIBLA_MOVE_CHECK_MS]). */
private const val QIBLA_CHECK_MS = 1_000L

/** The next value of [from], or null after [ms]; a value is either returned or still in the channel, never lost (2 Jan 2027). */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
internal suspend fun <T : Any> nextWithin(from: kotlinx.coroutines.channels.ReceiveChannel<T>, ms: Long): T? =
    kotlinx.coroutines.selects.select {
        from.onReceive { it }
        onTimeout(ms) { null }
    }

/** While an arrow shows close to the Kaaba: how long one pass waits for the next GPS reading before looking at the arrow's age (2 Jan 2027). */
private const val QIBLA_LISTEN_MS = 250L

/** From a search's judgement of a reading to the screen's, at most. */
private const val QIBLA_HAND_OVER_MS = 50L

/** After a search that found nothing good enough, the next try starts this much later, quietly. */
private const val QIBLA_RETRY_MS = 5_000L

/** While the reading in hand still points, a quick reading this often checks the phone has not moved beyond it (30 Dec 2026). */
private const val QIBLA_MOVE_CHECK_MS = 5_000L

/** The same check near Makkah, where the position matters most (QiblaRules.approximateCannotPoint). */
private const val QIBLA_MOVE_CHECK_NEAR_MS = 2_000L


class SajdaViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val locationRepository = LocationRepository(application)
    private val cityLookup = CityLookup(application)
    private val compassRepository = CompassRepository(application)
    private val trackerRepository = TrackerRepository(application)

    /**
     * Optional usage counts. [UsageCounts.apply] is the only thing that ever switches
     * Firebase on, and only for a user who opted in. `analytics_allowed` is false in the
     * debug, rtl and sideload builds, so only the shipped release can ever send anything.
     */
    private val usage = UsageCounts(
        sink = FirebaseUsageSink(application),
        allowed = application.resources.getBoolean(R.bool.analytics_allowed),
    )

    /** Sensor collection runs only while the Qibla screen is on-screen. */
    private var compassJob: Job? = null

    /**
     * Declared before `init`: Kotlin runs property initialisers and `init` blocks in file order, and the
     * settings collector in `init` can deliver at once (Main.immediate), calling publishTracker() while a
     * field declared further down is still null. That crashed cold starts on 23 Oct 2026 (HANDOVER §15, 179).
     */
    private var trackerData = TrackerData()

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            var first = true
            settingsRepository.settings.collect { settings ->
                _state.update { it.copy(settings = settings, loading = false) }
                followCompassModel()
                publishTracker()
                // Re-applies the saved choice on every launch. A user who never opted in
                // causes no Firebase call here at all.
                usage.apply(settings.analyticsEnabled)
                recalculate()
                // MainActivity.onResume refreshes the location on every foreground visit —
                // except the first. On a cold start onCreate, onStart and onResume run in
                // one main-thread pass, so this collector has not delivered yet and onResume
                // sees `coordinates == null` and skips. Found on 15 Aug 2026 while verifying
                // the place label: a cold-opened app kept the stored city and only refreshed
                // after being backgrounded once. So the first load does the refresh itself.
                if (first && settings.coordinates != null) refreshLocation()
                first = false
            }
        }
        viewModelScope.launch {
            // The record is read whether or not the tracker is on, so Settings knows there is
            // something to delete; it is only handed to the Times screen while the tracker is on.
            trackerRepository.data.collect { data ->
                trackerData = data
                _state.update { it.copy(trackerLoaded = true) }
                publishTracker()
            }
        }
        startClock()
        DailyRescheduleWorker.enqueue(application)
        Notifications.ensureChannels(application)
    }

    /** Drives the live countdown. One tick per second, only while the app is in memory. */
    private fun startClock() {
        viewModelScope.launch {
            while (true) {
                val now = Instant.now()
                _state.update { it.copy(now = now) }
                val snapshot = _state.value
                // Roll over to the next prayer without a manual refresh.
                val prayerPassed = snapshot.next?.let { !now.isBefore(it.at) } == true
                // And roll over the day, which is *not* the same trigger. Between midnight
                // and Fajr no prayer passes, so on the day-list alone this loop had nothing
                // to fire on: an emulator left open and stepped to 01:00 was still showing
                // the previous day's list, with Maghrib two minutes late. The header was
                // already fixed for this (see hijriToday) and the times were not.
                val dayChanged = snapshot.today
                    ?.let { it.date != LocalDate.now(ZoneId.systemDefault()) } == true
                // Sunrise is a third trigger and it is invisible to the other two. It is
                // not a prayer, so it never appears in `next` and nothing above fires on
                // it — yet it is the exact moment Fajr stops being the prayer you can
                // still pray. Without this the "Now" marker would sit on Fajr all morning
                // and only move when Dhuhr came in, which is the bug the sunrise entry in
                // DayPrayerTimes.ordered exists to prevent and would have been reintroduced
                // here, one layer up, for free.
                val sunrisePassed = snapshot.current == PrayerSlot.FAJR &&
                    snapshot.today?.times?.get(PrayerSlot.SUNRISE)
                        ?.let { !now.isBefore(it) } == true
                // The "time left" line counts to a time that is not always a prayer (Islamic midnight), so it
                // needs its own trigger too, or "Until Islamic midnight" froze at 1m for hours (review, 3 Nov 2026).
                val windowPassed = snapshot.window?.let { !now.isBefore(it.at) } == true
                if (prayerPassed || dayChanged || sunrisePassed || windowPassed) recalculate()
                // My prayers keeps its own day, because with no saved place there is no `today` above
                // and nothing else would roll it over: ticks after midnight went to yesterday (review).
                else if (snapshot.tracker?.let { it.today != LocalDate.now(ZoneId.systemDefault()) } == true) publishTracker()
                delay(1_000)
            }
        }
    }

    // --- location --------------------------------------------------------------------

    fun refreshLocation() {
        viewModelScope.launch {
            _state.update { it.copy(resolvingLocation = true, problem = null) }
            if (!locationRepository.hasPermission()) {
                _state.update {
                    it.copy(resolvingLocation = false, problem = LocationProblem.PERMISSION_DENIED)
                }
                return@launch
            }
            val reading = locationRepository.currentLocation()
            if (reading == null) {
                _state.update {
                    it.copy(resolvingLocation = false, problem = LocationProblem.NO_FIX)
                }
                return@launch
            }
            // The town name is a label, not an input to any calculation, and asking for it
            // can send the approximate position to the phone's geocoding provider (Google,
            // on most phones). So ask only when there is no label yet or the phone has moved
            // far enough that the old one could be wrong, not on every foreground visit.
            // The coordinates themselves are always stored fresh. See PlaceLabelPolicy.
            val coordinates = reading.coordinates
            val before = _state.value.settings
            val city = if (PlaceLabelPolicy.needsNewLabel(before.coordinates, before.cityName, coordinates)) {
                locationRepository.cityName(coordinates)
            } else {
                before.cityName
            }
            settingsRepository.setLocation(coordinates, city)
            _state.update { it.copy(resolvingLocation = false, problem = null, savedPlaceReadAt = reading.atElapsedMs) }
        }
    }

    /** Manual fallback when location permission is declined. Requires internet once. */
    fun searchCity(query: String) {
        viewModelScope.launch {
            _state.update { it.copy(resolvingLocation = true, problem = null) }
            val result = cityLookup.search(query)
            if (result == null) {
                // A null from the lookup means "not found" or "no network", and the second
                // told a user with no data that Lahore does not exist (research F10).
                val problem = if (isOnline()) LocationProblem.CITY_NOT_FOUND else LocationProblem.OFFLINE
                _state.update { it.copy(resolvingLocation = false, problem = problem) }
                return@launch
            }
            settingsRepository.setLocation(result.coordinates, result.city)
            // A searched city is not a reading of where the phone is (QiblaRules.offersSavedPlace).
            _state.update { it.copy(resolvingLocation = false, problem = null, savedPlaceReadAt = null) }
        }
    }

    /**
     * ACCESS_NETWORK_STATE comes in through Firebase's manifest, not ours: WidgetManifestTest
     * pins our own permission list, and the merged one already has it. If it ever goes, this
     * answers "online" and the message falls back to "not found", as before.
     */
    private fun isOnline(): Boolean = runCatching {
        val cm = getApplication<Application>().getSystemService(android.net.ConnectivityManager::class.java)
        @Suppress("DEPRECATION") // activeNetworkInfo is the one call that works back to API 24.
        cm?.activeNetworkInfo?.isConnected == true
    }.getOrDefault(true)

    // --- settings --------------------------------------------------------------------

    /**
     * Applies the choice **before** saving it, so collection is already on by the time the
     * first setup or screen event is logged right after the user taps Yes. The settings
     * flow then reports the same value and [UsageCounts.apply] does nothing.
     */
    fun setAnalyticsEnabled(enabled: Boolean) {
        usage.apply(enabled)
        // The setup location answer came before the consent step (moved there 17 Oct 2026), so it
        // was held and goes now, once, after a yes. ponytail: held in memory only, so a process
        // death between the two loses that one count; nothing else depends on it.
        if (enabled) heldSetupLocation?.let { usage.permission(Permission.LOCATION, it) }
        heldSetupLocation = null
        viewModelScope.launch { settingsRepository.setAnalyticsEnabled(enabled) }
    }

    // Each of these is a no-op unless the user has opted in. See UsageCounts.
    fun recordScreen(screen: Screen) = usage.screen(screen)

    fun recordSetupStep(step: SetupStep) = usage.setupStep(step)

    fun recordPermission(permission: Permission, granted: Boolean) {
        if (permission == Permission.LOCATION && !_state.value.settings.analyticsEnabled) heldSetupLocation = granted
        usage.permission(permission, granted)
    }

    private var heldSetupLocation: Boolean? = null

    fun setSect(sect: Sect) = viewModelScope.launch { settingsRepository.setSect(sect) }

    fun setMadhab(madhab: Madhab) = viewModelScope.launch { settingsRepository.setMadhab(madhab) }

    fun setMethod(method: CalcMethod) = viewModelScope.launch { settingsRepository.setMethod(method) }

    /** [style] of null silences that prayer. */
    fun setAlert(slot: PrayerSlot, style: AlertStyle?) =
        viewModelScope.launch { settingsRepository.setAlert(slot, style) }

    fun setAdjustment(slot: PrayerSlot, minutes: Int) =
        viewModelScope.launch { settingsRepository.setAdjustment(slot, minutes) }

    fun setHijriOffsetDays(days: Int) =
        viewModelScope.launch { settingsRepository.setHijriOffsetDays(days) }

    fun resetAdjustments() = viewModelScope.launch { settingsRepository.clearAdjustments() }

    fun setOngoingBadge(enabled: Boolean) =
        viewModelScope.launch { settingsRepository.setOngoingBadge(enabled) }


    fun setAlarmOnApproximateDays(allowed: Boolean) =
        viewModelScope.launch { settingsRepository.setAlarmOnApproximateDays(allowed) }

    fun dismissExactAlarmNotice() =
        viewModelScope.launch { settingsRepository.dismissExactAlarmNotice() }

    fun dismissMethodNotice() =
        viewModelScope.launch { settingsRepository.dismissMethodNotice() }

    suspend fun bellOff(slot: PrayerSlot): Boolean = settingsRepository.bellOff(slot)

    fun bellOn(slot: PrayerSlot) = viewModelScope.launch { settingsRepository.bellOn(slot) }

    fun setNotificationsNoticeDismissed(dismissed: Boolean) =
        viewModelScope.launch { settingsRepository.setNotificationsNoticeDismissed(dismissed) }

    fun setNotificationPermissionAsked() =
        viewModelScope.launch { settingsRepository.setNotificationPermissionAsked(true) }

    fun setRamadanCardEnabled(enabled: Boolean) =
        viewModelScope.launch { settingsRepository.setRamadanCardEnabled(enabled) }

    fun setNightTimesEnabled(enabled: Boolean) =
        viewModelScope.launch { settingsRepository.setNightTimesEnabled(enabled) }

    fun setDuhaEnabled(enabled: Boolean) =
        viewModelScope.launch { settingsRepository.setDuhaEnabled(enabled) }

    fun dismissRamadanNotice(hijriYear: Int) =
        viewModelScope.launch { settingsRepository.dismissRamadanNotice(hijriYear) }

    fun setSuhoorReminderMinutes(minutes: Int) =
        viewModelScope.launch { settingsRepository.setSuhoorReminderMinutes(minutes) }

    fun setSuhoorReminderStyle(style: AlertStyle) =
        viewModelScope.launch { settingsRepository.setSuhoorReminderStyle(style) }

    fun setSuhoorUsesAdhan(adhan: Boolean) =
        viewModelScope.launch { settingsRepository.setSuhoorUsesAdhan(adhan) }

    fun setPrayerReminderMinutes(minutes: Int) =
        viewModelScope.launch { settingsRepository.setPrayerReminderMinutes(minutes) }

    fun setPrayerReminder(slot: PrayerSlot, on: Boolean) =
        viewModelScope.launch { settingsRepository.setPrayerReminder(slot, on) }

    fun dismissEidGreeting(code: Int) =
        viewModelScope.launch { settingsRepository.dismissEidGreeting(code) }

    fun setAlarmRespectsSilent(respects: Boolean) =
        viewModelScope.launch { settingsRepository.setAlarmRespectsSilent(respects) }

    fun setAlarmSound(uri: String) =
        viewModelScope.launch { settingsRepository.setAlarmSound(uri) }

    fun setBuiltInAdhan(adhan: BuiltInAdhan) =
        viewModelScope.launch { settingsRepository.setBuiltInAdhan(adhan) }

    fun setNotificationSound(uri: String) =
        viewModelScope.launch { settingsRepository.setNotificationSound(uri) }

    fun setBuiltInNotificationAdhan(adhan: BuiltInAdhan) =
        viewModelScope.launch { settingsRepository.setBuiltInNotificationAdhan(adhan) }

    fun setJamaahRule(slot: PrayerSlot, rule: JamaahRule?) =
        viewModelScope.launch { settingsRepository.setJamaahRule(slot, rule) }

    fun setJumuah(time: java.time.LocalTime?) =
        viewModelScope.launch { settingsRepository.setJumuah(time) }

    fun setJamaahReminderMinutes(minutes: Int) =
        viewModelScope.launch { settingsRepository.setJamaahReminderMinutes(minutes) }

    fun setFastReminder(kind: com.sajdatime.core.FastKind, on: Boolean) =
        viewModelScope.launch { settingsRepository.setFastReminder(kind, on) }

    fun setAdhkarReminder(enabled: Boolean) =
        viewModelScope.launch { settingsRepository.setAdhkarReminder(enabled) }

    fun setFridayReminder(enabled: Boolean) =
        viewModelScope.launch { settingsRepository.setFridayReminder(enabled) }

    fun setThemeChoice(choice: ThemeChoice) =
        viewModelScope.launch { settingsRepository.setThemeChoice(choice) }

    fun completeOnboarding() = viewModelScope.launch { settingsRepository.completeOnboarding() }

    /**
     * Last resort when neither GPS nor a city search produced a position: fall back to
     * Makkah so the app still works, and flag it so the UI can say so plainly rather
     * than presenting someone else's prayer times as their own.
     */
    fun useDefaultLocation() = viewModelScope.launch {
        settingsRepository.useDefaultLocation()
        _state.update { it.copy(problem = null, resolvingLocation = false) }
    }

    // --- export ----------------------------------------------------------------------

    fun exportPdf(range: PrayerPdfExporter.Range) {
        val settings = _state.value.settings
        val coordinates = settings.coordinates ?: run {
            _state.update { it.copy(exportEvent = ExportEvent.Failed) }
            return
        }
        viewModelScope.launch {
            val event = runCatching {
                // A new exporter each time, not one held by this ViewModel: it pins its language when
                // it is made, and the ViewModel outlives a language change (the screen restarts, the
                // ViewModel does not). Held once, an Arabic PDF came out in Urdu after switching from
                // Urdu (Android 12 emulator, 19 Oct 2026).
                PrayerPdfExporter(getApplication()).export(
                    range = range,
                    coordinates = coordinates,
                    cityName = settings.placeName(com.sajdatime.core.AppLocale.wrap(getApplication())),
                    prefs = settings.calculationPrefs,
                )
            }.fold(
                onSuccess = { outcome ->
                    when (outcome) {
                        is PrayerPdfExporter.Outcome.SavedToDownloads ->
                            ExportEvent.Saved(outcome.fileName)

                        is PrayerPdfExporter.Outcome.ReadyToShare ->
                            ExportEvent.Share(outcome.uri)
                    }
                },
                onFailure = { ExportEvent.Failed },
            )
            _state.update { it.copy(exportEvent = event) }
        }
    }

    fun consumeExportEvent() = _state.update { it.copy(exportEvent = null) }

    // --- my prayers (the tracker) ----------------------------------------------------

    /** Rebuilds the tracker state from the record in hand. Called when the record, the switch or the day changes. */
    private fun publishTracker() {
        val today = LocalDate.now(ZoneId.systemDefault())
        _state.update {
            it.copy(
                tracker = if (it.settings.trackerEnabled) TrackerState.build(trackerData, today) else null,
                trackerHasData = !trackerData.isEmpty,
            )
        }
    }

    fun setTrackerEnabled(enabled: Boolean) =
        viewModelScope.launch {
            if (enabled) trackerRepository.markStarted(LocalDate.now(ZoneId.systemDefault()))
            else trackerRepository.clearStartIfEmpty()
            settingsRepository.setTrackerEnabled(enabled)
        }

    fun setTrackerShowStreak(show: Boolean) =
        viewModelScope.launch { settingsRepository.setTrackerShowStreak(show) }

    fun tick(date: LocalDate, slot: PrayerSlot, ticked: Boolean) =
        viewModelScope.launch { trackerRepository.setTicked(date, slot, ticked) }

    /** Today, or yesterday for someone who notices a day late. Nothing further back (Ali, 16 Oct 2026). */
    fun pauseTracker(fromYesterday: Boolean) = viewModelScope.launch {
        val today = LocalDate.now(ZoneId.systemDefault())
        trackerRepository.pause(if (fromYesterday) today.minusDays(1) else today)
    }

    fun resumeTracker() =
        viewModelScope.launch { trackerRepository.resume(LocalDate.now(ZoneId.systemDefault())) }

    fun adjustFastsToMakeUp(delta: Int) {
        viewModelScope.launch { trackerRepository.adjustFastsToMakeUp(delta) }
    }

    fun deleteTracker() = viewModelScope.launch { trackerRepository.deleteAll() }

    fun trackerFileName(): String = TrackerFileCodec.fileName(LocalDate.now(ZoneId.systemDefault()))

    /** Writes the record to the file the person chose in the system's save dialog. */
    fun saveTrackerTo(uri: Uri) = viewModelScope.launch {
        val app = getApplication<Application>()
        val event = runCatching {
            withContext(Dispatchers.IO) {
                val text = TrackerFileCodec.encode(trackerRepository.current(), LocalDate.now(ZoneId.systemDefault()))
                app.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(text.toByteArray()) }
            }
            TrackerEvent.Saved(uri.lastPathSegment?.substringAfterLast('/') ?: trackerFileName())
        }.getOrDefault(TrackerEvent.SaveFailed)
        _state.update { it.copy(trackerEvent = event) }
    }

    /** Reads a saved file and adds it to the record. Never removes anything already here. */
    fun loadTrackerFrom(uri: Uri) = viewModelScope.launch {
        val app = getApplication<Application>()
        val event = runCatching {
            val text = withContext(Dispatchers.IO) {
                app.contentResolver.openInputStream(uri)!!.use { String(it.readNBytesCompat(MAX_TRACKER_FILE_BYTES)) }
            }
            val result = trackerRepository.merge(TrackerFileCodec.decode(text))
            TrackerEvent.Loaded(result.daysAdded + result.daysUpdated, result.fasts)
        }.getOrElse { e -> TrackerEvent.LoadFailed(tooNew = (e as? TrackerFileCodec.Unreadable)?.tooNew == true) }
        _state.update { it.copy(trackerEvent = event) }
    }

    fun consumeTrackerEvent() = _state.update { it.copy(trackerEvent = null) }

    // --- qibla -----------------------------------------------------------------------

    /**
     * Starts or stops sensor collection as the Qibla screen comes and goes. The
     * magnetometer is not free, so it is never left running behind other screens.
     */
    fun setQiblaVisible(visible: Boolean) {
        qiblaVisible = visible
        compassJob?.cancel()
        compassJob = null

        val coordinates = _state.value.settings.coordinates
        if (!visible || coordinates == null) {
            qiblaFixJob?.cancel()
            // The reading is kept in memory and judged by its age next time (30 Dec 2026), so reopening points at once; near
            // Makkah it is dropped (closedQibla).
            // "Use saved place" and how the last search ended are for this visit only, so the next opening does not flash
            // an old "could not read" before its own search starts (review, 30 Dec 2026).
            noteQiblaDrop()
            _state.update { it.copy(compassHeading = null, qiblaUseSaved = false).closedQibla() }
            return
        }
        qiblaOpenedAt = android.os.SystemClock.elapsedRealtime()
        // Before the compass check: a phone with no compass still shows the written bearing, which needs a good position too.
        refreshQiblaFixIfNeeded(force = true)

        if (!compassRepository.hasCompass()) {
            _state.update {
                it.copy(compassHeading = null, compassAccuracy = CompassAccuracy.UNAVAILABLE)
            }
            return
        }

        startCompass(qiblaPlace() ?: coordinates)
    }

    /**
     * Where the Qibla screen points from: its own reading while that is usable, otherwise the saved place. The compass
     * takes its declination and its field check from here too, so the heading and the bearing come from one place. Since
     * 1.8.3 they could differ: the bearing came from the fresh reading, the declination from the saved place, which after
     * travel can still be the last city (on the emulator 2.3° apart, London read and Makkah saved, 30 Dec 2026).
     */
    private fun qiblaPlace(): Coordinates? =
        com.sajdatime.app.ui.qibla.QiblaRules.usable(_state.value.qiblaFix, android.os.SystemClock.elapsedRealtime())?.coordinates
            ?: _state.value.settings.coordinates

    /** The place the running compass took its model from. */
    private var compassModelAt: Coordinates? = null

    /** Starts the compass again from where the screen now points from, after a real move only (both change by about a degree per 100 km). */
    private fun followCompassModel() {
        val model = compassModelAt ?: return
        val now = qiblaPlace() ?: return
        if (compassJob?.isActive == true && QiblaEngine.distanceKm(model, now) > 50.0) startCompass(now)
    }

    private fun startCompass(at: Coordinates) {
        compassJob?.cancel()
        compassModelAt = at
        _state.update {
            it.copy(compassHeading = null, compassAccuracy = CompassAccuracy.UNKNOWN, compassStartedAt = android.os.SystemClock.elapsedRealtime())
        }
        compassJob = viewModelScope.launch {
            compassRepository.headings(at).collect { reading ->
                _state.update {
                    it.copy(
                        // UNAVAILABLE carries a placeholder heading of zero. Passing that
                        // through would draw a needle and say "turn right 143 degrees"
                        // off a reading that does not exist; null makes the Qibla screen
                        // fall back to the written bearing instead.
                        compassHeading = reading.trueHeading
                            .takeIf { reading.accuracy != CompassAccuracy.UNAVAILABLE },
                        compassAccuracy = reading.accuracy,
                    )
                }
            }
        }
    }

    private var qiblaFixJob: Job? = null

    /**
     * When the Qibla screen last closed with a reading dropped near Makkah (QiblaRules.keptOnClose). The next search takes no
     * reading from before it (final review, 30 Dec 2026): Android's last known GPS position still holds the dropped reading
     * and would point the old arrow again at once after a taxi ride.
     */
    private var qiblaDroppedAt = 0L

    /**
     * When the Qibla screen last opened, or came back to the front (31 Dec 2026; first set when this view model, in effect
     * the app, started): near Makkah no cached reading from before it is used either. The app may have stayed open with the
     * screen closed while another app took a GPS reading in a taxi; the drop time ([qiblaDroppedAt]) does not cover that.
     * Also set when the saved place changes with the screen open (MainScaffold keys the visibility effect on it).
     */
    private var qiblaOpenedAt = android.os.SystemClock.elapsedRealtime()

    private fun noteQiblaDrop() {
        val fix = _state.value.qiblaFix
        if (fix != null && com.sajdatime.app.ui.qibla.QiblaRules.keptOnClose(fix) == null) {
            qiblaDroppedAt = android.os.SystemClock.elapsedRealtime()
        }
    }
    private var qiblaVisible = false

    /** The last reading that pointed the way in this app session, in memory only (QiblaRules.confirm). */
    private var qiblaAnchor: com.sajdatime.app.data.QiblaFix? = null

    /**
     * Judged as the screen judges it (QiblaRules.usable): with its age, so an old reading is never trusted beyond what it
     * can still promise, and only if it holds for its lead from when the screen took it; null when it counts as none.
     */
    private fun qiblaVerdict(f: com.sajdatime.app.data.QiblaFix, nowMs: Long = android.os.SystemClock.elapsedRealtime()) =
        com.sajdatime.app.ui.qibla.QiblaRules.usable(f, nowMs)?.let { QiblaGuidance.verdict(it.coordinates, it.accuracyM, f.precise, f.precise) }

    /**
     * Keeps a good position for the Qibla while its screen is open and the app is in front (Ali, 30 Dec 2026: everyday use
     * without waiting, messages only when it is really hard; design by Fable):
     * - The reading from before (kept in memory) and what the phone already knows point at once when, with their age,
     *   they are still good enough. In everyday use that is the case: nothing to wait for, nothing to read.
     * - Close to the Kaaba (QiblaRules.closeIn) the GPS is listened to while the screen is open, and each reading may keep the arrow or show a move
     *   (QiblaRules.arrowAfter, 2 Jan 2027). Elsewhere a new reading is taken only when the one in hand would stop
     *   being good enough within its lead (QiblaRules.leadMs), so the hand does not drop out on the way,
     *   and never again far away until it has aged past use. The screen points from a reading only if it holds that long
     *   (QiblaRules.usable): a steady arrow or the notice, never a flash.
     * - While a search runs with nothing to point from, the screen stays quiet for a moment, then says it is finding the
     *   position. After a failed search it tries again every [QIBLA_RETRY_MS], quietly, and the screen keeps saying how
     *   that search ended ([UiState.qiblaSearchFailed]).
     * - The GPS starts at once only near Makkah, where an approximate reading cannot point; elsewhere only if the ordinary
     *   reading falls short (review, 30 Dec 2026, restoring review round 3), so far away nothing precise is read.
     * - Without location permission (a searched city) there is nothing to read, and the saved place is judged with an
     *   unknown accuracy. Stopped when the app goes to the background. Nothing is saved.
     */
    fun refreshQiblaFixIfNeeded(force: Boolean = false) {
        _state.value.settings.coordinates ?: return
        _state.update { it.copy(precisePermission = locationRepository.hasPrecisePermission()) }
        if (!locationRepository.hasPermission()) {
            qiblaFixJob?.cancel()
            qiblaAnchor = null
            _state.update { it.copy(qiblaFix = null, qiblaSearching = false, qiblaFixStatus = QiblaFixStatus.NOT_ALLOWED) }
            return
        }
        if (!force && qiblaFixJob?.isActive == true) return
        qiblaFixJob?.cancel()
        // Started by the person (opening, Try again, an answer to the precise location question): a fresh search, so the screen
        // says it is finding, not how the last one ended (second review, 30 Dec 2026). A reading that still holds is not
        // read again: Try again is offered only when none does.
        _state.update {
            it.copy(
                qiblaSearchFailed = false,
                qiblaFixStatus = if (it.qiblaFixStatus == QiblaFixStatus.FAILED) QiblaFixStatus.FINDING else it.qiblaFixStatus,
            )
        }
        qiblaFixJob = viewModelScope.launch {
            var lastFailed = false
            var lastMoveCheck = 0L
            var movedAt = 0L
            var movedFrom: com.sajdatime.app.data.QiblaFix? = null
            var movedTo: com.sajdatime.app.data.QiblaFix? = null
            // Close to the Kaaba (QiblaRules.closeIn) the GPS is listened to for as long as the screen is open (2 Jan 2027). A child of this job, so it ends with
            // it: screen closed, app in the background, phone screen off.
            // Every reading is looked at, in order: with only the newest kept, one that disagreed could be overwritten unseen.
            val gpsReadings = kotlinx.coroutines.channels.Channel<com.sajdatime.app.data.QiblaFix>(64, kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST)
            var gpsListening: Job? = null
            var lastReading: com.sajdatime.app.data.QiblaFix? = null
            while (true) {
                val now = android.os.SystemClock.elapsedRealtime()
                val held = _state.value.qiblaFix
                lastReading = held ?: lastReading
                val heldVerdict = held?.let { qiblaVerdict(it, now) }
                if (com.sajdatime.app.ui.qibla.QiblaRules.listensOn(lastReading, _state.value.settings.coordinates, heldVerdict == QiblaGuidance.Verdict.AT_HARAM)) {
                    if (gpsListening == null) gpsListening = launch { locationRepository.qiblaGpsReadings().collect { gpsReadings.trySend(it) } }
                } else {
                    gpsListening?.cancel()
                    gpsListening = null
                }
                if (heldVerdict == QiblaGuidance.Verdict.SHOW && gpsListening?.isActive == true && locationRepository.gpsIsOn()) {
                    // An arrow close to the Kaaba: each GPS reading may keep it, or takes it away at once (QiblaRules.arrowAfter). With none left to
                    // keep it, it ends by its age, and the search below starts at once. With the GPS switched off, or not to be listened to, the checks further down look
                    // at the network instead, as before: nothing would come here, and a real move would go unseen.
                    val showing = held
                    // select, not withTimeoutOrNull around receive: that one can lose a reading that comes as the time runs out.
                    val here = nextWithin(gpsReadings, QIBLA_LISTEN_MS) ?: continue
                    val kept = com.sajdatime.app.ui.qibla.QiblaRules.arrowAfter(showing, here, android.os.SystemClock.elapsedRealtime())
                    if (kept == null) {
                        // Newer than this one, wherever it lies: the reading that took the arrow away may be a stray, so it does not itself
                        // start the next one. With its own time as the floor Android's memory handed it straight back.
                        movedAt = here.atElapsedMs + 1
                        movedFrom = showing
                        movedTo = here
                        lastReading = here
                        _state.update { it.copy(qiblaFix = null, qiblaFixStatus = QiblaFixStatus.FINDING) }
                    } else if (kept !== showing) {
                        qiblaAnchor = kept
                        _state.update { it.copy(qiblaFix = kept) }
                        followCompassModel()
                    }
                    continue
                }
                val holds = held != null && com.sajdatime.app.ui.qibla.QiblaRules.holds(held, now)
                if (holds) {
                    // Still look where the phone is, within QiblaRules.MOVE_CHECK_RADIUS_M of the Kaaba (30 Dec 2026): the ageing
                    // assumes walking pace for a minute, so with the screen open in a car or on the train an instant jump left
                    // the old arrow 59° wrong. A newer reading that does not agree (QiblaRules.movedAway) drops the arrow at
                    // once, and the search below ignores what the phone knew before that reading.
                    val h = held
                    if (com.sajdatime.app.ui.qibla.QiblaRules.checksMovement(h.coordinates)) {
                        // Near Makkah every 2 s (close to the Kaaba with an arrow every GPS reading is looked at, above), where 5 s in a car is 100 m and up to 5° by the Haram; every 5 s further out.
                        val near = com.sajdatime.app.ui.qibla.QiblaRules.approximateCannotPoint(h.coordinates)
                        if (now - lastMoveCheck >= if (near) QIBLA_MOVE_CHECK_NEAR_MS else QIBLA_MOVE_CHECK_MS) {
                            lastMoveCheck = now
                            val here = locationRepository.qiblaCheck(gps = near, newerThanMs = h.atElapsedMs)
                            if (here != null && com.sajdatime.app.ui.qibla.QiblaRules.movedAway(h, here)) {
                                // Driven in to within 3 km of the Kaaba, where one reading alone starts no arrow: the car takes it along. Never by a network
                                // reading: moved away, yet allowed by its speed, is only possible with one, and only the GPS gives one.
                                val along = if (near && com.sajdatime.app.ui.qibla.QiblaRules.closeIn(here.coordinates)) {
                                    com.sajdatime.app.ui.qibla.QiblaRules.carried(here, h, android.os.SystemClock.elapsedRealtime())
                                } else null
                                if (along != null) {
                                    qiblaAnchor = along
                                    _state.update { it.copy(qiblaFix = along) }
                                    followCompassModel()
                                    continue
                                }
                                movedAt = here.atElapsedMs
                                movedFrom = h
                                movedTo = here
                                _state.update { it.copy(qiblaFix = null, qiblaFixStatus = QiblaFixStatus.FINDING) }
                                continue
                            }
                        }
                    }
                    kotlinx.coroutines.delay(QIBLA_CHECK_MS)
                    continue
                }
                val anchor = qiblaAnchor?.takeIf { now - it.atElapsedMs < com.sajdatime.app.ui.qibla.QiblaRules.ANCHOR_MAX_MS }
                // Only a usable reading counts: a Makkah reading still in memory after the flight home must not start the GPS.
                val nearMakkah = listOfNotNull(_state.value.settings.coordinates, com.sajdatime.app.ui.qibla.QiblaRules.usable(held, now)?.coordinates).any {
                    com.sajdatime.app.ui.qibla.QiblaRules.approximateCannotPoint(it)
                }
                _state.update {
                    it.copy(
                        qiblaSearching = true,
                        qiblaFixStatus = if (it.qiblaFix == null && !lastFailed) QiblaFixStatus.FINDING else it.qiblaFixStatus,
                        precisePermission = locationRepository.hasPrecisePermission(),
                    )
                }
                fun keep(reading: com.sajdatime.app.data.QiblaFix?) = _state.update { s ->
                    val t = android.os.SystemClock.elapsedRealtime()
                    // A new reading is judged as taken now, so it points only if it holds for its lead (QiblaRules.usable);
                    // the one in hand keeps its own start, so a rough newcomer that agrees with it cannot knock a good arrow
                    // off (QiblaRules.keptFix; one that disagrees does, on purpose: the person may have moved).
                    val entering = reading?.copy(heldFromMs = t)
                    val kept = com.sajdatime.app.ui.qibla.QiblaRules.keptFix(entering, s.qiblaFix, t, com.sajdatime.app.ui.qibla.QiblaRules.SHOWN_MAX_MS) {
                        qiblaVerdict(it, t) == QiblaGuidance.Verdict.SHOW
                    }
                    val points = kept?.let { qiblaVerdict(it, t) }
                    if (points == QiblaGuidance.Verdict.SHOW) qiblaAnchor = kept
                    s.copy(
                        qiblaFix = kept,
                        qiblaFixStatus = if (kept != null) QiblaFixStatus.HAVE else s.qiblaFixStatus,
                        // A reading that points ends the last failure: if it ages out before this search ends, the screen
                        // says it is finding again, not "could not read" (second review, 30 Dec 2026).
                        qiblaSearchFailed = s.qiblaSearchFailed && points != QiblaGuidance.Verdict.SHOW && points != QiblaGuidance.Verdict.AT_HARAM,
                    )
                }.also { followCompassModel() }
                // "Good enough" also stops the search at the Haram, where nothing will ever be good enough for a hand, so the
                // GPS is not kept running there (review round 4). Judged by the same rule as `holds` (review, 30 Dec 2026):
                // judged at now, the phone's cached copy of the reading in hand ended the search at once, and the loop came
                // straight back to it without ever suspending, freezing the screen for up to 8 s.
                // With a little to spare (QIBLA_HAND_OVER_MS, 2 Jan 2027): one that holds by its last few milliseconds ended the search and then
                // did not show, so a next one was waited for 5 s.
                val fix = locationRepository.qiblaFix(
                    anchor = anchor,
                    gpsAtOnce = nearMakkah,
                    goodEnough = { f -> com.sajdatime.app.ui.qibla.QiblaRules.holds(f, android.os.SystemClock.elapsedRealtime() + QIBLA_HAND_OVER_MS) },
                    onReading = ::keep,
                    notBeforeMs = maxOf(movedAt, qiblaDroppedAt),
                    nearMakkahNotBeforeMs = qiblaOpenedAt,
                    rejects = { r ->
                        val from = movedFrom
                        val to = movedTo
                        from != null && to != null && com.sajdatime.app.ui.qibla.QiblaRules.backAtOld(from, to, r)
                    },
                )
                keep(fix)
                val good = _state.value.qiblaFix?.let {
                    qiblaVerdict(it).let { v -> v == QiblaGuidance.Verdict.SHOW || v == QiblaGuidance.Verdict.AT_HARAM }
                } == true
                lastFailed = !good
                // A good reading after the move: the guard against the old place has done its work.
                if (good) {
                    movedFrom = null
                    movedTo = null
                }
                _state.update {
                    it.copy(
                        qiblaSearching = false,
                        qiblaSearchFailed = !good,
                        qiblaFixStatus = if (it.qiblaFix == null) QiblaFixStatus.FAILED else QiblaFixStatus.HAVE,
                    )
                }
                // Always a pause before the next pass, so this loop can never spin on the main thread (review, 30 Dec 2026). With
                // the GPS listened to close to the Kaaba it is short: the next reading has to find an arrow to keep.
                kotlinx.coroutines.delay(if (!good) QIBLA_RETRY_MS else if (gpsListening?.isActive == true) QIBLA_LISTEN_MS else QIBLA_CHECK_MS)
            }
        }
    }

    /** "Use saved place" on the Qibla screen after a fresh fix could not be read. */
    fun useSavedQiblaPlace() = _state.update { it.copy(qiblaUseSaved = true) }

    /** From MainActivity's onStart and onStop: the compass and the Qibla fix run only while the app is in front. */
    fun setAppInForeground(inFront: Boolean) {
        if (!qiblaVisible) return
        if (inFront) {
            setQiblaVisible(true)
        } else {
            compassJob?.cancel()
            qiblaFixJob?.cancel()
            // Back in front the phone may be somewhere else (a taxi across Makkah): near Makkah the reading is dropped
            // (closedQibla), elsewhere kept and judged by its age; a "use saved place" choice is not kept (review round 3).
            noteQiblaDrop()
            _state.update { it.copy(compassHeading = null, qiblaUseSaved = false).closedQibla() }
        }
    }

    private fun UiState.closedQibla(): UiState {
        // Near Makkah the reading is not carried past a closed screen or the background (QiblaRules.keptOnClose, review of
        // fab53b0); the anchor (qiblaAnchor) is kept, so a hotel guest's next opening still confirms quickly.
        val kept = com.sajdatime.app.ui.qibla.QiblaRules.keptOnClose(qiblaFix)
        return copy(
            qiblaFix = kept,
            qiblaSearching = false,
            qiblaSearchFailed = false,
            qiblaFixStatus = when {
                qiblaFixStatus == QiblaFixStatus.FAILED -> QiblaFixStatus.FINDING
                kept == null && qiblaFixStatus == QiblaFixStatus.HAVE -> QiblaFixStatus.FINDING
                else -> qiblaFixStatus
            },
        )
    }

    override fun onCleared() {
        super.onCleared()
        compassJob?.cancel()
        qiblaFixJob?.cancel()
    }

    // --- recalculation ---------------------------------------------------------------

    /**
     * Recomputes today's times and the next prayer, then republishes alarms and the
     * badge so a settings change takes effect immediately rather than at the next tick.
     */
    private suspend fun recalculate() {
        val settings = _state.value.settings
        val coordinates: Coordinates = settings.coordinates ?: run {
            _state.update { it.copy(today = null, next = null, current = null, ramadan = null, eid = null, jamaah = emptyMap(), night = null, window = null, duha = null) }
            // The "open SajdaTime to set a location" widget still follows a Theme change (19 Oct 2026).
            withContext(Dispatchers.Default) { WidgetUpdater.refreshAll(getApplication<Application>(), settings) }
            return
        }

        val zone = ZoneId.systemDefault()
        val now = Instant.now()

        val computed = withContext(Dispatchers.Default) {
            val today = PrayerEngine.compute(coordinates, LocalDate.now(zone), settings.calculationPrefs)
            val next: NextPrayer = PrayerEngine.nextPrayer(coordinates, settings.calculationPrefs, now, zone)
            // Before today's Fajr the engine's current prayer is yesterday's Isha, which the list (today's times)
            // would mark with a time about 17 hours away. Nothing is Now until Fajr starts (4 Nov 2026, review).
            val current = PrayerEngine.currentPrayer(coordinates, settings.calculationPrefs, now, zone)
                ?.let { currentForDisplay(it, now, today.times.getValue(PrayerSlot.FAJR)) }
            // Built from the same `today` the list shows, so the card cannot disagree with it.
            // Recomputed on every trigger that already exists: Fajr and Maghrib are prayers, so
            // the phase changes exactly when `next` rolls over, and the date change tick covers
            // midnight. No new timer.
            val ramadan = RamadanState.build(coordinates, settings.calculationPrefs, today)
            val eid = HijriCalendar.eidOn(today.date, settings.calculationPrefs.hijriOffset)
            val jamaah = JamaahPlan.on(today, zone, settings.jamaah)
            val night = if (settings.nightTimesEnabled) Night.at(coordinates, settings.calculationPrefs, now, zone) else null
            val window = CurrentWindow.at(coordinates, settings.calculationPrefs, now, zone, settings.nightTimesEnabled)
            // Sunni only: classical Shia scholars hold Duha is not legislated, so the app does not take a side (Fable, B).
            val duha = if (settings.duhaEnabled && settings.calculationPrefs.sect == Sect.SUNNI) {
                DuhaWindow.of(today.times[PrayerSlot.SUNRISE], today.times[PrayerSlot.DHUHR], today.approximated)
            } else {
                null
            }
            Computed(today, next, current, ramadan, eid, jamaah, night, window, duha)
        }

        publishTracker()
        _state.update {
            it.copy(
                today = computed.today,
                next = computed.next,
                current = computed.current,
                ramadan = computed.ramadan,
                eid = computed.eid,
                jamaah = computed.jamaah,
                night = computed.night,
                window = computed.window,
                duha = computed.duha,
                now = now,
                qiblaBearing = QiblaEngine.bearingToKaaba(coordinates),
                qiblaDistanceKm = QiblaEngine.distanceToKaabaKm(coordinates),
            )
        }

        withContext(Dispatchers.Default) {
            val context = getApplication<Application>()
            val latest = PrayerAlarmScheduler.rescheduleAndRefresh(context, settings)
            WatchSync.publish(context, latest)
        }
    }

    /**
     * Redraws the home screen widgets from the settings in hand. Called when the app comes to the
     * foreground, which is also when a language chosen in the picker has finished taking effect (the
     * activity is recreated with the new resources first), so the widgets change language with the app.
     */
    fun refreshWidgets() {
        viewModelScope.launch(Dispatchers.Default) {
            WidgetUpdater.refreshAll(getApplication<Application>(), _state.value.settings)
        }
    }
}

/** Ten years of ticks is under 100 KB; anything far larger is not a SajdaTime file. */
private const val MAX_TRACKER_FILE_BYTES = 2 * 1024 * 1024

/** InputStream.readNBytes is API 33; this reads at most [max] bytes on every version. */
private fun java.io.InputStream.readNBytesCompat(max: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (out.size() < max) {
        val n = read(buffer, 0, minOf(buffer.size, max - out.size()))
        if (n < 0) break
        out.write(buffer, 0, n)
    }
    return out.toByteArray()
}

/** One recalculation's results, carried out of the background block together. */
private data class Computed(
    val today: DayPrayerTimes,
    val next: NextPrayer,
    val current: PrayerSlot?,
    val ramadan: RamadanState?,
    val eid: EidDay?,
    val jamaah: Map<PrayerSlot, JamaahResult>,
    val night: NightTimes?,
    val window: CurrentWindow?,
    val duha: DuhaWindow?,
)
