package com.sajdatime.app.ui.settings

import com.sajdatime.app.ui.components.ctaIconButtonColors
import com.sajdatime.app.ui.components.CtaButton
import com.sajdatime.app.data.placeName
import com.sajdatime.app.ui.components.DialogTitle
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.selection.toggleable
import com.sajdatime.app.review.ReviewPrompt
import androidx.compose.ui.text.font.FontWeight
import android.content.Intent
import android.os.Build
import com.sajdatime.app.ui.components.PermissionCard
import com.sajdatime.app.ui.components.rememberGranted
import android.media.RingtoneManager
import androidx.annotation.StringRes
import androidx.core.net.toUri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import com.sajdatime.core.DuhaWindow
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MoreTime
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sajdatime.app.R
import com.sajdatime.app.ui.theme.Space
import com.sajdatime.app.ui.components.UsageCountsConsentDialog
import com.sajdatime.core.CalcMethod
import com.sajdatime.core.CalculationPrefs
import com.sajdatime.core.HijriCalendar
import com.sajdatime.core.Madhab
import com.sajdatime.core.PrayerEngine
import com.sajdatime.core.FastKind
import com.sajdatime.core.PrayerSlot
import com.sajdatime.core.TrackerLogic
import com.sajdatime.core.Sect
import com.sajdatime.core.label
import com.sajdatime.core.labelRes
import com.sajdatime.app.data.AlertStyle
import com.sajdatime.app.data.BuiltInAdhan
import com.sajdatime.app.data.AppSettings
import kotlin.math.abs
import com.sajdatime.app.notify.Notifications
import com.sajdatime.app.notify.PrayerAlarmScheduler
import com.sajdatime.app.ui.TrackerActions
import com.sajdatime.app.ui.JamaahActions
import com.sajdatime.app.ui.components.Notice
import com.sajdatime.app.ui.components.NoticeTone
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.Public
import com.sajdatime.core.DayPrayerTimes
import com.sajdatime.core.JamaahPlan
import com.sajdatime.core.JamaahResult
import com.sajdatime.core.JamaahRule
import com.sajdatime.core.JamaahTimes
import com.sajdatime.core.TRACKED_SLOTS
import com.sajdatime.app.ui.UiState
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Event
import com.sajdatime.app.ui.home.IslamicDatesSheet
import com.sajdatime.app.ui.components.LocationSheet
import com.sajdatime.app.ui.components.MethodChoiceList
import com.sajdatime.app.ui.components.RadioRow
import com.sajdatime.app.ui.onboarding.madhabLabel
import com.sajdatime.app.ui.theme.ThemeChoice
import com.sajdatime.app.ui.theme.sajdaSurface
import java.time.LocalDate
import java.util.Locale
import com.sajdatime.core.AppLocale
import com.sajdatime.core.bidiIsolated
import androidx.compose.runtime.DisposableEffect
import android.os.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import java.time.ZoneId
import java.time.LocalTime
import java.time.Instant
import com.sajdatime.app.notify.TimeFormat
import com.sajdatime.core.AdjustmentFit
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.ExperimentalMaterial3Api
import android.text.format.DateFormat

/**
 * Which chooser is currently open, if any. Only one can be at a time.
 *
 * Not private, because the Times screen can ask for one by name — the "Different from your
 * mosque?" explainer and the far-north method notice both hand the user straight to the
 * chooser that answers them, rather than to the top of Settings with the row left to find.
 * See [SettingsScreen]'s `request` parameter.
 */
enum class SettingsChooser {
    SCHOOL, METHOD, JAMAAH, ADJUSTMENTS, ISLAMIC_DATES, ALERTS, NOTIFICATION_SOUND, ALARM_SOUND, PRAYER_REMINDER, SUHOOR, LOCATION, LANGUAGE, DISCLAIMER, ALERT_CHECK, FAST_REMINDERS,
}

@Composable
fun SettingsScreen(
    state: UiState,
    /**
     * A chooser another screen asked to have opened, consumed once. Held by the scaffold
     * rather than here so it survives the tab switch that delivers it; cleared through
     * [onRequestHandled] so rotating the phone afterwards does not reopen it.
     */
    request: SettingsChooser?,
    onRequestHandled: () -> Unit,
    onSetSect: (Sect) -> Unit,
    onSetMadhab: (Madhab) -> Unit,
    onSetMethod: (CalcMethod) -> Unit,
    onSetAlert: (PrayerSlot, AlertStyle?) -> Unit,
    onSetAdjustment: (PrayerSlot, Int) -> Unit,
    onSetHijriOffset: (Int) -> Unit,
    onResetAdjustments: () -> Unit,
    onSetOngoingBadge: (Boolean) -> Unit,
    onSetRamadanCard: (Boolean) -> Unit,
    onSetNightTimes: (Boolean) -> Unit,
    onSetDuha: (Boolean) -> Unit,
    onSetSuhoorMinutes: (Int) -> Unit,
    onSetSuhoorStyle: (AlertStyle) -> Unit,
    onSetSuhoorAdhan: (Boolean) -> Unit,
    onSetPrayerReminderMinutes: (Int) -> Unit,
    onSetPrayerReminder: (PrayerSlot, Boolean) -> Unit,
    onSetFastReminder: (FastKind, Boolean) -> Unit,
    onSetAdhkar: (Boolean) -> Unit,
    onSetFriday: (Boolean) -> Unit,
    onSetAlarmOnApproximateDays: (Boolean) -> Unit,
    onPickAlarmSound: () -> Unit,
    onPickBuiltInAdhan: (BuiltInAdhan) -> Unit,
    onPickNotificationSound: () -> Unit,
    onPickBuiltInNotificationAdhan: (BuiltInAdhan) -> Unit,
    onSetAlarmRespectsSilent: (Boolean) -> Unit,
    onRefreshLocation: () -> Unit,
    onSearchCity: (String) -> Unit,
    onSetThemeChoice: (ThemeChoice) -> Unit,
    onSetAnalytics: (Boolean) -> Unit,
    tracker: TrackerActions,
    jamaah: JamaahActions,
) {
    val context = LocalContext.current
    var open by rememberSaveable { mutableStateOf<SettingsChooser?>(null) }
    // Turning usage counts ON never flips the switch directly: it opens the full consent text
    // and only a Yes there records the choice. Turning it OFF is a single tap.
    var askingUsageConsent by rememberSaveable { mutableStateOf(false) }
    var trackerDialog by rememberSaveable { mutableStateOf<TrackerDialog?>(null) }
    val settings = state.settings

    // Keyed on the request, so a second identical request after the first was closed still
    // opens it (the scaffold nulls it in between, which is what makes the key change).
    LaunchedEffect(request) {
        if (request != null) {
            open = request
            onRequestHandled()
        }
    }

    // Anything the system is withholding goes at the very top, above the settings
    // themselves. These are not preferences, they are problems, and burying them
    // inside the group they belong to meant nobody found them.
    val exactAllowed by rememberGranted { PrayerAlarmScheduler.canScheduleExact(it) }
    val dndAllowed by rememberGranted { Notifications.hasDndAccess(it) }
    val alertCheck = rememberAlertCheck(settings.usesAlarm)
    val banners: @Composable () -> Unit = {
        // Before Android 12 there is no exact-alarm permission to ask for, so no row.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PermissionCard(
                title = stringResource(R.string.settings_exact_alarms_title),
                body = stringResource(R.string.settings_exact_alarms_brief),
                granted = exactAllowed,
                onClick = { PrayerAlarmScheduler.requestExactAlarmPermission(context) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
        if (settings.usesAlarm) {
            PermissionCard(
                title = stringResource(R.string.settings_dnd_title),
                body = stringResource(R.string.settings_dnd_desc),
                granted = dndAllowed,
                onClick = { Notifications.openDndAccessSettings(context) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
    }

    val prayerTimes = SettingsSection(
        SettingsSectionId.PRAYER_TIMES,
        stringResource(R.string.settings_group_prayer_times),
        listOfNotNull(
            SettingsItem.Link(
                key = "location",
                icon = Icons.Outlined.LocationOn,
                title = stringResource(R.string.settings_location),
                subtitle = settings.placeName(LocalContext.current).ifBlank {
                    stringResource(R.string.location_set_generic)
                },
                onClick = { open = SettingsChooser.LOCATION },
            ),
            SettingsItem.Link(
                key = "school",
                icon = Icons.Outlined.Schedule,
                title = stringResource(R.string.settings_school),
                subtitle = schoolSummary(settings.sect, settings.madhab),
                onClick = { open = SettingsChooser.SCHOOL },
            ),
            SettingsItem.Link(
                key = "method",
                icon = Icons.Outlined.Tune,
                title = stringResource(R.string.settings_method),
                subtitle = if (settings.method == CalcMethod.AUTO) {
                    stringResource(
                        R.string.settings_method_auto,
                        stringResource(PrayerEngine.resolveMethod(settings.calculationPrefs).labelRes),
                    )
                } else {
                    stringResource(settings.method.labelRes)
                },
                onClick = { open = SettingsChooser.METHOD },
            ),
            // 1.6.0, directly above Match your mosque: the congregation time is the other number on a
            // mosque board, and the two rows side by side say which is which.
            SettingsItem.Link(
                key = "jamaah",
                icon = Icons.Outlined.Groups,
                title = stringResource(R.string.settings_jamaah),
                subtitle = if (settings.jamaah.isEmpty) {
                    stringResource(R.string.settings_jamaah_off)
                } else {
                    pluralStringResource(R.plurals.settings_jamaah_count, settings.jamaah.count, settings.jamaah.count)
                },
                onClick = { open = SettingsChooser.JAMAAH },
            ),
            // Last in this group on purpose. The method and school rows above explain the
            // two divergences that have a reason; this one is the catch-all for whatever is
            // left, and offering it first would invite someone to nudge a number when the
            // honest fix was to pick the convention their mosque actually follows.
            SettingsItem.Link(
                key = "adjustments",
                icon = Icons.Outlined.MoreTime,
                title = stringResource(R.string.settings_adjustments),
                subtitle = adjustmentSummary(settings.adjustments),
                onClick = { open = SettingsChooser.ADJUSTMENTS },
            ),
            // 1.6.0: the same sheet the date under the city opens, here for anyone who looks in
            // Settings first. One place for every sect (sign-off, 23 Oct 2026).
            SettingsItem.Link(
                key = "islamic_dates",
                icon = Icons.Outlined.Event,
                title = stringResource(R.string.settings_islamic_dates),
                // The date shift is shown only once it is not zero, as the Jama'ah row does (ux-lead, 3 Nov 2026): it moved
                // out of Match your mosque, and a shift set months ago would otherwise be visible only inside the sheet.
                subtitle = if (settings.hijriOffsetDays == 0) {
                    stringResource(R.string.settings_islamic_dates_desc)
                } else {
                    stringResource(R.string.settings_islamic_dates_shifted, dayLabel(settings.hijriOffsetDays))
                },
                onClick = { open = SettingsChooser.ISLAMIC_DATES },
            ),
            // 1.6.0: on for everyone, Times screen only (not the PDF, widgets or watch).
            SettingsItem.Toggle(
                key = "night_times",
                icon = Icons.Outlined.DarkMode,
                title = stringResource(R.string.settings_night_times),
                subtitle = stringResource(R.string.settings_night_times_desc),
                checked = settings.nightTimesEnabled,
                onCheckedChange = onSetNightTimes,
            ),
            // 1.7.0: the optional Duha row. Off by default and Sunni only: classical Shia scholars hold it is not
            // legislated, so showing the row would be the app taking a side (Fable, DESIGN-A-B-C-F, B).
            // iPhone: carries over (SF Symbol sun.max).
            SettingsItem.Toggle(
                key = "duha",
                icon = Icons.Outlined.WbSunny,
                title = stringResource(R.string.settings_duha),
                subtitle = stringResource(
                    R.string.settings_duha_desc,
                    DuhaWindow.START_AFTER_SUNRISE_MINUTES.toInt(),
                    DuhaWindow.END_BEFORE_DHUHR_MINUTES.toInt(),
                ),
                checked = settings.duhaEnabled,
                onCheckedChange = onSetDuha,
            ).takeIf { settings.sect == Sect.SUNNI },
        ),
    )

    val appearance = SettingsSection(
        SettingsSectionId.APPEARANCE,
        stringResource(R.string.settings_group_appearance),
        buildList {
            add(
                SettingsItem.Theme(
                    title = stringResource(R.string.settings_theme),
                    current = settings.themeChoice,
                    onSelect = onSetThemeChoice,
                ),
            )
            // Every Android version since 1.5.0: below 13 the choice is kept by AppLocale.setOverride.
            add(
                SettingsItem.Link(
                    key = "language",
                    icon = Icons.Outlined.Language,
                    title = stringResource(R.string.settings_language_title),
                    // Only the language showing, own name and English name (Ali, 25 Oct 2026, step 10 Q17 "A": all
                    // five ran to three lines in Urdu and tore a pair across two). Inside the sentence the pair is
                    // isolated; it is always the app's own script, so it runs the same way as the line around it.
                    subtitle = AppLanguage.chosen(context)?.namePair(context) ?: stringResource(
                        R.string.settings_value_pair,
                        stringResource(R.string.language_phone),
                        AppLanguage.showing(context).namePair(context).bidiIsolated(),
                    ),
                    onClick = { open = SettingsChooser.LANGUAGE },
                ),
            )
        },
    )

    // The two sounds, each a row of its own under Prayer alerts (owner, 18 Oct 2026). The alarm sound
    // used to sit at the foot of the Prayer alerts dialog, below a fold with nothing showing there was
    // more, so he never found "From your phone". A row says what is chosen without opening anything.
    // Each appears only while some prayer uses that style. Not the suhoor reminder since 21 Oct 2026: it
    // has its own sound, and its "Play on silent" is repeated inside its own dialog.
    val notificationSound = SoundChoice(
        sect = settings.sect,
        uri = settings.notificationSoundUri,
        defaultLabel = R.string.settings_notification_sound_default,
        onPickPhone = onPickNotificationSound,
        onPickBuiltIn = onPickBuiltInNotificationAdhan,
        alarm = false,
    )
    val alarmSound = SoundChoice(
        sect = settings.sect,
        uri = settings.alarmSoundUri,
        defaultLabel = R.string.settings_alarm_sound_default,
        onPickPhone = onPickAlarmSound,
        onPickBuiltIn = onPickBuiltInAdhan,
        alarm = true,
        respectsSilent = settings.alarmRespectsSilent,
        onSetRespectsSilent = onSetAlarmRespectsSilent,
    )

    // The user's own calendar, shift included, on the date the Times screen is showing.
    val ramadanToday = state.today?.date ?: LocalDate.now()
    val ramadanSeason = HijriCalendar.ramadan(ramadanToday, settings.hijriOffsetDays)
        ?.showsSettings(ramadanToday) == true

    val reminders = SettingsSection(
        SettingsSectionId.REMINDERS,
        stringResource(R.string.settings_group_reminders),
        listOfNotNull(
            // Alert check (1.6.0): always shown, first, so the person who never got an alert has one
            // place that says what the phone is holding back. Reads only; see AlertCheck.
            SettingsItem.Link(
                key = "alert_check",
                icon = Icons.Outlined.Checklist,
                title = stringResource(R.string.alert_check_title),
                subtitle = if (alertCheck.failing == 0) {
                    stringResource(R.string.alert_check_all_ok)
                } else {
                    pluralStringResource(R.plurals.alert_check_to_fix, alertCheck.failing, alertCheck.failing)
                },
                onClick = { open = SettingsChooser.ALERT_CHECK },
            ),
            // One row, not two. "Which prayers" and "How you are told" were separate
            // choosers answering halves of the same question, and between them they could
            // not express "wake me for Fajr, a quiet notification for the rest" — which is
            // what a tester asked for. Off is now simply having no style.
            SettingsItem.Link(
                key = "alerts",
                icon = Icons.Outlined.NotificationsActive,
                title = stringResource(R.string.settings_alerts),
                subtitle = alertSummary(settings.alertFor),
                onClick = { open = SettingsChooser.ALERTS },
            ),
            SettingsItem.Link(
                key = "notification_sound",
                icon = Icons.Outlined.MusicNote,
                title = stringResource(R.string.settings_notification_sound),
                subtitle = soundSummary(notificationSound),
                onClick = { open = SettingsChooser.NOTIFICATION_SOUND },
            ).takeIf { settings.usesNotification },
            SettingsItem.Link(
                key = "alarm_sound",
                icon = Icons.Outlined.MusicNote,
                title = stringResource(R.string.settings_alarm_sound),
                subtitle = soundSummary(alarmSound),
                onClick = { open = SettingsChooser.ALARM_SOUND },
            ).takeIf { settings.prayersUseAlarm },
            // Off until chosen (1.5.0): a quiet heads up a few minutes before the prayers picked.
            SettingsItem.Link(
                key = "prayer_reminder",
                icon = Icons.Outlined.Timer,
                title = stringResource(R.string.settings_prayer_reminder),
                subtitle = prayerReminderSummary(settings.prayerReminderMinutes, settings.prayerReminderFor),
                onClick = { open = SettingsChooser.PRAYER_REMINDER },
            ),
            // Sunnah fast reminders (1.6.0): Sunni only (the planner also refuses Shia), off until chosen,
            // notification only, never a usage count. iPhone: carries over (SF Symbol calendar.badge.clock).
            SettingsItem.Link(
                key = "fast_reminders",
                icon = Icons.Outlined.EventRepeat,
                title = stringResource(R.string.settings_fast_reminders),
                subtitle = if (settings.fastReminders.isEmpty()) {
                    stringResource(R.string.settings_fast_reminders_off)
                } else {
                    stringResource(R.string.settings_fast_reminders_on, settings.fastReminders.size)
                },
                onClick = { open = SettingsChooser.FAST_REMINDERS },
            ).takeIf { settings.sect == Sect.SUNNI },
            // Morning and evening adhkar (1.8.0): off until chosen, for Sunni and Shia alike, a quiet
            // notification after Fajr and Asr. iPhone: carries over (SF Symbol sun.horizon).
            SettingsItem.Toggle(
                key = "adhkar",
                icon = Icons.Outlined.WbTwilight,
                title = stringResource(R.string.settings_adhkar),
                subtitle = stringResource(R.string.settings_adhkar_desc),
                checked = settings.adhkarReminder,
                onCheckedChange = onSetAdhkar,
            ),
            // Friday reminder with Surah Al-Kahf (1.8.0): off until chosen, for everyone, the line chosen by
            // sect when it fires. iPhone: carries over (SF Symbol book).
            SettingsItem.Toggle(
                key = "friday",
                icon = Icons.AutoMirrored.Outlined.MenuBook,
                title = stringResource(R.string.settings_friday),
                subtitle = stringResource(R.string.settings_friday_desc),
                checked = settings.fridayReminder,
                onCheckedChange = onSetFriday,
            ),
            // A plain on/off stays inline. Sending the user into a chooser to flip one
            // switch would be worse than the flat list this screen replaced.
            SettingsItem.Toggle(
                key = "ongoing_badge",
                icon = Icons.Outlined.PushPin,
                title = stringResource(R.string.settings_ongoing_badge),
                subtitle = stringResource(R.string.settings_ongoing_badge_desc),
                checked = settings.ongoingBadge,
                onCheckedChange = onSetOngoingBadge,
            ),
            // On by default since 1.5.0, 60 minutes (owner, 21 Oct 2026; HANDOVER 5.19 item 8). A reminder
            // before Fajr on the days of Ramadan only, on the Islamic date the user has set, through the
            // same alarm ladder and silent mode rules as a prayer alert, on its own channel and sound. The row says nothing about dates: the help line inside does.
            // Shown only from 3 days before Ramadan to its last day, like the card's row below
            // (owner, 19 Oct 2026: a Ramadan setting the rest of the year confuses people).
            SettingsItem.Link(
                key = "suhoor",
                icon = Icons.Outlined.Alarm,
                title = stringResource(R.string.settings_suhoor),
                subtitle = suhoorSummary(settings.suhoorReminderMinutes, settings.suhoorReminderStyle),
                onClick = { open = SettingsChooser.SUHOOR },
            ).takeIf { ramadanSeason },
            // On by default and removable here, because not everyone fasts and the card is
            // daily for a month.
            SettingsItem.Toggle(
                key = "ramadan_card",
                icon = Icons.Outlined.NightsStay,
                title = stringResource(R.string.settings_ramadan_card),
                subtitle = stringResource(R.string.settings_ramadan_card_desc),
                checked = settings.ramadanCardEnabled,
                onCheckedChange = onSetRamadanCard,
            ).takeIf { ramadanSeason },
        ),
    )

    // "My prayers" (1.6.0), between Reminders and About. Off by default, one tap to switch on, and
    // nothing else appears until it is. With the switch off but a record kept, only Delete stays, so
    // the record can always be removed.
    val paused = state.tracker?.paused == true
    val myPrayers = SettingsSection(
        SettingsSectionId.TRACKER,
        stringResource(R.string.settings_group_tracker),
        buildList {
            add(
                SettingsItem.Toggle(
                    key = "tracker",
                    icon = Icons.Outlined.CheckCircle,
                    title = stringResource(R.string.settings_tracker),
                    subtitle = stringResource(R.string.settings_tracker_desc),
                    checked = settings.trackerEnabled,
                    onCheckedChange = tracker::setEnabled,
                ),
            )
            if (settings.trackerEnabled) {
                add(
                    SettingsItem.Toggle(
                        key = "tracker_streak",
                        icon = Icons.Outlined.CalendarMonth,
                        title = stringResource(R.string.settings_tracker_streak),
                        subtitle = stringResource(R.string.settings_tracker_streak_desc),
                        checked = settings.trackerShowStreak,
                        onCheckedChange = tracker::setShowStreak,
                    ),
                )
                // "Fasts to make up" (Ali, 25 Oct 2026, moved into 1.6.0). Hidden on a record from a newer
                // version: TrackerRepository refuses the write, so the stepper would seem to do nothing.
                if (state.tracker?.data?.readOnly != true) {
                    val fasts = state.tracker?.data?.fastsToMakeUp ?: 0
                    add(
                        SettingsItem.Link(
                            key = "tracker_fasts",
                            icon = Icons.Outlined.EventAvailable,
                            title = stringResource(R.string.settings_tracker_fasts),
                            subtitle = if (fasts > 0) {
                                pluralStringResource(R.plurals.tracker_fasts_line, fasts, fasts)
                            } else {
                                stringResource(R.string.settings_tracker_fasts_desc)
                            },
                            onClick = { trackerDialog = TrackerDialog.FASTS },
                        ),
                    )
                }
                add(
                    if (paused) {
                        SettingsItem.Link(
                            key = "tracker_resume",
                            icon = Icons.Outlined.PlayCircleOutline,
                            title = stringResource(R.string.settings_tracker_resume),
                            subtitle = stringResource(R.string.settings_tracker_resume_desc),
                            onClick = tracker::resume,
                        )
                    } else {
                        SettingsItem.Link(
                            key = "tracker_pause",
                            icon = Icons.Outlined.PauseCircleOutline,
                            title = stringResource(R.string.settings_tracker_pause),
                            subtitle = stringResource(R.string.settings_tracker_pause_desc),
                            onClick = { trackerDialog = TrackerDialog.PAUSE },
                        )
                    },
                )
                add(
                    SettingsItem.Link(
                        key = "tracker_save",
                        icon = Icons.Outlined.FileDownload,
                        title = stringResource(R.string.settings_tracker_save),
                        // The warning is the subtitle, not a dialog before the save: one tap fewer, and
                        // it is read every time (sign-off, 23 Oct 2026).
                        subtitle = stringResource(R.string.settings_tracker_save_desc),
                        onClick = tracker::save,
                    ),
                )
                add(
                    SettingsItem.Link(
                        key = "tracker_load",
                        icon = Icons.Outlined.FileUpload,
                        title = stringResource(R.string.settings_tracker_load),
                        subtitle = stringResource(R.string.settings_tracker_load_desc),
                        onClick = tracker::load,
                    ),
                )
            }
            if (settings.trackerEnabled || state.trackerHasData) {
                add(
                    SettingsItem.Link(
                        key = "tracker_delete",
                        icon = Icons.Outlined.DeleteOutline,
                        title = stringResource(R.string.settings_tracker_delete),
                        onClick = { trackerDialog = TrackerDialog.DELETE },
                    ),
                )
            }
        },
    )

    // Play requires a privacy policy reachable from inside the app, not only from
    // the Console field. Opening the hosted policy satisfies that.
    val privacyUrl = stringResource(R.string.privacy_policy_url)
    // Not a prompt: a row the user chooses to open. It hands over to their own email app, so
    // nothing is stored or sent by SajdaTime, and nothing is attached to the message.
    val feedbackEmail = stringResource(R.string.feedback_email)
    val feedbackSubject = stringResource(R.string.feedback_subject)
    val shareMessage = stringResource(R.string.about_share_message)
    val about = SettingsSection(
        SettingsSectionId.ABOUT,
        stringResource(R.string.settings_group_about),
        listOf(
            SettingsItem.Link(
                key = "disclaimer",
                title = stringResource(R.string.about_disclaimer),
                subtitle = stringResource(R.string.about_disclaimer_short),
                onClick = { open = SettingsChooser.DISCLAIMER },
            ),
            SettingsItem.Link(
                key = "version",
                title = stringResource(R.string.about_version),
                subtitle = versionName(context),
            ),
            SettingsItem.Link(
                key = "privacy",
                title = stringResource(R.string.about_privacy),
                subtitle = stringResource(R.string.about_privacy_desc),
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, privacyUrl.toUri()))
                    }
                },
            ),
            SettingsItem.Link(
                key = "feedback",
                title = stringResource(R.string.about_feedback),
                subtitle = stringResource(R.string.about_feedback_desc),
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_SENDTO, "mailto:$feedbackEmail".toUri())
                                .putExtra(Intent.EXTRA_SUBJECT, feedbackSubject),
                        )
                    }
                },
            ),
            // A door, never an ask: the user chooses to go. Opens the store page, not the
            // In-App Review card, because Google says that card must not sit behind a button
            // (it may silently not show once the quota is spent). See review/ReviewPrompt.kt.
            SettingsItem.Link(
                key = "rate",
                title = stringResource(R.string.about_rate),
                subtitle = stringResource(R.string.about_rate_desc),
                onClick = { ReviewPrompt.openStorePage(context) },
            ),
            SettingsItem.Link(
                key = "share",
                title = stringResource(R.string.about_share),
                subtitle = stringResource(R.string.about_share_desc),
                onClick = { ReviewPrompt.shareApp(context, shareMessage) },
            ),
            SettingsItem.Toggle(
                key = "usage_counts",
                title = stringResource(R.string.settings_usage_counts),
                subtitle = stringResource(R.string.settings_usage_counts_desc),
                checked = settings.analyticsEnabled,
                onCheckedChange = { wanted ->
                    if (wanted) askingUsageConsent = true else onSetAnalytics(false)
                },
            ),
            SettingsItem.Link(
                key = "charity",
                title = stringResource(R.string.about_charity),
                subtitle = stringResource(R.string.about_charity_desc),
            ),
            SettingsItem.Link(
                key = "credits",
                title = stringResource(R.string.about_credits),
                subtitle = stringResource(R.string.about_credits_desc),
            ),
            SettingsItem.Link(
                key = "data",
                title = stringResource(R.string.about_data),
                subtitle = stringResource(R.string.about_data_desc),
            ),
            // A licence obligation, like the row above: the Shia adhan is CC BY-SA 4.0, which requires
            // the credit and a link to the licence. The Sunni one is CC0 and credited anyway. Shown to
            // every user, because both files ship in every copy of the app.
            SettingsItem.Link(
                key = "adhan",
                title = stringResource(R.string.about_adhan),
                subtitle = stringResource(R.string.about_adhan_desc),
                links = listOf(
                    stringResource(R.string.about_adhan_link_source) to ADHAN_SOURCE,
                    stringResource(R.string.about_adhan_link_shia) to SHIA_ADHAN_SOURCE,
                    stringResource(R.string.about_adhan_link_licence) to CC_BY_SA_4,
                ),
            ),
        ),
    )

    val sections = listOf(prayerTimes, appearance, reminders, myPrayers, about)
    val title = stringResource(R.string.title_settings)
    SettingsList(title, banners, sections)

    when (trackerDialog) {
        null -> Unit
        TrackerDialog.PAUSE -> PauseDialog(
            onPause = { fromYesterday ->
                trackerDialog = null
                tracker.pause(fromYesterday)
            },
            onDismiss = { trackerDialog = null },
        )
        TrackerDialog.FASTS -> FastsDialog(
            count = state.tracker?.data?.fastsToMakeUp ?: 0,
            onAdjust = tracker::adjustFastsToMakeUp,
            onDismiss = { trackerDialog = null },
        )
        TrackerDialog.DELETE -> DeleteTrackerDialog(
            onDelete = {
                trackerDialog = null
                tracker.delete()
            },
            onDismiss = { trackerDialog = null },
        )
    }

    if (askingUsageConsent) {
        UsageCountsConsentDialog(
            onYes = {
                askingUsageConsent = false
                onSetAnalytics(true)
            },
            onNo = { askingUsageConsent = false },
        )
    }

    when (open) {
        null -> Unit

        SettingsChooser.ADJUSTMENTS -> {
            // Today's times as the engine produces them *before* any correction. A board time is
            // fitted against these, because the stored correction is relative to them; fitting
            // against the corrected times would count the old correction twice.
            val uncorrected = settings.calculationPrefs.copy(adjustments = emptyMap())
            val calculated = remember(settings.coordinates, uncorrected) {
                settings.coordinates?.let { PrayerEngine.compute(it, LocalDate.now(), uncorrected).times }
            }
            AdjustmentsDialog(
                adjustments = settings.adjustments,
                calculated = calculated,
                onSetAdjustment = onSetAdjustment,
                onReset = onResetAdjustments,
                // One state variable holds the open chooser, so this closes this dialog as it
                // opens the method list: the user is moved on, not stacked.
                onChooseMethod = { open = SettingsChooser.METHOD },
                onDismiss = { open = null },
            )
        }

        SettingsChooser.JAMAAH -> JamaahDialog(
            jamaah = settings.jamaah,
            today = state.today,
            actions = jamaah,
            onDismiss = { open = null },
        )

        SettingsChooser.ISLAMIC_DATES -> IslamicDatesSheet(
            today = state.today?.date ?: LocalDate.now(),
            offsetDays = settings.calculationPrefs.hijriOffset,
            sect = settings.sect,
            onSetOffset = onSetHijriOffset,
            onDismiss = { open = null },
        )

        SettingsChooser.SCHOOL -> SchoolDialog(
            sect = settings.sect,
            madhab = settings.madhab,
            onSelectSect = onSetSect,
            onSelectMadhab = onSetMadhab,
            onDismiss = { open = null },
        )

        SettingsChooser.METHOD -> MethodPickerDialog(
            current = settings.method,
            sect = settings.sect,
            onDismiss = { open = null },
            onSelect = {
                onSetMethod(it)
                open = null
            },
        )

        SettingsChooser.ALERTS -> AlertsDialog(
            alertFor = settings.alertFor,
            showAlarmOptions = settings.usesAlarm,
            alarmOnApproximate = settings.alarmOnApproximateDays,
            hasApproximateDays = rememberHasApproximateDays(settings),
            onSetAlert = onSetAlert,
            onSetAlarmOnApproximate = onSetAlarmOnApproximateDays,
            onDismiss = { open = null },
        )

        SettingsChooser.NOTIFICATION_SOUND -> SoundDialog(
            title = stringResource(R.string.settings_notification_sound),
            help = stringResource(R.string.settings_notification_sound_help),
            sound = notificationSound,
            onDismiss = { open = null },
        )

        SettingsChooser.ALARM_SOUND -> SoundDialog(
            title = stringResource(R.string.settings_alarm_sound),
            help = stringResource(R.string.settings_alarm_sound_help),
            sound = alarmSound,
            onDismiss = { open = null },
        )

        SettingsChooser.PRAYER_REMINDER -> PrayerReminderDialog(
            minutes = settings.prayerReminderMinutes,
            slots = settings.prayerReminderFor,
            onSetMinutes = onSetPrayerReminderMinutes,
            onSetSlot = onSetPrayerReminder,
            onDismiss = { open = null },
        )

        SettingsChooser.FAST_REMINDERS -> FastRemindersDialog(
            kinds = settings.fastReminders,
            onSetKind = onSetFastReminder,
            onDismiss = { open = null },
        )

        SettingsChooser.SUHOOR -> SuhoorDialog(
            minutes = settings.suhoorReminderMinutes,
            style = settings.suhoorReminderStyle,
            adhan = settings.suhoorUsesAdhan,
            respectsSilent = settings.alarmRespectsSilent,
            onSetMinutes = onSetSuhoorMinutes,
            onSetStyle = onSetSuhoorStyle,
            onSetAdhan = onSetSuhoorAdhan,
            onSetRespectsSilent = onSetAlarmRespectsSilent,
            onDismiss = { open = null },
        )

        SettingsChooser.LOCATION -> LocationSheet(
            state = state,
            onDismiss = { open = null },
            onUseGps = onRefreshLocation,
            onSearchCity = onSearchCity,
        )

        SettingsChooser.LANGUAGE -> LanguageChooserDialog(onDismiss = { open = null })

        SettingsChooser.ALERT_CHECK -> AlertCheckDialog(check = alertCheck, onDismiss = { open = null })

        SettingsChooser.DISCLAIMER -> AlertDialog(
            onDismissRequest = { open = null },
            confirmButton = {
                TextButton(onClick = { open = null }) {
                    Text(stringResource(R.string.action_got_it))
                }
            },
            title = { DialogTitle(stringResource(R.string.disclaimer_title)) { open = null } },
            // Scrollable for the same reason every chooser on this screen is.
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.disclaimer_body))
                }
            },
        )
    }
}

/**
 * "Jama'ah times": each prayer's congregation time at the user's own mosque, and Jumu'ah (1.6.0).
 *
 * Each row says its rule and what it gives today, so the person can check it against the board. A
 * time outside its prayer (before it begins, or after the next one begins) is flagged in amber under
 * the row and is never shown on Times as a time. No paragraph at the top (sign-off, 23 Oct 2026): the
 * one piece of advice, when to choose minutes after, sits where that choice is made.
 */
@Composable
internal fun JamaahDialog(jamaah: JamaahTimes, today: DayPrayerTimes?, actions: JamaahActions, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val zone = remember { ZoneId.systemDefault() }
    // A slot's name, or JUMUAH, for the rule being edited; and which one's clock is open.
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var picking by rememberSaveable { mutableStateOf<String?>(null) }
    // Times typed in another zone are the home mosque's: the rules show as typed, but with no previews
    // against today's prayer times (a London fixed time checked against Dubai would false flag) and no amber.
    val atHome = jamaah.visibleIn(zone.id)
    ChooserDialog(title = stringResource(R.string.settings_jamaah), onDismiss = onDismiss) {
        if (!atHome) {
            Notice(
                brief = stringResource(R.string.jamaah_away_brief),
                details = stringResource(R.string.jamaah_away_details),
                tone = NoticeTone.QUIET,
                icon = Icons.Rounded.Public,
                modifier = Modifier.padding(bottom = Space.Group),
            )
        }
        val rows = TRACKED_SLOTS.map { it.name to it.label(context) } + (JUMUAH to stringResource(R.string.jumuah))
        rows.forEachIndexed { i, (key, label) ->
            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            val slot = TRACKED_SLOTS.firstOrNull { it.name == key }
            val rule = slot?.let { jamaah.rules[it] }
            val jumuahTime = if (slot == null) jamaah.jumuah else null
            val result = today?.takeIf { atHome }?.let { day ->
                when {
                    rule != null -> JamaahPlan.result(day, zone, slot, rule)
                    jumuahTime != null -> JamaahPlan.jumuah(day, zone, jumuahTime)
                    else -> null
                }
            }
            val ruleText = when {
                rule is JamaahRule.After -> pluralStringResource(R.plurals.jamaah_after_minutes, rule.minutes, rule.minutes)
                rule is JamaahRule.Fixed -> TimeFormat.clock(context, rule.time)
                jumuahTime != null -> TimeFormat.clock(context, jumuahTime)
                else -> stringResource(R.string.settings_jamaah_off)
            }
            val shownToday = (result as? JamaahResult.InWindow)?.let {
                stringResource(R.string.jamaah_today, TimeFormat.clock(context, it.at, zone))
            }
            SettingRow(
                title = label,
                subtitle = if (shownToday != null && rule is JamaahRule.After) {
                    stringResource(R.string.settings_value_lines, ruleText, shownToday)
                } else {
                    ruleText
                },
                horizontalPadding = 0.dp,
                onClick = { editing = key },
            )
            val outOfWindow = when (result) {
                JamaahResult.Before ->
                    if (slot != null) stringResource(R.string.jamaah_before_window, label)
                    else stringResource(R.string.jumuah_before_window, PrayerSlot.DHUHR.label(context))
                is JamaahResult.After -> when {
                    slot == null -> stringResource(R.string.jumuah_after_window, PrayerSlot.ASR.label(context))
                    result.next == PrayerSlot.SUNRISE -> stringResource(R.string.jamaah_after_sunrise, label)
                    else -> stringResource(R.string.jamaah_after_window, label, result.next.label(context))
                }
                else -> null
            }
            if (outOfWindow != null) {
                Notice(brief = outOfWindow, modifier = Modifier.padding(bottom = Space.Related))
            }
        }
    }

    val editKey = editing
    if (editKey != null) {
        val slot = TRACKED_SLOTS.firstOrNull { it.name == editKey }
        val label = slot?.label(context) ?: stringResource(R.string.jumuah)
        JamaahRuleDialog(
            title = label,
            current = if (slot != null) jamaah.rules[slot] else jamaah.jumuah?.let { JamaahRule.Fixed(it) },
            // Jumu'ah is a fixed time only: it is not counted from the start of Dhuhr.
            allowAfter = slot != null,
            onOff = {
                if (slot != null) actions.setRule(slot, null) else actions.setJumuah(null)
                editing = null
            },
            onAfter = { minutes -> if (slot != null) actions.setRule(slot, JamaahRule.After(minutes)) },
            onPickTime = {
                editing = null
                picking = editKey
            },
            onDismiss = { editing = null },
        )
    }

    val pickKey = picking
    if (pickKey != null) {
        val slot = TRACKED_SLOTS.firstOrNull { it.name == pickKey }
        val label = slot?.label(context) ?: stringResource(R.string.jumuah)
        val existing = if (slot != null) (jamaah.rules[slot] as? JamaahRule.Fixed)?.time else jamaah.jumuah
        TimeEntryDialog(
            title = stringResource(R.string.jamaah_pick_time_title, label),
            // Opens on the time already set, or on the prayer's start today, so a small change is a small move.
            initial = existing
                ?: today?.let { (slot ?: PrayerSlot.DHUHR).let { s -> it[s].atZone(zone).toLocalTime().withSecond(0).withNano(0) } }
                ?: LocalTime.of(13, 0),
            is24Hour = DateFormat.is24HourFormat(context.applicationContext),
            onConfirm = { time ->
                if (slot != null) actions.setRule(slot, JamaahRule.Fixed(time)) else actions.setJumuah(time)
                picking = null
            },
            onDismiss = { picking = null },
        )
    }
}

private const val JUMUAH = "JUMUAH"

/** Off, a fixed time, or minutes after it begins (0 to 60 in fives, with the minus and plus steppers). */
@Composable
private fun JamaahRuleDialog(
    title: String,
    current: JamaahRule?,
    allowAfter: Boolean,
    onOff: () -> Unit,
    onAfter: (Int) -> Unit,
    onPickTime: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    ChooserDialog(title = title, onDismiss = onDismiss) {
        Column(Modifier.selectableGroup()) {
            RadioRow(label = stringResource(R.string.settings_jamaah_off), selected = current == null, onSelect = onOff)
            RadioRow(
                label = stringResource(R.string.jamaah_rule_fixed),
                supporting = (current as? JamaahRule.Fixed)?.let { TimeFormat.clock(context, it.time) },
                selected = current is JamaahRule.Fixed,
                onSelect = onPickTime,
            )
            if (allowAfter) {
                RadioRow(
                    label = stringResource(R.string.jamaah_rule_after),
                    supporting = stringResource(R.string.jamaah_rule_after_help),
                    selected = current is JamaahRule.After,
                    onSelect = { if (current !is JamaahRule.After) onAfter(DEFAULT_AFTER_MINUTES) },
                )
            }
        }
        if (current is JamaahRule.After) {
            val choices = JamaahRule.AFTER_CHOICES
            val i = choices.indexOf(current.minutes).coerceAtLeast(0)
            StepperRow(
                label = stringResource(R.string.jamaah_rule_after),
                // The number alone: the label beside it already says what it counts, and the
                // full phrase wrapped to four lines in the stepper's 64dp (emulator, 23 Oct 2026).
                value = current.minutes.toString(),
                canDecrease = i > 0,
                canIncrease = i < choices.lastIndex,
                onDecrease = { onAfter(choices[i - 1]) },
                onIncrease = { onAfter(choices[i + 1]) },
            )
        }
    }
}

/** Where "minutes after" starts when first chosen: a common gap, one tap either way to change. */
private const val DEFAULT_AFTER_MINUTES = 15

// --- what the screen shows, kept apart from how it is drawn ------------------------------

/**
 * One row of the Settings screen as data. The screen builds these and a renderer draws
 * them, so a different look can be drawn from exactly the same rows, the same strings and
 * the same handlers. `key` names the row for a renderer that treats one specially (the
 * version line, say); it never changes what the row does.
 */
internal sealed interface SettingsItem {
    val key: String
    val title: String

    /** A row that opens something, or, with no [onClick], a line of information. */
    data class Link(
        override val key: String,
        override val title: String,
        val subtitle: String? = null,
        val icon: ImageVector? = null,
        val onClick: (() -> Unit)? = null,
        /** Web links shown under a folded row's text, as (label, address). */
        val links: List<Pair<String, String>> = emptyList(),
    ) : SettingsItem

    data class Toggle(
        override val key: String,
        override val title: String,
        val subtitle: String?,
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit,
        val icon: ImageVector? = null,
    ) : SettingsItem

    data class Theme(
        override val title: String,
        val current: ThemeChoice,
        val onSelect: (ThemeChoice) -> Unit,
    ) : SettingsItem {
        override val key: String get() = "theme"
    }
}

// The built-in adhans' sources and licence (docs/licences/ADHAN.md). Not translatable, so not strings.
private const val ADHAN_SOURCE = "https://commons.wikimedia.org/wiki/File:Beautiful_adhan.ogg"
private const val SHIA_ADHAN_SOURCE = "https://commons.wikimedia.org/wiki/File:AzaanMaahur.ogg"
private const val CC_BY_SA_4 = "https://creativecommons.org/licenses/by-sa/4.0/"

internal enum class SettingsSectionId { PRAYER_TIMES, APPEARANCE, REMINDERS, TRACKER, ABOUT }

private enum class TrackerDialog { PAUSE, FASTS, DELETE }

/**
 * The fasts to make up count: the sentence that says what it is, then one stepper (the same one as the
 * mosque adjustments). The label is the short title, so TalkBack says "Fasts to make up, 3". Each press
 * is saved at once; Close only closes.
 */
@Composable
private fun FastsDialog(count: Int, onAdjust: (Int) -> Unit, onDismiss: () -> Unit) {
    val title = stringResource(R.string.settings_tracker_fasts)
    ChooserDialog(title = title, onDismiss = onDismiss) {
        Text(
            text = stringResource(R.string.settings_tracker_fasts_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.Paragraph))
        StepperRow(
            label = title,
            value = count.toString(),
            canDecrease = count > 0,
            canIncrease = count < TrackerLogic.MAX_FASTS,
            onDecrease = { onAdjust(-1) },
            onIncrease = { onAdjust(1) },
        )
    }
}

/**
 * "Pause from": today or yesterday, nothing further back (Ali, 16 Oct 2026). No reason is asked or
 * stored, so the same Pause serves a period, illness and travel and says nothing about which.
 */
@Composable
private fun PauseDialog(onPause: (fromYesterday: Boolean) -> Unit, onDismiss: () -> Unit) {
    var yesterday by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { DialogTitle(stringResource(R.string.tracker_pause_title), onDismiss) },
        text = {
            Column(Modifier.selectableGroup()) {
                RadioRow(label = stringResource(R.string.tracker_pause_today), selected = !yesterday, onSelect = { yesterday = false })
                RadioRow(label = stringResource(R.string.tracker_pause_yesterday), selected = yesterday, onSelect = { yesterday = true })
            }
        },
        confirmButton = {
            CtaButton(onClick = { onPause(yesterday) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_pause))
            }
        },
    )
}

/**
 * The only destructive action in the app, behind one confirmation that says it cannot be undone.
 * A solid button like every other action here (DESIGN_SYSTEM 4.1: only Close may be a text link), not
 * a red one: the design system has no error colour role, and the words carry the warning.
 */
@Composable
private fun DeleteTrackerDialog(onDelete: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { DialogTitle(stringResource(R.string.tracker_delete_title), onDismiss) },
        text = { Text(stringResource(R.string.tracker_delete_body)) },
        confirmButton = {
            CtaButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_delete))
            }
        },
    )
}

internal class SettingsSection(
    val id: SettingsSectionId,
    val title: String,
    val items: List<SettingsItem>,
)

// --- summaries shown under each row ------------------------------------------------------

/** "Sunni · Hanafi", or just "Shia" — the Jafari school fixes the Asr rule anyway. */
@Composable
private fun schoolSummary(sect: Sect, madhab: Madhab): String = when (sect) {
    Sect.SUNNI -> stringResource(
        R.string.settings_value_pair,
        stringResource(R.string.sect_sunni),
        madhabLabel(madhab),
    )

    Sect.SHIA -> stringResource(R.string.sect_shia)
}

/** "All five · Notification", "2 of 5 · Mixed", or just "None". */
@Composable
private fun alertSummary(alertFor: Map<PrayerSlot, AlertStyle>): String {
    if (alertFor.isEmpty()) return stringResource(R.string.settings_which_prayers_none)
    val count = when (alertFor.size) {
        5 -> stringResource(R.string.settings_which_prayers_all)
        else -> stringResource(R.string.settings_which_prayers_some, alertFor.size)
    }
    val styles = alertFor.values.toSet()
    val style = stringResource(
        when {
            styles.size > 1 -> R.string.alert_style_mixed
            styles.single() == AlertStyle.ALARM -> R.string.alert_style_alarm
            else -> R.string.alert_style_notification
        },
    )
    return stringResource(R.string.settings_value_pair, count, style)
}

/** "10 minutes before · All five", "10 minutes before · 2 of 5", or just "Off". */
@Composable
private fun prayerReminderSummary(minutes: Int, slots: Set<PrayerSlot>): String {
    if (minutes <= 0 || slots.isEmpty()) return stringResource(R.string.suhoor_off)
    val which = if (slots.size == 5) {
        stringResource(R.string.settings_which_prayers_all)
    } else {
        stringResource(R.string.settings_which_prayers_some, slots.size)
    }
    return stringResource(R.string.settings_value_pair, prayerReminderChoiceLabel(minutes), which)
}

@Composable
private fun prayerReminderChoiceLabel(minutes: Int): String =
    if (minutes <= 0) {
        stringResource(R.string.suhoor_off)
    } else {
        pluralStringResource(R.plurals.prayer_reminder_minutes_before, minutes, minutes)
    }

/** "30 minutes before Fajr · Notification", or just "Off". Plain words, no date logic. */
@Composable
private fun suhoorSummary(minutes: Int, style: AlertStyle): String {
    if (minutes <= 0) return stringResource(R.string.suhoor_off)
    val styleLabel = stringResource(
        if (style == AlertStyle.ALARM) R.string.alert_style_alarm else R.string.alert_style_notification,
    )
    return stringResource(R.string.settings_value_pair, suhoorChoiceLabel(minutes), styleLabel)
}

@Composable
private fun suhoorChoiceLabel(minutes: Int): String =
    if (minutes <= 0) {
        stringResource(R.string.suhoor_off)
    } else {
        pluralStringResource(R.plurals.suhoor_minutes_before, minutes, minutes)
    }

// --- choosers ----------------------------------------------------------------------------

/**
 * Sect and madhab together, because they are one decision to the user. Madhab only
 * changes the Asr rule, which the Jafari school fixes anyway, so it is hidden entirely
 * for Shia users rather than shown disabled.
 */
@Composable
private fun SchoolDialog(
    sect: Sect,
    madhab: Madhab,
    onSelectSect: (Sect) -> Unit,
    onSelectMadhab: (Madhab) -> Unit,
    onDismiss: () -> Unit,
) {
    ChooserDialog(title = stringResource(R.string.settings_school), onDismiss = onDismiss) {
        Column(Modifier.selectableGroup()) {
            Sect.entries.forEach { entry ->
                RadioRow(
                    label = stringResource(
                        if (entry == Sect.SUNNI) R.string.sect_sunni else R.string.sect_shia,
                    ),
                    supporting = stringResource(
                        if (entry == Sect.SUNNI) R.string.sect_sunni_desc else R.string.sect_shia_desc,
                    ),
                    selected = sect == entry,
                    onSelect = { onSelectSect(entry) },
                )
            }
        }

        if (sect == Sect.SUNNI) {
            HorizontalDivider(Modifier.padding(vertical = Space.Related))
            SectionLabel(stringResource(R.string.settings_madhab))
            Column(Modifier.selectableGroup()) {
                Madhab.entries.forEach { entry ->
                    RadioRow(
                        label = madhabLabel(entry),
                        supporting = stringResource(
                            if (entry == Madhab.HANAFI) R.string.madhab_hanafi_desc
                            else R.string.madhab_standard_desc,
                        ),
                        selected = madhab == entry,
                        onSelect = { onSelectMadhab(entry) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MethodPickerDialog(
    current: CalcMethod,
    sect: Sect,
    onDismiss: () -> Unit,
    onSelect: (CalcMethod) -> Unit,
) {
    ChooserDialog(title = stringResource(R.string.settings_method), onDismiss = onDismiss) {
        // A list of institution names is meaningless to most users, and picking the wrong one
        // moves Isha by over an hour at UK latitudes. This says what the choice is for and
        // where to get the answer — the mosque — rather than leaving them to guess. The list
        // itself is shared with the first-run step, so each entry also says who it is for.
        Text(
            text = stringResource(R.string.settings_method_help),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.Group))
        MethodChoiceList(sect = sect, current = current, onSelect = onSelect)
    }
}

/**
 * Every prayer, and how each one announces itself. Off, a quiet notification, or a full
 * alarm — chosen per prayer, because "wake me for Fajr, do not shout at me for Dhuhr" is
 * the request this screen exists to answer.
 *
 * The sounds are not here: since 18 Oct 2026 each is its own Settings row (see the rows above), because
 * at the foot of this dialog the alarm sound sat below a fold and the owner never found it.
 */
@Composable
private fun AlertsDialog(
    alertFor: Map<PrayerSlot, AlertStyle>,
    /** True when any prayer or the suhoor reminder is an alarm, so the approximate days switch applies. */
    showAlarmOptions: Boolean,
    alarmOnApproximate: Boolean,
    hasApproximateDays: Boolean,
    onSetAlert: (PrayerSlot, AlertStyle?) -> Unit,
    onSetAlarmOnApproximate: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    ChooserDialog(title = stringResource(R.string.settings_alerts), onDismiss = onDismiss) {
        Text(
            text = stringResource(R.string.settings_alerts_help),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.Group))

        PrayerSlot.entries.filter { it.isPrayer }.forEach { slot ->
            AlertChoiceRow(
                label = stringResource(slot.labelRes),
                selected = alertFor[slot],
                onSelect = { onSetAlert(slot, it) },
            )
        }

        // Only for the few thousand people on earth this can ever apply to. Everyone
        // below the polar circles has no approximated days, so the switch would be a
        // question about astronomy they will never meet — and this app is used by
        // people who have never opened a settings screen. See rememberHasApproximateDays.
        if (showAlarmOptions && hasApproximateDays) {
            HorizontalDivider(Modifier.padding(vertical = Space.Related))
            SwitchRow(
                title = stringResource(R.string.settings_alarm_on_approximate),
                subtitle = stringResource(R.string.settings_alarm_on_approximate_desc),
                checked = alarmOnApproximate,
                onCheckedChange = onSetAlarmOnApproximate,
                horizontalPadding = 0.dp,
            )
        }
    }
}

/**
 * The heads up before a prayer: how long before, then which prayers. Always a quiet notification,
 * so there is no style or sound here; the prayer alerts keep those.
 */
@Composable
private fun PrayerReminderDialog(
    minutes: Int,
    slots: Set<PrayerSlot>,
    onSetMinutes: (Int) -> Unit,
    onSetSlot: (PrayerSlot, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    ChooserDialog(title = stringResource(R.string.settings_prayer_reminder), onDismiss = onDismiss) {
        Text(
            text = stringResource(R.string.settings_prayer_reminder_help),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.Group))
        Column(Modifier.selectableGroup()) {
            AppSettings.PRAYER_REMINDER_CHOICES.forEach { choice ->
                RadioRow(
                    label = prayerReminderChoiceLabel(choice),
                    selected = minutes == choice,
                    onSelect = { onSetMinutes(choice) },
                )
            }
        }
        if (minutes > 0) {
            HorizontalDivider(Modifier.padding(vertical = Space.Related))
            PrayerSlot.entries.filter { it.isPrayer }.forEach { slot ->
                SwitchRow(
                    title = stringResource(slot.labelRes),
                    checked = slot in slots,
                    onCheckedChange = { onSetSlot(slot, it) },
                    horizontalPadding = 0.dp,
                )
            }
        }
    }
}

/** The Sunnah fast reminders: three switches, each a kind of fast. Notification only, no style or sound here. */
@Composable
private fun FastRemindersDialog(
    kinds: Set<FastKind>,
    onSetKind: (FastKind, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    ChooserDialog(title = stringResource(R.string.settings_fast_reminders), onDismiss = onDismiss) {
        Text(
            text = stringResource(R.string.settings_fast_reminders_help),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.Group))
        listOf(
            FastKind.MONDAY_THURSDAY to R.string.settings_fast_monday_thursday,
            FastKind.WHITE_DAYS to R.string.settings_fast_white_days,
            FastKind.SPECIAL to R.string.settings_fast_special,
        ).forEach { (kind, label) ->
            SwitchRow(
                title = stringResource(label),
                checked = kind in kinds,
                onCheckedChange = { onSetKind(kind, it) },
                horizontalPadding = 0.dp,
            )
        }
    }
}

/**
 * What a sound chooser needs, for the notification sound or the alarm sound: the school decides which
 * built-in adhan is offered. Only the alarm carries "Play on silent" ([onSetRespectsSilent] non null):
 * a notification always follows the phone's silent and Do Not Disturb settings (owner, 18 Oct 2026).
 */
private class SoundChoice(
    val sect: Sect,
    val uri: String,
    @StringRes val defaultLabel: Int,
    val onPickPhone: () -> Unit,
    val onPickBuiltIn: (BuiltInAdhan) -> Unit,
    /** True for the alarm sound, false for the notification sound: the preview plays through the same usage. */
    val alarm: Boolean,
    val respectsSilent: Boolean = true,
    val onSetRespectsSilent: ((Boolean) -> Unit)? = null,
)

/** What a sound row says is chosen: "Adhan", the phone sound's own name, or the phone's default. */
@Composable
private fun soundSummary(sound: SoundChoice): String {
    val builtIn = BuiltInAdhan.of(sound.uri)
    val title = rememberRingtoneTitle(sound.uri.takeIf { builtIn == null }.orEmpty())
    return when {
        builtIn != null -> stringResource(builtIn.labelRes)
        else -> title ?: stringResource(sound.defaultLabel)
    }
}

/** One sound: a line on when it plays, then the choices. */
@Composable
private fun SoundDialog(title: String, help: String, sound: SoundChoice, onDismiss: () -> Unit) {
    ChooserDialog(title = title, onDismiss = onDismiss) {
        Text(
            text = help,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.Group))
        SoundChoices(sound)
    }
}

/**
 * A sound, for notifications or alarms: the built-in adhan for the
 * user's school (1.5.0; Sunni and Shia each have their own, data/BuiltInAdhan.kt), then "From your
 * phone" (the system picker: alarms, ringtones and any audio the user has added), as one radio group.
 * Under the phone row, the tone chosen there, because naming it is the only confirmation the pick
 * stuck. Then, for the alarm only, "Play on silent".
 *
 * The 1.5.0 "No Shia adhan yet" notice that stood here was removed the same day, when a Shia adhan
 * with a clean licence was found, as its own rule required.
 */
@Composable
private fun SoundChoices(sound: SoundChoice) {
    val builtIn = BuiltInAdhan.of(sound.uri)
    val phoneTitle = rememberRingtoneTitle(sound.uri.takeIf { builtIn == null }.orEmpty())
        ?: stringResource(sound.defaultLabel)
    Column(Modifier.selectableGroup()) {
        BuiltInAdhan.forSect(sound.sect).forEach { adhan ->
            RadioRow(
                label = stringResource(adhan.labelRes),
                // Its own row is ticked. A stored adhan from the other school (not reachable today, setSect
                // moves it) ticks this school's first row, so the group is never left unticked.
                selected = builtIn == adhan ||
                    (builtIn != null && sound.sect !in builtIn.sects && adhan == BuiltInAdhan.forSect(sound.sect).first()),
                onSelect = { sound.onPickBuiltIn(adhan) },
            )
        }
        RadioRow(
            label = stringResource(R.string.settings_alarm_sound_phone),
            supporting = phoneTitle.takeIf { builtIn == null },
            selected = builtIn == null,
            onSelect = sound.onPickPhone,
        )
    }
    SoundPreview(uri = sound.uri, alarm = sound.alarm, respectsSilent = sound.respectsSilent)
    sound.onSetRespectsSilent?.let { PlayOnSilentRow(sound.respectsSilent, it) }
}

/**
 * "Play on silent", off by default: a phone on silent, vibrate or Do Not Disturb gets the notification
 * and vibration only, unless the user turns this on. Positive wording over the old "Stay quiet when your
 * phone is silent", which read as a double negative beside an Alarm choice (owner, 17 Oct 2026). Stored
 * inverted, as `alarmRespectsSilent`, so every existing user keeps the choice they made.
 */
@Composable
private fun PlayOnSilentRow(respectsSilent: Boolean, onSetRespectsSilent: (Boolean) -> Unit) {
    SwitchRow(
        title = stringResource(R.string.settings_alarm_play_on_silent),
        subtitle = stringResource(R.string.settings_alarm_play_on_silent_desc),
        checked = !respectsSilent,
        onCheckedChange = { onSetRespectsSilent(!it) },
        horizontalPadding = 0.dp,
    )
}

/**
 * The suhoor reminder: off, or 15, 30, 45 or 60 minutes before Fajr, and how it announces itself.
 *
 * It is a second heads up and not a ruling: suhoor ends at Fajr, and the reminder is simply earlier
 * than that by the amount the person picked. Its sound is chosen here, not on the Notification sound or
 * Alarm sound row: the phone's usual tone, or the school's adhan only if the person picks it (owner,
 * 21 Oct 2026). Until then it used those rows, so a person with the adhan for prayers heard the adhan an
 * hour before Fajr.
 */
@Composable
private fun SuhoorDialog(
    minutes: Int,
    style: AlertStyle,
    adhan: Boolean,
    respectsSilent: Boolean,
    onSetMinutes: (Int) -> Unit,
    onSetStyle: (AlertStyle) -> Unit,
    onSetAdhan: (Boolean) -> Unit,
    onSetRespectsSilent: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    ChooserDialog(title = stringResource(R.string.settings_suhoor), onDismiss = onDismiss) {
        Text(
            text = stringResource(R.string.settings_suhoor_help),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.Group))
        Column(Modifier.selectableGroup()) {
            AppSettings.SUHOOR_CHOICES.forEach { choice ->
                RadioRow(
                    label = suhoorChoiceLabel(choice),
                    selected = minutes == choice,
                    onSelect = { onSetMinutes(choice) },
                )
            }
        }
        if (minutes > 0) {
            HorizontalDivider(Modifier.padding(vertical = Space.Related))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Space.Related),
                verticalArrangement = Arrangement.spacedBy(Space.Related),
                modifier = Modifier.selectableGroup(),
            ) {
                ChoiceChip(
                    label = stringResource(R.string.alert_style_notification),
                    selected = style == AlertStyle.NOTIFICATION,
                    onClick = { onSetStyle(AlertStyle.NOTIFICATION) },
                )
                ChoiceChip(
                    label = stringResource(R.string.alert_style_alarm),
                    selected = style == AlertStyle.ALARM,
                    onClick = { onSetStyle(AlertStyle.ALARM) },
                )
            }
            Spacer(Modifier.height(Space.Related))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Space.Related),
                verticalArrangement = Arrangement.spacedBy(Space.Related),
                modifier = Modifier.selectableGroup(),
            ) {
                // The phone's own sound for the style chosen: its alarm sound for an Alarm (the channel
                // plays resolveAlarmSound("")), its notification tone otherwise.
                ChoiceChip(
                    label = stringResource(
                        if (style == AlertStyle.ALARM) R.string.settings_alarm_sound_default else R.string.settings_notification_sound_default,
                    ),
                    selected = !adhan,
                    onClick = { onSetAdhan(false) },
                )
                ChoiceChip(
                    label = stringResource(R.string.adhan_builtin),
                    selected = adhan,
                    onClick = { onSetAdhan(true) },
                )
            }
            // The same "Play on silent" as the Alarm sound row's, here too, because that row only shows
            // while a prayer is an Alarm: without this, a person whose only alarm is the suhoor reminder
            // could never turn it on (independent review, 21 Oct 2026).
            if (style == AlertStyle.ALARM) PlayOnSilentRow(respectsSilent, onSetRespectsSilent)
        }
    }
}

/**
 * Whether this location has any day in the coming year that must be projected from another
 * latitude — which is the only condition under which the alarm-on-approximate-days switch
 * means anything.
 *
 * A full 365-day sweep rather than a latitude threshold or a solstice probe. Both of those
 * were considered: a threshold would have to be method-dependent, because the reference
 * latitude is (45 under the Islamic Fiqh Council, 60 under Moonsighting Committee), and a
 * two-solstice probe assumes the worst day of the year is a solstice, which is *nearly*
 * true but not something worth asserting when the exact answer is this cheap. The engine is
 * pure arithmetic, the sweep is a few milliseconds, it runs behind `remember` keyed on the
 * only two inputs that can change it, and it is computed only when the dialog is open.
 *
 * ponytail: no threshold constant, no test pinning a physical claim, no way to be subtly
 * wrong at one latitude in one hemisphere. Ask the engine the actual question.
 */
@Composable
private fun rememberHasApproximateDays(settings: AppSettings): Boolean {
    val coordinates = settings.coordinates
    val prefs = settings.calculationPrefs
    return remember(coordinates, prefs) { settings.hasApproximateDays(LocalDate.now()) }
}

/** The year-long sweep behind [rememberHasApproximateDays], separated so it can be tested. */
internal fun AppSettings.hasApproximateDays(from: LocalDate): Boolean {
    val coordinates = coordinates ?: return false
    return runCatching {
        PrayerEngine.computeRange(coordinates, from, DAYS_IN_YEAR, calculationPrefs)
            .any { it.approximated }
    }.getOrDefault(false)
}

/** 366, not 365: a leap year must not be the one that hides a day. */
private const val DAYS_IN_YEAR = 366

/**
 * One prayer, three mutually exclusive answers.
 *
 * Chips in a FlowRow rather than a Row of radio buttons: three labelled radios do not fit
 * across a phone beside a prayer name at a raised system font size, and the one that would
 * be clipped is "Alarm" — the whole reason anyone opens this.
 */
@Composable
private fun AlertChoiceRow(
    label: String,
    selected: AlertStyle?,
    onSelect: (AlertStyle?) -> Unit,
) {
    Column(Modifier.padding(vertical = Space.Related)) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(Space.Related))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Space.Related),
            verticalArrangement = Arrangement.spacedBy(Space.Related),
            modifier = Modifier.selectableGroup(),
        ) {
            ChoiceChip(
                label = stringResource(R.string.alert_style_off),
                spokenAs = stringResource(R.string.alert_choice_a11y, stringResource(R.string.alert_style_off), label),
                selected = selected == null,
                onClick = { onSelect(null) },
            )
            ChoiceChip(
                label = stringResource(R.string.alert_style_notification),
                spokenAs = stringResource(R.string.alert_choice_a11y, stringResource(R.string.alert_style_notification), label),
                selected = selected == AlertStyle.NOTIFICATION,
                onClick = { onSelect(AlertStyle.NOTIFICATION) },
            )
            ChoiceChip(
                label = stringResource(R.string.alert_style_alarm),
                spokenAs = stringResource(R.string.alert_choice_a11y, stringResource(R.string.alert_style_alarm), label),
                selected = selected == AlertStyle.ALARM,
                onClick = { onSelect(AlertStyle.ALARM) },
            )
        }
    }
}

/**
 * The one dialog shape every chooser uses. Scrollable, because the method list is long
 * and a raised system font size makes even the short ones taller than a phone.
 */
@Composable
internal fun ChooserDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
        },
        title = { DialogTitle(title, onDismiss) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { content() } },
    )
}

// --- small building blocks -------------------------------------------------------------

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        // Same voice as the Settings section titles (SettingsList): Quiet Glass retired the
        // letterspaced green label, and two dialogs still had it (research F22).
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(vertical = Space.Related)
            .semantics { heading() },
    )
}

/**
 * One option in a small horizontal set: the per-prayer alert picker and the suhoor style.
 *
 * `selectable`, not `clickable`: a screen reader should announce "selected" on the active
 * chip, and a set of chips is one choice rather than three independent buttons.
 */
@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit, spokenAs: String? = null) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
        modifier = Modifier
            // Grows the touch target to the 48dp minimum without growing the chip itself.
            // A chip this size draws at about 40dp, which reads fine and misses the
            // accessibility floor — the two are separate measurements and only one of
            // them is visible.
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(if (selected) scheme.secondaryContainer else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) scheme.primary else scheme.outline,
                shape = RoundedCornerShape(50),
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            // Five rows of "Notification, radio button" were indistinguishable by ear; this
            // says "Alarm for Fajr" (research D4).
            .then(if (spokenAs != null) Modifier.semantics { contentDescription = spokenAs } else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

/**
 * A settings row. Anything tappable carries a chevron, so "this opens something" never
 * has to be guessed at from the text alone.
 */
@Composable
private fun SettingRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
    onClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .heightIn(min = 56.dp)
            .padding(horizontal = horizontalPadding, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (onClick != null) {
            Spacer(Modifier.width(12.dp))
            Icon(
                Icons.AutoMirrored.Outlined.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            // toggleable so a screen reader hears "on" or "off" (research D3).
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 56.dp)
            .padding(horizontal = horizontalPadding, vertical = 8.dp),
    ) {
        // Same 22dp icon and 16dp gutter as SettingRow, so titles in a group line up
        // whether the row ends in a chevron or a switch.
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}

private fun versionName(context: android.content.Context): String = runCatching {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
}.getOrDefault("")

/**
 * Resolves a saved ringtone URI back to the name the user saw when they picked it.
 *
 * Returns null when nothing is set, and also when the tone has since been deleted or
 * lives on a card that is not mounted, so the caller falls back to the generic hint
 * rather than showing a blank row.
 */
@Composable
private fun rememberRingtoneTitle(uri: String): String? {
    val context = LocalContext.current
    return remember(uri) {
        if (uri.isBlank()) {
            null
        } else {
            runCatching {
                RingtoneManager.getRingtone(context, uri.toUri())?.getTitle(context)
            }.getOrNull()?.takeIf { it.isNotBlank() }
        }
    }
}

/**
 * "Match your mosque": the per-prayer corrections.
 *
 * Until 3 Nov 2026 the Hijri date shift lived here too, on the argument that from where the user is
 * standing both answer "my mosque says something different" and that asking them to choose between
 * minutes and days first was unfair. Ali reversed that: Muslim Pro and Al Adhan keep the date shift with
 * the dates, so it now sits at the foot of the Islamic dates sheet ([IslamicDatesSheet]) and every
 * "Shift the date" button routes there. What was given up: the date shift is no longer visible from this
 * dialog or its Settings summary. Do not move it back without asking him.
 *
 * Under each prayer is its calculated time and, once adjusted, "now" the corrected one, so a board time
 * can be compared without leaving the dialog.
 *
 * Steppers rather than a text field or a slider. A field invites "12:45" into a box that
 * wants "5" and needs validation, an error state and a keyboard; a slider cannot be landed
 * on an exact minute with a thumb. Two buttons and a number can only ever produce a legal
 * value, need no keyboard at all, and are the easiest thing on this screen to hit — which
 * matters, because the person reaching for this feature is often reading a printed
 * timetable in one hand.
 */
@Composable
private fun AdjustmentsDialog(
    adjustments: Map<PrayerSlot, Int>,
    /** Today's uncorrected times, or null before there is a location to calculate for. */
    calculated: Map<PrayerSlot, Instant>?,
    onSetAdjustment: (PrayerSlot, Int) -> Unit,
    onReset: () -> Unit,
    onChooseMethod: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val zone = remember { ZoneId.systemDefault() }
    // Which prayer's time dial is open, and which prayer's board time was too far away.
    // Saveable so rotating the phone mid-entry does not throw the user back to the list.
    var picking by rememberSaveable { mutableStateOf<PrayerSlot?>(null) }
    var tooFar by rememberSaveable { mutableStateOf<PrayerSlot?>(null) }
    var choosingPrayer by rememberSaveable { mutableStateOf(false) }
    ChooserDialog(title = stringResource(R.string.settings_adjustments), onDismiss = onDismiss) {
        Text(
            text = stringResource(R.string.settings_adjustments_help),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = Space.Group),
        )
        // One button for the whole list, not one per prayer: the owner chose this from screenshots
        // on 19 Oct 2026 over a time button under each prayer (six more green buttons on a calm
        // dialog). It opens "Which prayer?", then the clock (DESIGN_SYSTEM §9).
        if (calculated != null) {
            CtaButton(onClick = { choosingPrayer = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(Space.Related))
                Text(stringResource(R.string.adjustment_use_board))
            }
            Spacer(Modifier.height(Space.Group))
        }

        PrayerSlot.entries.forEach { slot ->
            val minutes = adjustments[slot] ?: 0
            val label = slot.label(context)
            // Calculated time, then "now" the corrected one when it differs: "5:50 pm · now 5:53 pm".
            // Non breaking spaces keep "3:26 am" and "now 3:26 am" whole, so the line wraps only at the
            // dot. Each part is bidi isolated: in Urdu the 12 hour clock starts with Latin "PM", which
            // would otherwise set the whole line left to right and put "now" beside the wrong time.
            val timeLine = calculated?.get(slot)?.let { at ->
                val base = TimeFormat.clock(context, at, zone).noBreak().bidiIsolated()
                if (minutes == 0) base else stringResource(
                    R.string.settings_value_pair,
                    base,
                    stringResource(
                        R.string.adjustment_now_time,
                        TimeFormat.clock(context, at.plusSeconds(60L * minutes), zone).noBreak().bidiIsolated(),
                    ),
                )
            }
            StepperRow(
                label = label,
                supporting = timeLine,
                value = minuteLabel(minutes),
                canDecrease = minutes > -CalculationPrefs.MAX_ADJUSTMENT_MINUTES,
                canIncrease = minutes < CalculationPrefs.MAX_ADJUSTMENT_MINUTES,
                onDecrease = {
                    tooFar = null
                    onSetAdjustment(slot, minutes - 1)
                },
                onIncrease = {
                    tooFar = null
                    onSetAdjustment(slot, minutes + 1)
                },
            )
            if (abs(minutes) >= CalculationPrefs.MAX_ADJUSTMENT_MINUTES || tooFar == slot) {
                LimitNote(onChooseMethod)
            }
        }

        if (adjustments.isNotEmpty()) {
            // Its own row, full width (so centred), a Section below the steppers it resets: the
            // owner asked for it wider and easier to press (18 Oct 2026). Full width is also the
            // DESIGN_SYSTEM 4.1 rule for a button alone on its line.
            Spacer(Modifier.height(Space.Section))
            CtaButton(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_adjustments_reset))
            }
        }
    }

    if (choosingPrayer && calculated != null) {
        // Each prayer with the time it shows now, so the user can compare it with the board.
        ChooserDialog(title = stringResource(R.string.adjustment_which_prayer), onDismiss = { choosingPrayer = false }) {
            PrayerSlot.entries.forEach { slot ->
                val at = calculated[slot] ?: return@forEach
                RadioRow(
                    label = slot.label(context),
                    supporting = TimeFormat.clock(context, at.plusSeconds(60L * (adjustments[slot] ?: 0)), zone),
                    selected = false,
                    onSelect = {
                        choosingPrayer = false
                        picking = slot
                    },
                )
            }
        }
    }

    val pickingSlot = picking
    val pickingBase = pickingSlot?.let { calculated?.get(it) }
    if (pickingSlot != null && pickingBase != null) {
        TimeEntryDialog(
            title = stringResource(R.string.adjustment_pick_time_title, pickingSlot.label(context)),
            // Opens on what the screen shows now, so a small change is a small move on the dial.
            initial = pickingBase.plusSeconds(60L * (adjustments[pickingSlot] ?: 0)).atZone(zone).toLocalTime(),
            // Same rule as every clock in the app: the device's 12/24 setting (TimeFormat.clock).
            is24Hour = DateFormat.is24HourFormat(context.applicationContext),
            onConfirm = { time ->
                picking = null
                when (val fit = AdjustmentFit.fit(pickingBase, time, zone)) {
                    is AdjustmentFit.Result.Within -> {
                        tooFar = null
                        onSetAdjustment(pickingSlot, fit.minutes)
                    }
                    // Nothing is stored. The note under the row says why and where to go next.
                    AdjustmentFit.Result.TooFar -> tooFar = pickingSlot
                }
            },
            onDismiss = { picking = null },
        )
    }
}

/**
 * Shown under a prayer that has reached the limit, or whose board time was past it.
 *
 * Visible without a tap on purpose: a disabled button receives no taps, so an explanation
 * that waited for one would never appear. Announced politely to a screen reader because
 * "nothing happened" is the worst thing to leave someone with when they cannot see that the
 * button went grey. It names no method and declares no time right or wrong, per §5.17: it says
 * what a gap this size usually is and offers the one door that deals with it.
 */
@Composable
private fun LimitNote(onChooseMethod: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = Space.Related)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Text(
            text = stringResource(R.string.adjustment_limit_note, CalculationPrefs.MAX_ADJUSTMENT_MINUTES),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.Related))
        // Alone on its line, so full width (DESIGN_SYSTEM 4.1).
        CtaButton(onClick = onChooseMethod, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.adjustment_choose_method))
        }
    }
}

/**
 * The time dial for "the time on your mosque's board". A dial, not a text field, so "12:45"
 * can never be typed into a box that wants "5". Scrollable, because the dial is tall and a
 * raised system font size makes the dialog taller than a phone in landscape.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeEntryDialog(
    title: String,
    initial: LocalTime,
    is24Hour: Boolean,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    // Material's clock formats its numbers with the JVM's default locale and takes none of ours
    // (Material3 1.4.0, `toLocalString`, read in its bytecode on 19 Oct 2026), so on a phone set to
    // ar-EG it drew Eastern Arabic digits in an app whose digits are Western on every other screen
    // (AppLocale, CLAUDE.md). Measured on the emulator, then fixed: while the clock is open the
    // default is the app's own language, and it is put back when the clock closes. The phone's
    // locale is read from LocaleList, which holds the same value.
    val appLocale = AppLocale.of(LocalContext.current)
    val phoneLocale = remember { LocaleList.getDefault()[0].also { Locale.setDefault(appLocale) } }
    DisposableEffect(Unit) { onDispose { Locale.setDefault(phoneLocale) } }
    val state = rememberTimePickerState(initial.hour, initial.minute, is24Hour)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { DialogTitle(title, onDismiss) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // The dial's text sits in boxes of a fixed size, so at 2.0 text "a.m." was cut to "a."
                // (emulator, 19 Oct 2026). Its text is capped at 1.3 times, still large; the title and
                // the button above and below it keep the user's full size.
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.3f)),
                ) {
                    // The stock dial draws the chosen a.m./p.m. in the tertiary (amber) family, and
                    // amber means a warning in this app (DESIGN_SYSTEM §1), so it uses the green roles.
                    // Always the upright layout. Left to choose, Material picks its sideways layout
                    // in landscape, which needs about 520dp of width; the dialog has about 320, so
                    // the dial covered the minutes and hid a.m./p.m. (emulator, 19 Oct 2026). Upright
                    // it is taller than a landscape screen, which this Column already scrolls.
                    TimePicker(
                        state = state,
                        layoutType = TimePickerLayoutType.Vertical,
                        colors = TimePickerDefaults.colors(
                            periodSelectorSelectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            periodSelectorSelectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }
        },
        confirmButton = {
            CtaButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_set_time))
            }
        },
    )
}

/**
 * One label with a minus, a value and a plus.
 *
 * The value carries the whole row's accessibility label because a screen reader landing on
 * a bare "+5 min" between two icon buttons has no way to know which prayer it belongs to.
 * It is a polite live region, so pressing plus or minus is answered with the new value
 * ("Dhuhr, +2 min", with the language's own comma). Until 19 Oct 2026 this comment said so
 * and the code did neither: with TalkBack, a press changed the number and said nothing
 * (emulator, 19 Oct 2026). The dash that means no change is read as the words, not as
 * "em dash". "Reset all" may announce several rows at once; each is true, and it follows a
 * tap, so that is accepted (independent review, 19 Oct 2026).
 */
@Composable
internal fun StepperRow(
    label: String,
    value: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    /** A second line under the label, e.g. the prayer's time. */
    supporting: String? = null,
) {
    // From 1.5x text the label and its time take the full width and the controls sit under them:
    // beside the controls "Maghrib" broke mid word and "12:19 pm" onto two lines (emulator, 2x, 3 Nov 2026).
    val stacked = LocalDensity.current.fontScale >= 1.5f
    val labelBlock: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            if (supporting != null) {
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    // The language's own list comma: "، " in Urdu and Arabic.
    val separator = stringResource(R.string.list_separator)
    val controls: @Composable (Modifier) -> Unit = { modifier ->
        Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            FilledIconButton(onClick = onDecrease, enabled = canDecrease, colors = ctaIconButtonColors()) {
                Icon(
                    Icons.Outlined.Remove,
                    contentDescription = stringResource(R.string.action_decrease, label),
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                // At least wide enough for "-30 min" so the plus button does not shuffle sideways as
                // the number grows a digit or loses its sign; it grows with the text size and never
                // wraps ("0 min" broke onto two lines in a fixed 64dp box at 2x text, 3 Nov 2026).
                softWrap = false,
                modifier = Modifier
                    .padding(horizontal = Space.Related)
                    .widthIn(min = 64.dp)
                    .semantics {
                        contentDescription = label + separator + value
                        liveRegion = LiveRegionMode.Polite
                    },
            )
            FilledIconButton(onClick = onIncrease, enabled = canIncrease, colors = ctaIconButtonColors()) {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.action_increase, label),
                )
            }
        }
    }
    if (stacked) {
        Column(Modifier.fillMaxWidth().padding(vertical = Space.Tight)) {
            labelBlock(Modifier.fillMaxWidth())
            Spacer(Modifier.height(Space.Related))
            controls(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = Space.Tight),
        ) {
            labelBlock(Modifier.weight(1f))
            controls(Modifier)
        }
    }
}

private fun String.noBreak() = replace(' ', '\u00A0')

/** "+5 min", "-3 min", or "0 min" for no change. */
@Composable
private fun minuteLabel(minutes: Int): String = when {
    minutes == 0 -> stringResource(R.string.adjustment_zero_minutes)
    else -> stringResource(R.string.adjustment_minutes, minutes)
}

/** "+1 day", "-2 days", or "0 days". Plural-aware, because Arabic and Urdu are not English. */
@Composable
internal fun dayLabel(days: Int): String = when {
    days == 0 -> stringResource(R.string.adjustment_zero_days)
    else -> pluralStringResource(R.plurals.adjustment_days, abs(days), days)
}

/** The settings-row summary: what is set, without opening the dialog. */
@Composable
private fun adjustmentSummary(adjustments: Map<PrayerSlot, Int>): String {
    val count = adjustments.count { it.value != 0 }
    return if (count == 0) stringResource(R.string.settings_adjustments_none)
    else pluralStringResource(R.plurals.adjustment_summary_times, count, count)
}
