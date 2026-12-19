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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sajdatime.app.data.AppSettings
import com.sajdatime.app.ui.UiState
import com.sajdatime.app.ui.qibla.QiblaBody
import com.sajdatime.app.ui.theme.SajdaTimeTheme
import com.sajdatime.app.ui.theme.ThemeChoice
import com.sajdatime.core.CompassAccuracy
import com.sajdatime.core.Coordinates
import com.sajdatime.core.QiblaEngine
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Written 19 Dec 2026, after the Qibla screen was opened beside the Kaaba and kept asking for calibration.
 * Inside NearKaaba.RADIUS_KM the screen says it cannot point the way from there, whatever the compass
 * reports: no dial, no hand, no calibration notice. From 5 km out the dial is back.
 *
 * NOT RUN when it was written (no emulator in the session that wrote it). Run it, in light, dark, 2.0 text and
 * right to left, before the release: the screen must read cleanly in all four.
 */
@RunWith(AndroidJUnit4::class)
class QiblaNearKaabaDeviceTest {

    @get:Rule val compose = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun show(
        at: Coordinates,
        accuracy: CompassAccuracy,
        theme: ThemeChoice = ThemeChoice.LIGHT,
        fontScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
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
                                settings = AppSettings(onboardingComplete = true, coordinates = at, cityName = "Makkah"),
                                compassHeading = 40.0,
                                compassAccuracy = accuracy,
                                qiblaBearing = QiblaEngine.bearingToKaaba(at),
                                qiblaDistanceKm = QiblaEngine.distanceToKaabaKm(at),
                            ),
                            onUseGps = {},
                            onSearchCity = {},
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun count(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().size
    private fun dials() = compose.onAllNodesWithTag("qibla_dial", useUnmergedTree = true).fetchSemanticsNodes().size

    private val besideTheKaaba = Coordinates(21.4230, 39.8260)
    private val london = Coordinates(51.5074, -0.1278)

    @Test
    fun besideTheKaabaTheScreenSaysSoAndShowsNoDialEvenWithAGoodCompass() {
        show(besideTheKaaba, CompassAccuracy.HIGH)
        assertEquals(1, count(context.getString(R.string.qibla_too_close)))
        assertEquals(0, dials())
        assertEquals(0, count(context.getString(R.string.qibla_calibrate)))
    }

    @Test
    fun besideTheKaabaAnUnsureCompassStillGetsNoCalibrationNotice() {
        show(besideTheKaaba, CompassAccuracy.LOW)
        assertEquals(1, count(context.getString(R.string.qibla_too_close)))
        assertEquals(0, count(context.getString(R.string.qibla_calibrate)))
    }

    @Test
    fun readsInDarkLargeTextAndRightToLeft() {
        show(besideTheKaaba, CompassAccuracy.HIGH, theme = ThemeChoice.DARK, fontScale = 2f, direction = LayoutDirection.Rtl)
        assertEquals(1, count(context.getString(R.string.qibla_too_close)))
    }

    @Test
    fun farAwayTheDialIsBackAndTheNoticeIsNot() {
        show(london, CompassAccuracy.HIGH)
        assertEquals(0, count(context.getString(R.string.qibla_too_close)))
        assertEquals(1, dials())
    }
}
