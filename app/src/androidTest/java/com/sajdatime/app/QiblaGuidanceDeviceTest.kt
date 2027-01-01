package com.sajdatime.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sajdatime.app.data.AppSettings
import com.sajdatime.app.data.QiblaFix
import com.sajdatime.app.ui.UiState
import com.sajdatime.app.ui.qibla.QiblaBody
import com.sajdatime.app.ui.qibla.QiblaRules
import com.sajdatime.app.ui.theme.SajdaTimeTheme
import com.sajdatime.app.ui.theme.ThemeChoice
import com.sajdatime.core.CompassAccuracy
import com.sajdatime.core.Coordinates
import com.sajdatime.core.QiblaEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Qibla screen for every QiblaGuidance verdict (Ali at the Kaaba, 20 Dec 2026, HANDOVER 5.47): the hand only where the
 * position can be trusted, a plain instruction everywhere else, never a guessed direction, never a distance or bearing figure
 * from a position that cannot be trusted.
 *
 * Written without a device (20 Dec 2026); first run on an API 36 emulator on 30 Dec 2026. The everyday change merged the same day
 * (QiblaRules.aged): 15 of 15 on the merged code; rerun after the everyday fixes are merged, before release.
 */
@RunWith(AndroidJUnit4::class)
class QiblaGuidanceDeviceTest {

    @get:Rule val compose = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private var askedForPrecise = 0
    private var retried = 0

    private fun show(
        stored: Coordinates,
        fix: QiblaFix? = null,
        precisePermission: Boolean = false,
        status: com.sajdatime.app.ui.QiblaFixStatus = com.sajdatime.app.ui.QiblaFixStatus.HAVE,
        theme: ThemeChoice = ThemeChoice.LIGHT,
        fontScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
        searching: Boolean = false,
        searchFailed: Boolean = false,
        savedPlaceReadAt: Long? = null,
    ) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = fontScale),
                LocalLayoutDirection provides direction,
            ) {
                SajdaTimeTheme(choice = theme) {
                    Box(Modifier.width(360.dp).background(MaterialTheme.colorScheme.background)) {
                        QiblaBody(
                            state = UiState(
                                loading = false,
                                settings = AppSettings(onboardingComplete = true, coordinates = stored, cityName = "Here"),
                                compassHeading = 40.0,
                                compassAccuracy = CompassAccuracy.HIGH,
                                qiblaBearing = QiblaEngine.bearingToKaaba(stored),
                                qiblaDistanceKm = QiblaEngine.distanceToKaabaKm(stored),
                                qiblaFix = fix,
                                qiblaSearching = searching,
                                qiblaSearchFailed = searchFailed,
                                savedPlaceReadAt = savedPlaceReadAt,
                                precisePermission = precisePermission,
                                qiblaFixStatus = status,
                            ),
                            onUseGps = {},
                            onSearchCity = {},
                            onRequestPrecise = { askedForPrecise++ },
                            onRetryFix = { retried++ },
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun text(id: Int) = context.getString(id)
    private fun count(id: Int, vararg args: Any) = compose.onAllNodesWithText(context.getString(id, *args)).fetchSemanticsNodes().size
    private fun dials() = compose.onAllNodesWithTag("qibla_dial", useUnmergedTree = true).fetchSemanticsNodes().size

    private val clockTowers = Coordinates(21.4194, 39.8265) // where Ali stood, about 350 m south of the Kaaba
    private val aziziyah = Coordinates(21.4100, 39.8840)
    private val london = Coordinates(51.5074, -0.1278)
    private val ajyad = Coordinates(21.4155, 39.8320) // the hotel Ali stayed in, about 970 m from the Kaaba

    private fun noDirection() {
        assertEquals(0, dials())
        assertEquals(0, count(R.string.qibla_calibrate))
    }

    @Test
    fun londonShowsTheDialWithNothingAsked() {
        show(london, fix = QiblaFix(london, 2000.0, precise = false, atElapsedMs = android.os.SystemClock.elapsedRealtime()))
        assertEquals(1, dials())
        assertEquals(0, count(R.string.qibla_need_precise))
    }

    /** The fresh fix, not the saved place, is what the hand points from (review, 30 Dec 2026: no test failed without it). */
    @Test
    fun aFreshFixInLondonPointsFromLondonNotFromASavedMadinah() {
        val madinah = Coordinates(24.4672, 39.6111)
        show(madinah, fix = QiblaFix(london, 2000.0, precise = false, atElapsedMs = android.os.SystemClock.elapsedRealtime()))
        fun turnTo(place: Coordinates) =
            Math.round(QiblaEngine.relativeTurn(40.0, QiblaEngine.wholeDegrees(QiblaEngine.bearingToKaaba(place)).toDouble())).toInt()
        assertEquals(1, dials())
        assertTrue(count(R.string.qibla_turn_right, turnTo(london)) >= 1)
        assertEquals(0, count(R.string.qibla_turn_right, turnTo(madinah)))
    }

    /**
     * A reading is judged by its age on screen, before any new reading comes (QiblaRules.aged, 30 Dec 2026): a 10 m reading at
     * the Ajyad hotel points while fresh; 61 s later it may be 380 m out, which at 970 m from the Kaaba no longer points.
     */
    @Test
    fun aFreshReadingAtTheAjyadHotelPoints() {
        show(ajyad, fix = QiblaFix(ajyad, 10.0, precise = true, atElapsedMs = android.os.SystemClock.elapsedRealtime()), precisePermission = true)
        assertEquals(1, dials())
    }

    /** Far away an older reading still points (QiblaRules.aged): catches a return of the old 60 s cut-off (review, 30 Dec 2026). */
    @Test
    fun aLondonReadingAMinuteOldStillPoints() {
        show(london, fix = QiblaFix(london, 2000.0, precise = false, atElapsedMs = android.os.SystemClock.elapsedRealtime() - 61_000))
        assertEquals(1, dials())
    }

    @Test
    fun theSameReadingAMinuteOldNoLongerPoints() {
        show(ajyad, fix = QiblaFix(ajyad, 10.0, precise = true, atElapsedMs = android.os.SystemClock.elapsedRealtime() - 61_000), precisePermission = true)
        noDirection()
    }

    @Test
    fun makkahWithApproximateLocationAsksForPreciseAndShowsNoDirection() {
        show(clockTowers, fix = QiblaFix(Coordinates(21.4235, 39.8330), 2000.0, precise = false, atElapsedMs = android.os.SystemClock.elapsedRealtime()))
        noDirection()
        // Near the Kaaba the notice says so in its title and explains why (24 Dec 2026).
        assertEquals(1, count(R.string.qibla_near_title))
        assertEquals(1, count(R.string.qibla_need_precise_near))
        compose.onNodeWithText(text(R.string.qibla_use_precise)).performClick()
        assertEquals(1, askedForPrecise)
    }

    @Test
    fun aziziyahWithAGoodPreciseFixShowsTheDial() {
        show(aziziyah, fix = QiblaFix(aziziyah, 15.0, precise = true, atElapsedMs = android.os.SystemClock.elapsedRealtime()), precisePermission = true)
        assertEquals(1, dials())
    }

    @Test
    fun byTheClockTowersWithBouncingGpsSaysFaceTheKaabaOrFollowTheRows() {
        show(clockTowers, fix = QiblaFix(clockTowers, 40.0, precise = true, atElapsedMs = android.os.SystemClock.elapsedRealtime()), precisePermission = true)
        noDirection()
        assertEquals(1, count(R.string.qibla_haram_title))
        assertEquals(1, count(R.string.qibla_at_haram))
    }

    @Test
    fun whileFindingAFixItSaysSoAndShowsNoDirection() {
        show(aziziyah, precisePermission = true, status = com.sajdatime.app.ui.QiblaFixStatus.FINDING)
        noDirection()
        compose.mainClock.advanceTimeBy(QiblaRules.QUIET_MS) // said after the quiet first moments (30 Dec 2026)
        assertEquals(1, count(R.string.qibla_finding_fix))
    }

    /** Everyday use (Ali, 30 Dec 2026): for the first moments of a search nothing is said, and no direction is shown. */
    @Test
    fun whileFindingItStaysQuietAtFirstThenSaysSo() {
        compose.mainClock.autoAdvance = false
        // The saved place came from a reading a minute ago in this session (QiblaRules.offersSavedPlace).
        show(london, status = com.sajdatime.app.ui.QiblaFixStatus.FINDING, searching = true,
            savedPlaceReadAt = android.os.SystemClock.elapsedRealtime() - 60_000L)
        noDirection()
        assertEquals(0, count(R.string.qibla_finding_fix))
        compose.mainClock.autoAdvance = true
        // London is over 240 km from the Kaaba: after the quiet moments the saved place is offered, named (Ali, 30 Dec 2026).
        compose.waitUntil(6_000) { count(R.string.qibla_finding_saved, "Here") == 1 }
        assertEquals(1, count(R.string.qibla_use_saved))
    }

    /**
     * Ali, 31 Dec 2026: a saved place not read in this session (a searched city, or one from an earlier session) or read over
     * 30 minutes ago is not offered while it looks, only once the search fails: it may be a city the person has left.
     */
    @Test
    fun aSearchedCityIsNotOfferedWhileFinding() = notOfferedWhileFinding(readAt = null)

    @Test
    fun aSavedPlaceReadOver30MinutesAgoIsNotOfferedWhileFinding() =
        notOfferedWhileFinding(readAt = android.os.SystemClock.elapsedRealtime() - 31 * 60_000L)

    private fun notOfferedWhileFinding(readAt: Long?) {
        show(london, status = com.sajdatime.app.ui.QiblaFixStatus.FINDING, searching = true, savedPlaceReadAt = readAt)
        compose.mainClock.advanceTimeBy(QiblaRules.QUIET_MS + 500)
        compose.waitForIdle()
        assertEquals(1, count(R.string.qibla_finding_fix))
        assertEquals(0, count(R.string.qibla_finding_saved, "Here"))
        assertEquals(0, count(R.string.qibla_use_saved))
    }

    /** Nearer than 240 km (Jeddah, 73 km) the saved place is not offered while it looks, only once the search fails. */
    @Test
    fun nearMakkahTheSavedPlaceIsNotOfferedWhileFinding() {
        // Read a minute ago in this session, so only the distance rule can withhold the offer (review, 31 Dec 2026).
        show(Coordinates(21.5433, 39.1728), status = com.sajdatime.app.ui.QiblaFixStatus.FINDING, searching = true,
            savedPlaceReadAt = android.os.SystemClock.elapsedRealtime() - 60_000L)
        compose.mainClock.advanceTimeBy(QiblaRules.QUIET_MS + 500)
        compose.waitForIdle()
        assertEquals(1, count(R.string.qibla_finding_fix))
        assertEquals(0, count(R.string.qibla_use_saved))
    }

    @Test
    fun aQuietRetryAfterAFailedSearchKeepsItsMessage() {
        // Second review, 30 Dec 2026: every automatic retry flipped "not good enough" back to "finding" and Try again
        // vanished under the finger. While retrying after a failed search, the failed search's message stays.
        val rough = QiblaFix(aziziyah, 400.0, precise = true, atElapsedMs = android.os.SystemClock.elapsedRealtime())
        show(aziziyah, fix = rough, precisePermission = true, searching = true, searchFailed = true)
        compose.mainClock.advanceTimeBy(QiblaRules.QUIET_MS)
        noDirection()
        assertEquals(1, count(R.string.qibla_try_again))
        assertEquals(0, count(R.string.qibla_finding_fix))
        assertEquals(0, count(R.string.qibla_finding_fix_near))
    }

    @Test
    fun aPoorPreciseFixAwayFromTheHaramOffersTryAgain() {
        show(aziziyah, fix = QiblaFix(aziziyah, 400.0, precise = true, atElapsedMs = android.os.SystemClock.elapsedRealtime()), precisePermission = true)
        noDirection()
        compose.onNodeWithText(text(R.string.qibla_try_again)).performClick()
        assertEquals(1, retried)
    }

    @Test
    fun noBearingOrDistanceFiguresWhenWithheld() {
        show(clockTowers, fix = QiblaFix(Coordinates(21.4235, 39.8330), 2000.0, precise = false, atElapsedMs = android.os.SystemClock.elapsedRealtime()))
        assertTrue(compose.onAllNodesWithText("from north", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithText("from here", substring = true).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun aFailedFixDoesNotPointFromTheSavedPlaceUnlessChosen() {
        // Saved position Madinah, no fresh fix in Makkah (review round 2): no hand until the person picks the saved place.
        show(Coordinates(24.4672, 39.6111), status = com.sajdatime.app.ui.QiblaFixStatus.FAILED)
        noDirection()
        assertEquals(1, compose.onAllNodesWithText(text(R.string.qibla_use_saved)).fetchSemanticsNodes().size)
    }

    @Test
    fun withoutLocationPermissionTheSavedPlaceNeedsOneTap() {
        // Review round 3: with no permission the saved place may be an old reading from elsewhere; one tap to use it.
        show(london, status = com.sajdatime.app.ui.QiblaFixStatus.NOT_ALLOWED)
        noDirection()
        compose.onNodeWithText(text(R.string.qibla_use_saved)).assertExists()
        // Says it is not allowed and where to allow it, never "turn on location" (the phone's location is on).
        assertEquals(1, count(R.string.qibla_fix_not_allowed, "Here"))
        assertEquals(0, count(R.string.qibla_fix_unavailable, "Here"))
    }

    @Test
    fun readsInDarkLargeTextAndRightToLeft() {
        show(clockTowers, fix = QiblaFix(clockTowers, 40.0, precise = true, atElapsedMs = android.os.SystemClock.elapsedRealtime()), precisePermission = true,
            theme = ThemeChoice.DARK, fontScale = 2f, direction = LayoutDirection.Rtl)
        assertEquals(1, count(R.string.qibla_at_haram))
    }
}
