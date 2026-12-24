package com.sajdatime.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sajdatime.app.data.AppSettings
import com.sajdatime.app.data.QiblaFix
import com.sajdatime.app.ui.UiState
import com.sajdatime.app.ui.qibla.QiblaBody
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
import java.time.Instant

/**
 * The sun checks on the Qibla screen (20 Dec 2026, HANDOVER 5.48): the sun on the dial with its key and check line, the
 * words for finding the Qibla from the sun when the compass cannot be used, and the Rasd al-Qibla notice.
 * NOT RUN when written (no emulator in the cloud). Run it, with screenshots in light, dark, 2.0 text and Urdu RTL.
 */
@RunWith(AndroidJUnit4::class)
class QiblaSunDeviceTest {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val london = Coordinates(51.5074, -0.1278)

    private fun show(now: Instant, accuracy: CompassAccuracy, heading: Double? = 40.0) {
        compose.setContent {
            SajdaTimeTheme(choice = ThemeChoice.LIGHT) {
                QiblaBody(
                    state = UiState(
                        loading = false,
                        now = now,
                        settings = AppSettings(onboardingComplete = true, coordinates = london, cityName = "London"),
                        compassHeading = heading,
                        compassAccuracy = accuracy,
                        qiblaBearing = QiblaEngine.bearingToKaaba(london),
                        qiblaDistanceKm = QiblaEngine.distanceToKaabaKm(london),
                        qiblaFix = QiblaFix(london, 2000.0, precise = false, atElapsedMs = android.os.SystemClock.elapsedRealtime()),
                    ),
                    onUseGps = {},
                    onSearchCity = {},
                )
            }
        }
        compose.waitForIdle()
    }

    private fun count(id: Int, vararg args: Any) =
        compose.onAllNodesWithText(context.getString(id, *args)).fetchSemanticsNodes().size

    @Test
    fun middayInLondonShowsTheSunOnTheDialWithItsKeyAndCheck() {
        show(Instant.parse("2026-12-20T12:00:00Z"), CompassAccuracy.HIGH)
        assertEquals(1, count(R.string.qibla_legend_sun))
        assertEquals(1, count(R.string.qibla_sun_check))
    }

    @Test
    fun atNightThereIsNoSun() {
        show(Instant.parse("2026-12-20T22:00:00Z"), CompassAccuracy.HIGH)
        assertEquals(0, count(R.string.qibla_legend_sun))
    }

    @Test
    fun anUncalibratedCompassGetsDirectionsFromTheSun() {
        show(Instant.parse("2026-12-20T12:00:00Z"), CompassAccuracy.LOW)
        val words = compose.onAllNodesWithText(context.getString(R.string.qibla_sun_left, 0).substringBefore("0"), substring = true)
            .fetchSemanticsNodes().size + compose.onAllNodesWithText(
                context.getString(R.string.qibla_sun_right, 0).substringBefore("0"), substring = true,
            ).fetchSemanticsNodes().size
        assertTrue(words >= 1)
    }

    @Test
    fun twoDaysBeforeRasdAlQiblaTheScreenSaysWhen() {
        show(Instant.parse("2026-05-26T10:00:00Z"), CompassAccuracy.HIGH)
        assertTrue(
            compose.onAllNodesWithText(context.getString(R.string.qibla_rasd, "", "").take(12), substring = true)
                .fetchSemanticsNodes().isNotEmpty(),
        )
    }
}
