package com.sajdatime.wear

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.os.SystemClock
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.sajdatime.core.AppLocale
import com.sajdatime.core.Coordinates
import com.sajdatime.core.Madhab
import com.sajdatime.core.PrayerSlot
import com.sajdatime.core.QiblaEngine
import com.sajdatime.core.QiblaGuidance
import com.sajdatime.core.R as CoreR
import com.sajdatime.core.Sect
import com.sajdatime.core.labelRes
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val PAGE_TIMES = 0
private const val PAGE_QIBLA = 1

/**
 * Content padding for a [ScalingLazyColumn] on a round watch, used with `autoCentering = null`.
 *
 * ScalingLazyColumn's default auto-centring reserves roughly half a screen of trailing space
 * so the final item can come to rest in the middle. At the bottom of a list that space has to
 * come from somewhere, and where it comes from is the top: everything above the last item is
 * hoisted into the narrow cap of the circle, which is also where AppScaffold paints the watch
 * face clock. On the 227dp round at font scale 1.3 that put "Sunni · Shafi'i" directly
 * underneath the time — grey on green, unreadable — and pressed the top of the button flat
 * against the rim. It was wrong on the 192dp round too, just less legibly so.
 *
 * With auto-centring off the list simply stops when its last item reaches the bottom inset,
 * so nothing is lifted anywhere. The insets then have to do the work auto-centring was doing:
 * keep the first and last items off the rim.
 *
 * The bottom inset is a *share of the screen*, not a fixed dp, and that is the whole point. A
 * round display loses width fastest near its edge — on a 227dp watch the usable chord is
 * 199dp at 26% up from the bottom, 123dp at 8%, and 77dp at 3% — so the inset that keeps a
 * wide item inside the glass has to be proportional to the diameter, not constant.
 *
 * 20% is a verified value, not a derived one. It was 26% until 17 Oct 2026, when captures at
 * font scale 1.3 (in English and the four translations) showed the disclaimer's first line under
 * the clock at the bottom of the scroll: lowering the stop by 6% clears it fully on the 227dp
 * round and mostly on the 192dp one, with the school button still inside the glass on both and
 * `tools/wear-round-check.py` passing every capture. On the 192dp round at 1.3 the disclaimer's
 * top line still meets the clock at the very end of the scroll; it is read in full on the way
 * past, and the button below it, the thing to tap, stays clear (see the item order below). It is not claimed to be the minimum, and it should not be
 * trimmed on arithmetic alone — pull it down and the last item drifts towards the rim, push
 * it up and the list scrolls further, which is what put the button under the clock to begin
 * with. Both directions fail, so re-run `tools/wear-verify.sh` before changing it.
 *
 * ponytail: a plain function over LocalConfiguration rather than Horologist's responsive
 * padding helpers — two numbers do not justify the dependency, and the Wear Compose guidance
 * is explicit that the Horologist layout libraries should not be used with Material3.
 */
@Composable
private fun roundListPadding(fromScaffold: PaddingValues): PaddingValues = PaddingValues(
    top = fromScaffold.calculateTopPadding(),
    bottom = (LocalConfiguration.current.screenHeightDp * 0.20f).dp,
)

/**
 * False while the watch is dimmed or off. From the system's own screen broadcasts, and read live, never taken from the message. Not
 * androidx's ambient helpers: those would also make the app stay on show on Wear OS 5 and older, where the system rightly covers it
 * with its clock.
 */
@Composable
private fun screenIsInteractive(): Boolean {
    val context = LocalContext.current
    val power = remember(context) { ContextCompat.getSystemService(context, PowerManager::class.java) }
    var interactive by remember { mutableStateOf(power?.isInteractive != false) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                interactive = power?.isInteractive != false
            }
        }
        val filter = IntentFilter(Intent.ACTION_SCREEN_ON).apply { addAction(Intent.ACTION_SCREEN_OFF) }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        interactive = power?.isInteractive != false // it may have changed before the receiver was there
        onDispose { context.unregisterReceiver(receiver) }
    }
    // Up to Wear OS 5 the page can be back in front before the broadcast arrives: read it there too, so the arrow does not wait.
    LifecycleResumeEffect(power) {
        interactive = power?.isInteractive != false
        onPauseOrDispose { }
    }
    return interactive
}

/** The two settings screens opened from the times list. */
private enum class SettingsPage { NONE, SCHOOL, LOCATION }

@Composable
fun WearApp(viewModel: WearViewModel, onRequestLocationPermission: () -> Unit = {}) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Two pages, swiped left and right. On a small round screen this beats a menu.
    val pager = rememberPagerState(pageCount = { 2 })
    var settingsPage by rememberSaveable { mutableStateOf(SettingsPage.NONE) }

    // Off when the wrist drops, afresh when it comes back (Fable review, 1 Jan 2027). Left running, the smoothed field met a new
    // wrist position with the old rotation and could ask for a figure of eight; the sensors also ran with the screen off.
    // Two ways a wrist drop shows: up to Wear OS 5 the activity is paused; Wear OS 6 keeps it resumed and on show, dimmed.
    val interactive = screenIsInteractive()
    LifecycleResumeEffect(pager.currentPage, state.settings.coordinates, interactive) {
        viewModel.setQiblaVisible(interactive && pager.currentPage == PAGE_QIBLA)
        onPauseOrDispose { viewModel.setQiblaVisible(false) }
    }

    // Back from a settings screen returns to the times rather than closing the app.
    BackHandler(enabled = settingsPage != SettingsPage.NONE) { settingsPage = SettingsPage.NONE }

    AppScaffold {
        // Full screens rather than more pager pages. Two pages are already the most a user
        // will discover by swiping; a setting they touch once does not deserve to sit
        // permanently between the times and the Qibla.
        when (settingsPage) {
            SettingsPage.SCHOOL -> {
                SchoolPage(
                    sect = state.settings.sect,
                    madhab = state.settings.madhab,
                    onSelectSect = viewModel::setSect,
                    onSelectMadhab = viewModel::setMadhab,
                    onDone = { settingsPage = SettingsPage.NONE },
                )
                return@AppScaffold
            }

            SettingsPage.LOCATION -> {
                LocationPage(
                    state = state,
                    onChoose = { source ->
                        // Asked here, on the tap, so the question appears as the answer to it.
                        if (source == LocationSource.WATCH && !viewModel.watchLocationAllowed()) {
                            onRequestLocationPermission()
                        }
                        viewModel.chooseLocation(source)
                    },
                    onDone = { settingsPage = SettingsPage.NONE },
                )
                return@AppScaffold
            }

            SettingsPage.NONE -> Unit
        }
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            when (page) {
                PAGE_TIMES -> TimesPage(
                    state = state,
                    onUseDefaultLocation = viewModel::useDefaultLocation,
                    onChooseLocation = { settingsPage = SettingsPage.LOCATION },
                    onChooseSchool = { settingsPage = SettingsPage.SCHOOL },
                )

                else -> QiblaPage(state)
            }
        }
    }
}

@Composable
private fun TimesPage(
    state: WearUiState,
    onUseDefaultLocation: () -> Unit,
    onChooseLocation: () -> Unit,
    onChooseSchool: () -> Unit,
) {
    // initialCenterItemIndex = 0, not the default 1: ScalingLazyColumn otherwise opens
    // centred on the second item, which scrolls the countdown card up under the watch face
    // clock. With autoCentering off (see roundListPadding) the list already opens at the
    // top and this is belt and braces, but it costs nothing and it is the setting that
    // matches the padding. This is the first thing a user sees when they raise their
    // wrist, so it has to be right on launch and not one flick later.
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val context = LocalContext.current

    ScreenScaffold(scrollState = listState) { contentPadding ->
        if (state.locating) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.wear_locating),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            return@ScreenScaffold
        }

        if (state.needsLocation) {
            NoLocation(onUseDefaultLocation)
            return@ScreenScaffold
        }

        val today = state.today
        val next = state.next
        val current = state.current

        ScalingLazyColumn(
            state = listState,
            autoCentering = null,
            contentPadding = roundListPadding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    // Clears the watch face clock that AppScaffold draws along the top.
                    // Without this the prayer name sits underneath it and is unreadable.
                    //
                    // 16dp, not the 44dp this used to be. The larger figure was paying for
                    // auto-centring, which opened the list already scrolled and ate most of
                    // it; with auto-centring off the list starts where it is put, and 44dp
                    // on top of the scaffold's own inset pushed the first screen down far
                    // enough to lose two prayer rows off the bottom of a 192dp watch. On a
                    // screen this small, rows the user can see without scrolling are the
                    // whole point.
                    modifier = Modifier.padding(top = 16.dp),
                ) {
                    Text(
                        text = next?.slot?.let { stringResource(it.labelRes) } ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = next?.let { countdown(state.now, it.at) } ?: "",
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Text(
                        text = next?.let { clock(context, it.at) } ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }

            if (today != null) {
                // Above the polar circles every time below was projected from another
                // latitude, and until this was added the watch was the only surface that did
                // not say so — the phone shows a banner, the PDF a footnote, the alert a
                // header, and the tile prints "About 5:14", while this list printed six times
                // that looked measured. DayPrayerTimes' own contract requires the UI to say
                // so, and three surfaces telling the truth while the one on the wrist stays
                // quiet is the worst arrangement of the four.
                //
                // Here, above the times, rather than down beside the disclaimer — which is
                // where it was first put, and screenshotting it is what settled the question.
                // Placed after the times it is off-screen at the scroll extreme and passes
                // under the watch face clock on the way there, so the one line that says
                // "do not trust these to the minute" was the one line you had to hunt for.
                // It costs two prayer rows off the first screen, but only for the users it
                // appears to, and for them it is the most important line on the watch.
                today.approximatedFrom?.let { from ->
                    item {
                        Text(
                            text = stringResource(R.string.wear_polar_notice, from.roundToInt()),
                            style = MaterialTheme.typography.bodyExtraSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                        )
                    }
                }

                items(PrayerSlot.entries.filter { it.isPrayer }) { slot ->
                    val at = today.times[slot] ?: return@items
                    // The current prayer, as the phone's Times screen and widgets highlight it (1.7.0).
                    val isCurrent = slot == current
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(slot.labelRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        Text(
                            text = clock(context, at),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }

                // The place these times are for, and the way to change it. Until 1.5.0 the watch
                // never said, and nothing on it could change it (see LocationSource).
                //
                // Here, between the times and the disclaimer, and not at the foot of the list. The
                // foot is the school button's, for the reasons given above it: at the end of the
                // scroll the last item rests on the bottom inset and the one before it rises into
                // the cap of the circle, under the clock, which is what the disclaimer is there to
                // absorb. A second button at the foot would be that item. In the middle it passes
                // through the centre of the screen on the way down, which is where a round list is
                // meant to be tapped, and the first screen and the end of the scroll are as they were.
                item {
                    Button(
                        onClick = onChooseLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_place),
                                // The secondary label says "Location", so the pin needs no words.
                                contentDescription = null,
                            )
                        },
                        secondaryLabel = {
                            Text(
                                text = stringResource(R.string.wear_location),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        label = {
                            Text(
                                text = placeText(
                                    state.settings.coordinates,
                                    state.settings.cityName,
                                    unnamed = if (state.settings.coordinates == state.settings.phoneCoordinates) {
                                        R.string.wear_place_phone
                                    } else {
                                        R.string.wear_place_watch
                                    },
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }

                item {
                    Text(
                        text = stringResource(R.string.wear_disclaimer),
                        style = MaterialTheme.typography.bodyExtraSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    )
                }

                // Always visible, at the end of the times it produced. A watch that never
                // received the phone's settings is otherwise indistinguishable from one
                // that did, and the difference is over an hour of Asr.
                //
                // Last, not second-to-last, and that ordering is load-bearing. At the
                // bottom of the scroll the list is anchored from below: the final item
                // rests on the bottom inset and everything else stacks upwards from it, so
                // whichever item is second-to-last is the one that ends up against the top
                // of the screen — under the clock AppScaffold paints there, in the narrow
                // cap of the circle. With the button there, a 192dp watch at font scale 1.3
                // printed the time straight through "Sunni · Hanafi".
                //
                // Padding cannot fix this from either side: above the button it changes
                // nothing (the anchor is below it) and below the button it pushes the
                // button further up. The only thing that moves the button down is putting
                // something taller after it. The disclaimer is that something — three or
                // four wrapped lines against the button's one — and it is the better
                // casualty of the two: it is read on the way past rather than aimed at,
                // and it is still shown in full, in the same list, immediately above.
                // What must never end up illegible is the control the user has to hit.
                item {
                    Button(
                        onClick = onChooseSchool,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        label = {
                            Text(
                                text = schoolSummary(state.settings.sect, state.settings.madhab),
                                style = MaterialTheme.typography.labelMedium,
                                textAlign = TextAlign.Center,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun schoolSummary(sect: Sect, madhab: Madhab): String = when (sect) {
    Sect.SHIA -> stringResource(R.string.wear_sect_shia)
    Sect.SUNNI -> stringResource(
        R.string.wear_school_pair,
        stringResource(R.string.wear_sect_sunni),
        stringResource(madhabLabelRes(madhab)),
    )
}

private fun madhabLabelRes(madhab: Madhab): Int = when (madhab) {
    Madhab.HANAFI -> R.string.wear_madhab_hanafi
    Madhab.SHAFII -> R.string.wear_madhab_shafii
    Madhab.MALIKI -> R.string.wear_madhab_maliki
    Madhab.HANBALI -> R.string.wear_madhab_hanbali
}

/**
 * Sect and madhab, chosen on the watch. Same two-step shape as the phone: pick Sunni or
 * Shia, and only Sunni goes on to offer a madhab, because Jafari has no madhab to pick.
 */
@Composable
private fun SchoolPage(
    sect: Sect,
    madhab: Madhab,
    onSelectSect: (Sect) -> Unit,
    onSelectMadhab: (Madhab) -> Unit,
    onDone: () -> Unit,
) {
    val listState = rememberScalingLazyListState()
    ScreenScaffold(scrollState = listState) { contentPadding ->
        ScalingLazyColumn(
            state = listState,
            autoCentering = null,
            contentPadding = roundListPadding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Text(
                    text = stringResource(R.string.wear_school),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 44.dp, bottom = 4.dp),
                )
            }
            items(Sect.entries.toList()) { entry ->
                ChoiceChip(
                    label = stringResource(
                        if (entry == Sect.SUNNI) R.string.wear_sect_sunni else R.string.wear_sect_shia,
                    ),
                    isSelected = sect == entry,
                    onClick = { onSelectSect(entry) },
                )
            }
            if (sect == Sect.SUNNI) {
                item {
                    Text(
                        text = stringResource(R.string.wear_madhab_note),
                        style = MaterialTheme.typography.bodyExtraSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
                items(Madhab.entries.toList()) { entry ->
                    ChoiceChip(
                        label = stringResource(madhabLabelRes(entry)),
                        isSelected = madhab == entry,
                        onClick = { onSelectMadhab(entry) },
                    )
                }
            }
            item {
                Button(
                    onClick = onDone,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    label = {
                        Text(
                            text = stringResource(android.R.string.ok),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
            }
        }
    }
}

/** A place in words: the city, Makkah in the watch's language, or what kind of place it is. */
@Composable
private fun placeText(
    coordinates: Coordinates?,
    name: String,
    unnamed: Int = R.string.wear_place_watch,
): String = when (val label = placeLabel(coordinates, name)) {
    null -> stringResource(R.string.wear_no_location_title)
    PlaceLabel.Makkah -> stringResource(R.string.wear_place_makkah)
    is PlaceLabel.Named -> label.name
    PlaceLabel.Unnamed -> stringResource(unnamed)
}

/**
 * Where the times come from, chosen on the watch: the phone's place, this watch's own, or Makkah.
 * Same shape as [SchoolPage]. A city is chosen on the phone, not here (see [LocationSource] for why).
 */
@Composable
private fun LocationPage(
    state: WearUiState,
    onChoose: (LocationSource) -> Unit,
    onDone: () -> Unit,
) {
    val settings = state.settings
    val shown = shownSource(settings)
    val listState = rememberScalingLazyListState()
    ScreenScaffold(scrollState = listState) { contentPadding ->
        ScalingLazyColumn(
            state = listState,
            autoCentering = null,
            contentPadding = roundListPadding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Text(
                    text = stringResource(R.string.wear_location),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 44.dp, bottom = 4.dp),
                )
            }
            item {
                // Offered only once the phone has sent a place, because before that there is
                // nothing for it to mean. Disabled rather than hidden, so a watch without the
                // phone app still learns where a city can be chosen.
                val phone = settings.phoneCoordinates
                ChoiceChip(
                    label = stringResource(R.string.wear_location_phone),
                    secondaryLabel = if (phone == null) {
                        stringResource(R.string.wear_location_phone_missing)
                    } else {
                        placeText(phone, settings.phoneCityName, unnamed = R.string.wear_place_phone)
                    },
                    isSelected = shown == LocationSource.PHONE,
                    enabled = phone != null,
                    onClick = { onChoose(LocationSource.PHONE) },
                )
            }
            item {
                ChoiceChip(
                    label = stringResource(R.string.wear_location_watch),
                    secondaryLabel = if (shown == LocationSource.WATCH && state.findingWatchFix) {
                        stringResource(R.string.wear_locating)
                    } else {
                        null
                    },
                    isSelected = shown == LocationSource.WATCH,
                    onClick = { onChoose(LocationSource.WATCH) },
                )
            }
            if (shown == LocationSource.WATCH && state.watchLocationUnavailable) {
                item {
                    // The times stay on the last place meanwhile, so this says what to do rather
                    // than leaving "This watch" selected over a place it did not find.
                    Text(
                        text = stringResource(R.string.wear_location_watch_unavailable),
                        style = MaterialTheme.typography.bodyExtraSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }
            item {
                ChoiceChip(
                    label = stringResource(R.string.wear_place_makkah),
                    isSelected = shown == LocationSource.MAKKAH,
                    onClick = { onChoose(LocationSource.MAKKAH) },
                )
            }
            item {
                Button(
                    onClick = onDone,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    label = {
                        Text(
                            text = stringResource(android.R.string.ok),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
            }
        }
    }
}

/**
 * A full-width selectable row. Wear has no radio button worth using at 192dp, so the
 * selected option is carried by the filled versus outlined treatment instead.
 */
@Composable
private fun ChoiceChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    secondaryLabel: String? = null,
    enabled: Boolean = true,
) {
    val colours = if (isSelected) {
        ButtonDefaults.buttonColors()
    } else {
        ButtonDefaults.outlinedButtonColors()
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = colours,
        // Without the border the unselected options render as bare text on black and stop
        // looking tappable at all, which on a 192dp screen is the difference between an
        // option and a label.
        border = if (isSelected) null else ButtonDefaults.outlinedButtonBorder(enabled = enabled),
        // Filled versus outlined is the only visual cue, so the selected state has to be
        // stated outright for a screen reader rather than left to the colours.
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .semantics { selected = isSelected },
        secondaryLabel = secondaryLabel?.let { text ->
            {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
}

/**
 * The dead end this replaces: a watch with no fix and no paired phone showed a prompt
 * the user had no way to satisfy from the watch. Makkah is offered as an honest,
 * clearly-labelled fallback rather than nothing at all.
 */
@Composable
private fun NoLocation(onUseDefaultLocation: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.wear_no_location_title),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.wear_no_location_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onUseDefaultLocation,
            label = {
                Text(
                    text = stringResource(R.string.wear_use_makkah),
                    style = MaterialTheme.typography.labelMedium,
                )
            },
        )
    }
}

@Composable
private fun QiblaPage(state: WearUiState) {
    ScreenScaffold {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val qibla = state.qiblaBearing
            if (qibla == null) {
                Text(
                    text = stringResource(R.string.wear_qibla_needs_location),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                return@Box
            }

            // The watch has no accuracy figure for its position, so it is judged as unknown (QiblaGuidance): far from Makkah
            // the arrow is unaffected; nearer, it says so instead of pointing from a position that could be on the wrong side
            // of the Kaaba (Ali at the Kaaba on 20 Dec 2026; independent review the same day). Also covers the "Makkah"
            // choice, whose bearing to the Kaaba is meaningless.
            val from = state.settings.coordinates
            if (from == null || QiblaGuidance.verdict(from, null, preciseFix = false, precisePermission = false) !=
                QiblaGuidance.Verdict.SHOW
            ) {
                Text(
                    text = stringResource(R.string.wear_qibla_near_makkah),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                return@Box
            }

            val accuracy = state.compassAccuracy
            val heading = state.heading.takeIf { accuracy.allowsHeading }
            val arrivalHeading = heading.takeIf { accuracy.allowsArrival }
            val haptics = LocalHapticFeedback.current
            var wasAligned by remember { mutableStateOf(false) }
            var buzzArmed by remember { mutableStateOf(false) }
            var lastBuzzAt by remember { mutableLongStateOf(0L) }
            val aligned = arrivalHeading != null && QiblaEngine.staysAligned(wasAligned, arrivalHeading, qibla)
            LaunchedEffect(arrivalHeading, qibla) {
                wasAligned = aligned
                if (arrivalHeading == null) {
                    buzzArmed = false
                } else if (aligned) {
                    if (buzzArmed && SystemClock.elapsedRealtime() - lastBuzzAt > ARRIVAL_QUIET_MILLIS) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        lastBuzzAt = SystemClock.elapsedRealtime()
                    }
                    buzzArmed = false
                } else if (QiblaEngine.hasLeftArrivalZone(arrivalHeading, qibla)) {
                    buzzArmed = true
                }
            }
            // Dimmed, or just woken and no heading yet (Fable, 1 Jan 2027): the number and its reference are true whichever way
            // the arm points; an arrow, or even the ticks, would be read as a direction. Before the calibrate notice, so a
            // dimmed watch never asks for a figure of eight.
            if (state.compassWaiting) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.wear_qibla_bearing, QiblaEngine.wholeDegrees(qibla)),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.wear_qibla_from_true_north),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                return@Box
            }
            if (accuracy.needsCalibration) {
                Text(
                    text = stringResource(R.string.wear_qibla_calibrate),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                return@Box
            }
            // Green, aligned or not — the same rule as the phone. A colour that changes
            // underneath the needle invites the reading that the direction has changed.
            val needleColour = MaterialTheme.colorScheme.primary
            // The arrow points at the Kaaba: its angle is the Qibla bearing minus the heading, the same
            // place the Kaaba mark is drawn, so the two always agree. "You" is the small fixed mark at
            // the top of the dial: turn until the arrow stands straight up under it. Same rule as the
            // phone since 12 Nov 2026, when the owner followed a hand that meant "you" the wrong way;
            // the three meanings the hand has had are in QiblaScreen.kt. Without a compass the heading
            // counts as zero, so the arrow stands at the bearing from north.
            val needleRotation = (qibla - (heading ?: 0.0)).toFloat()
            val topMarkColour = MaterialTheme.colorScheme.onSurface
            val dialColour = if (aligned) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
            val tickColour = MaterialTheme.colorScheme.onSurfaceVariant
            val arcColour = MaterialTheme.colorScheme.primary
            val turn = if (heading != null) QiblaEngine.relativeTurn(heading, qibla) else 0.0

            // Read outside the Canvas because both are composable calls and the draw
            // lambda is not one.
            val kaaba = painterResource(CoreR.drawable.ic_kaaba)
            val kaabaDetail = painterResource(CoreR.drawable.ic_kaaba_detail)
            val kaabaColour = MaterialTheme.colorScheme.onSurface

            Canvas(
                Modifier
                    .fillMaxSize()
                    .padding(18.dp),
            ) {
                val radius = size.minDimension / 2f
                val centre = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = dialColour, radius = radius, center = centre)

                // The turn still owed, from the fixed tick at the top round to the
                // arrow. Same idea as the phone dial, at watch scale.
                if (heading != null && !aligned) {
                    val thickness = radius * 0.12f
                    val inset = thickness / 2f
                    drawArc(
                        color = arcColour,
                        startAngle = -90f,
                        sweepAngle = turn.toFloat(),
                        useCenter = false,
                        topLeft = Offset(centre.x - radius + inset, centre.y - radius + inset),
                        size = Size((radius - inset) * 2f, (radius - inset) * 2f),
                        style = Stroke(width = thickness),
                    )
                }

                rotate(degrees = -(heading ?: 0.0).toFloat(), pivot = centre) {
                    for (degrees in 0 until 360 step 30) {
                        val radians = Math.toRadians(degrees.toDouble() - 90.0)
                        val outer = Offset(
                            centre.x + (radius - 6f) * cos(radians).toFloat(),
                            centre.y + (radius - 6f) * sin(radians).toFloat(),
                        )
                        val inner = Offset(
                            centre.x + (radius - 16f) * cos(radians).toFloat(),
                            centre.y + (radius - 16f) * sin(radians).toFloat(),
                        )
                        drawLine(tickColour, inner, outer, strokeWidth = 2f)
                    }
                }

                // "The top of your watch": a small fixed wedge at the rim, only with a compass. The arc
                // above starts at it and runs round to the arrow.
                if (heading != null) {
                    drawPath(
                        path = Path().apply {
                            moveTo(centre.x, centre.y - radius * 0.86f)
                            lineTo(centre.x - radius * 0.06f, centre.y - radius * 0.99f)
                            lineTo(centre.x + radius * 0.06f, centre.y - radius * 0.99f)
                            close()
                        },
                        color = topMarkColour,
                    )
                }

                // The arrow floats between the rim and the middle rather than starting
                // at the centre, so it never lies across the readout. Turned to the Kaaba.
                //
                // The tip stops at 0.60 rather than the 0.86 it used to, which is just
                // short of the Kaaba mark rather than inside it. Buried, what was left
                // showing was a stubby trapezoid squeezed between the readout and the
                // cube, and it stopped reading as an arrow at all; stopping short leaves a
                // whole triangle that points at the mark when the two meet. 0.60 splits
                // the mark's flat side (near edge at 0.60) and its corner (about 0.55) —
                // a hair's gap or a hair's overlap, neither visible at watch size.
                rotate(degrees = needleRotation, pivot = centre) {
                    val tip = Offset(centre.x, centre.y - radius * 0.60f)
                    val base = centre.y - radius * 0.40f
                    drawPath(
                        path = Path().apply {
                            moveTo(tip.x, tip.y)
                            lineTo(centre.x - radius * 0.09f, base)
                            lineTo(centre.x + radius * 0.09f, base)
                            close()
                        },
                        color = needleColour,
                    )
                }

                // Last, so it covers whatever it lands on. The arrow's tip always ends just under it.
                drawKaaba(
                    centre = centre,
                    radius = radius,
                    bearingDegrees = needleRotation,
                    silhouette = kaaba,
                    detail = kaabaDetail,
                    tint = kaabaColour,
                    gold = Kiswah,
                )
            }

            // A wrist has no room for the phone's sentence, so arriving is carried by the
            // buzz fired above and two short words in the middle of the dial.
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (aligned) {
                        stringResource(R.string.wear_qibla_facing)
                    } else {
                        stringResource(R.string.wear_qibla_bearing, QiblaEngine.wholeDegrees(qibla))
                    },
                    textAlign = TextAlign.Center,
                    style = if (aligned) {
                        MaterialTheme.typography.titleSmall
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    color = needleColour,
                )
                if (accuracy.allowsHeading && !accuracy.allowsArrival) {
                    Text(
                        text = stringResource(R.string.wear_qibla_calibrate),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(0.60f),
                    )
                } else if (heading == null) {
                    Text(
                        text = stringResource(R.string.wear_qibla_from_true_north),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Where the Kaaba mark sits on the dial and how big it is, as shares of the dial radius.
 *
 * Once the same two numbers as the phone's `QiblaScreen.kt`; since step 6 (24 Oct 2026) the phone's mark
 * sits at 0.70 with size 0.22 and this dial keeps 0.66 and 0.30, so the two differ on purpose. The watch
 * has no room for letters and does not draw them, and its tick ring was not moved, so there is nothing
 * to make room for.
 *
 * Pulled in from 0.72/0.32 on 15 Aug 2026 when the phone gained cardinal letters. It also ended a
 * long-standing squeeze: at the old numbers the mark's furthest corner reached 0.892 on the 1.2" watch
 * against a tick ring starting at 0.897, a margin of well under a pixel. At 0.66 and 0.30 the corner
 * reaches 0.822 at a cardinal bearing and there is real space again.
 */
/** Shortest gap between arrival buzzes. Mirrors ARRIVAL_QUIET_MILLIS in QiblaScreen. */
private const val ARRIVAL_QUIET_MILLIS = 5_000L

private const val KAABA_DISTANCE = 0.66f
private const val KAABA_SIZE = 0.30f

/**
 * The Kaaba itself, on the ring at the Qibla bearing. The phone draws the same mark from
 * the same shared artwork; see `QiblaScreen.kt` for why it stays upright instead of rotating
 * with the dial, and `ic_kaaba.xml` for why the band and door are painted over the
 * silhouette rather than cut out of it. The gold is [Kiswah] — the phone's dark-theme
 * value, because the watch has no light theme.
 *
 * It earns its space here more than it does on the phone. The watch has no room for the
 * turn instruction the phone prints under the dial, so before this the only thing on the
 * screen naming a direction was a number of degrees.
 */
private fun DrawScope.drawKaaba(
    centre: Offset,
    radius: Float,
    bearingDegrees: Float,
    silhouette: Painter,
    detail: Painter,
    tint: Color,
    gold: Color,
) {
    // -90 because the dial's zero is straight up and trigonometry's is three o'clock.
    val radians = Math.toRadians(bearingDegrees.toDouble() - 90.0)
    val box = radius * KAABA_SIZE
    translate(
        left = centre.x + radius * KAABA_DISTANCE * cos(radians).toFloat() - box / 2f,
        top = centre.y + radius * KAABA_DISTANCE * sin(radians).toFloat() - box / 2f,
    ) {
        with(silhouette) { draw(size = Size(box, box), colorFilter = ColorFilter.tint(tint)) }
        with(detail) { draw(size = Size(box, box), colorFilter = ColorFilter.tint(gold)) }
    }
}

/**
 * Clock time, honouring the watch's own 12/24-hour setting. This used to be hardcoded to
 * 24-hour, which showed "17:14" to users whose watch was set to show "5:14 PM".
 */
private fun clock(context: Context, instant: Instant): String {
    // 12/24-hour is a watch setting, so it is asked of applicationContext, the one
    // context not pinned to the app's language. The locale is the app's own language,
    // not the watch's. See AppLocale.kt.
    val pattern = if (DateFormat.is24HourFormat(context.applicationContext)) "HH:mm" else "h:mm a"
    return DateTimeFormatter.ofPattern(pattern, AppLocale.of(context))
        .format(instant.atZone(ZoneId.systemDefault()))
}

@Composable
private fun countdown(from: Instant, to: Instant): String {
    val duration = Duration.between(from, to).let { if (it.isNegative) Duration.ZERO else it }
    val hours = duration.toHours()
    val minutes = duration.toMinutes() % 60
    return if (hours > 0) {
        stringResource(R.string.wear_duration_h_m, hours, minutes)
    } else {
        stringResource(R.string.wear_duration_m, minutes)
    }
}
