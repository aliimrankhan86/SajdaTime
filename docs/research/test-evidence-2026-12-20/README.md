# Test evidence, Qibla 1.8.3 and sun checks, 20 Dec 2026

Branch `claude/qibla-sun-checks` (contains `claude/qibla-steady-1-8-3`), code at commit `06646a8`. Both branches were deleted on 1 Jan 2027 once 1.8.3 was on `main`; the commit is only in Ali's private backup, so run the suite below on `main`. Produced in a cloud session with no phone and no emulator (no /dev/kvm). Everything below is reproducible with the commands at the end.

## 1. Whole suite, rerun from scratch

`./gradlew clean :core:testDebugUnitTest :app:testDebugUnitTest :wear:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:lintDebug :app:assembleDebug --rerun-tasks`: BUILD SUCCESSFUL, lint 0 errors, debug APK built, device tests compile. Then core and app again after the two gap tests below were added:

| Module | Tests | Failed | Skipped |
|---|---|---|---|
| core | 320 | 0 | 1 |
| app | 391 | 0 | 0 |
| wear | 27 | 0 | 0 |

The one skipped test is `MethodFinderSweepTest.sweep`, an opt-in sweep unrelated to the Qibla, skipped before this work too.

## 2. Every Qibla, compass and sun test (87, all passed)

Raw JUnit results for these classes are in `junit/` next to this file.

| Class | Test | Result | Seconds |
|---|---|---|---|
| CompassAccuracyTest | a disturbed field is never called high, and never hides a call to calibrate | PASS | 0.000 |
| CompassAccuracyTest | a disturbed magnet chip is believed when the rotation vector is silent or content | PASS | 0.001 |
| CompassAccuracyTest | a field near the strength limit does not flicker (1 Dec 2026) | PASS | 0.000 |
| CompassAccuracyTest | a field of the wrong strength is disturbed, a building's worth of difference is not | PASS | 0.000 |
| CompassAccuracyTest | nothing reported is unknown, not high | PASS | 0.000 |
| CompassAccuracyTest | only trusted readings can give direction or confirm arrival | PASS | 0.001 |
| CompassAccuracyTest | the Redmi's field that pointed up instead of down is caught though its strength passed | PASS | 0.000 |
| CompassAccuracyTest | the worse of the two wins, whichever it is | PASS | 0.001 |
| HeadingCrossCheckTest | agreement within a few degrees is fine, and the Redmi's 1_8 degrees passes | PASS | 0.000 |
| HeadingCrossCheckTest | magnet heading from a flat phone matches the hand calculation | PASS | 0.001 |
| HeadingCrossCheckTest | nothing is judged until the phone has been still for a moment | PASS | 0.000 |
| HeadingCrossCheckTest | the S23 Ultra's 131 against 163 on a still phone is a disagreement | PASS | 0.000 |
| HeadingCrossCheckTest | the verdict holds through a turn and clears at the next still agreement, with hysteresis | PASS | 0.000 |
| HeadingCrossCheckTest | turning to find the Qibla never trips it, a lagging magnet heading included | PASS | 0.000 |
| HeadingCrossCheckTest | works across north | PASS | 0.001 |
| MagnetWorldFieldTest | a chip 15 degrees out is inside the limit and passes | PASS | 0.002 |
| MagnetWorldFieldTest | a chip that is really 32 degrees out, as the S23 was on 13 Nov, still raises the notice | PASS | 0.000 |
| MagnetWorldFieldTest | a healthy compass never raises the notice after a turn, at any chip rate | PASS | 0.017 |
| MagnetWorldFieldTest | a quick turn does not raise it either | PASS | 0.002 |
| MagnetWorldFieldTest | it is not settled, so nothing is judged, until a second and a half of readings | PASS | 0.000 |
| MagnetWorldFieldTest | the dip of a healthy field survives a tilt, where smoothing in the phone's own frame did not | PASS | 0.001 |
| QiblaDialGeometryTest | nothing about the needle is wider than the one people could read | PASS | 0.000 |
| QiblaDialGeometryTest | the blade narrows all the way to the tip and the tail is the short end | PASS | 0.000 |
| QiblaDialGeometryTest | the hand is right across north, either way round | PASS | 0.000 |
| QiblaDialGeometryTest | the hand stands at the bearing minus the heading | PASS | 0.001 |
| QiblaDialGeometryTest | the needle is a fine point where it meets the mark | PASS | 0.006 |
| QiblaDialGeometryTest | the point is on the centre line and the blade runs straight to it | PASS | 0.000 |
| QiblaDialGeometryTest | the ring never spins a whole turn when the heading crosses north | PASS | 0.000 |
| QiblaDialGeometryTest | the tip ends inside the kaaba mark and short of the letters | PASS | 0.000 |
| QiblaDialGeometryTest | the top mark is small, on the centre line, and clear of the kaaba when the hand is under it | PASS | 0.000 |
| QiblaDialGeometryTest | without a compass the hand stands at the bearing from north | PASS | 0.000 |
| QiblaEngineTest | a printed angle is a whole number from 0 to 359, never 360 | PASS | 0.001 |
| QiblaEngineTest | alignment tolerance works across the wrap point | PASS | 0.000 |
| QiblaEngineTest | arriving takes two degrees but leaving takes four | PASS | 0.001 |
| QiblaEngineTest | bearings match the reference implementation worldwide | PASS | 0.003 |
| QiblaEngineTest | declination correction shifts the bearing by exactly the declination | PASS | 0.000 |
| QiblaEngineTest | distance to the kaaba matches known values | PASS | 0.000 |
| QiblaEngineTest | great circle bearing differs from naive flat map bearing | PASS | 0.000 |
| QiblaEngineTest | heading smoothing crosses north and settles after a half turn | PASS | 0.000 |
| QiblaEngineTest | hysteresis works across the 360 degree seam | PASS | 0.000 |
| QiblaEngineTest | normalise always returns zero to 360 | PASS | 0.000 |
| QiblaEngineTest | relative turn takes the short way round the circle | PASS | 0.000 |
| QiblaEngineTest | standing at the kaaba is degenerate but does not crash | PASS | 0.001 |
| QiblaEngineTest | the vibration rearms beyond eight degrees | PASS | 0.000 |
| QiblaGuidanceTest | a rough fix that only might be at the Haram claims nothing about where you are | PASS | 0.000 |
| QiblaGuidanceTest | by the Kaaba, or with GPS bouncing off the towers, it says face the Kaaba or follow the rows | PASS | 0.000 |
| QiblaGuidanceTest | far away, approximate location is plenty, and nothing new is asked | PASS | 0.007 |
| QiblaGuidanceTest | in Makkah with a good precise fix the hand comes back, from a few hundred metres out | PASS | 0.001 |
| QiblaGuidanceTest | in Makkah, approximate location never shows a hand, and asks for precise | PASS | 0.001 |
| QiblaGuidanceTest | inside the Haram radius the hand is never shown, however good the fix claims to be | PASS | 0.000 |
| QiblaGuidanceTest | near the Kaaba's antipode the same rule applies, because every direction converges there too | PASS | 0.001 |
| QiblaGuidanceTest | precise allowed but the fix is poor away from the Haram keeps trying with no hand | PASS | 0.001 |
| QiblaGuidanceTest | the 20 Dec field case | PASS | 0.000 |
| QiblaGuidanceTest | the worked numbers in HANDOVER 5_47 | PASS | 0.001 |
| QiblaGuidanceTest | the worst case is never exceeded, checked point by point | PASS | 0.060 |
| QiblaRulesTest | a fix is kept only while younger than a minute by its own time | PASS | 0.001 |
| QiblaRulesTest | nothing points before a fresh fix, unless the person chose the saved place | PASS | 0.000 |
| QiblaRulesTest | saved positions stay approximate, about 2 km, and prayer-time places barely move | PASS | 0.000 |
| QiblaRulesTest | the 20 Dec field case end to end, the coarse fix that turned the hand 95 degrees is never shown | PASS | 0.000 |
| QiblaRulesTest | the hand shows only with no blocker and a SHOW verdict, in every combination | PASS | 0.000 |
| SteadyAccuracyTest | a calibrated chip shows the facing level throughout | PASS | 0.003 |
| SteadyAccuracyTest | a chip doubtful between a quarter and half the time gets the same steady dial whichever reading it opened on | PASS | 0.018 |
| SteadyAccuracyTest | a chip good most of the time gets the dial back, though it opened on a low reading | PASS | 0.006 |
| SteadyAccuracyTest | a chip low most of the time gets the notice, though a good reading comes every two seconds | PASS | 0.013 |
| SteadyAccuracyTest | a chip that stays uncalibrated shows the notice throughout (the Redmi, 1 Dec 2026) | PASS | 0.003 |
| SteadyAccuracyTest | a genuine loss of calibration shows the notice within a second, and the facing claim goes first | PASS | 0.002 |
| SteadyAccuracyTest | a medium report withdraws the facing claim at once | PASS | 0.001 |
| SteadyAccuracyTest | after a magnet goes, the dial returns at once but the facing claim waits a second | PASS | 0.001 |
| SteadyAccuracyTest | after calibrating, the dial and the facing claim come back together after a second and a half | PASS | 0.003 |
| SteadyAccuracyTest | after losing the compass, the next reading starts afresh | PASS | 0.001 |
| SteadyAccuracyTest | an even flicker gives the same screen whichever reading came first | PASS | 0.018 |
| SteadyAccuracyTest | an uneven random flicker swaps the screen far less often than it flickers | PASS | 0.015 |
| SteadyAccuracyTest | brief dips in a good chip neither take the dial away nor blink the facing claim | PASS | 0.004 |
| SteadyAccuracyTest | losing the compass shows at once | PASS | 0.001 |
| SteadyAccuracyTest | nothing heard yet counts as doubt | PASS | 0.001 |
| SteadyAccuracyTest | one good opening reading is not a good history | PASS | 0.005 |
| SteadyAccuracyTest | physical evidence of a wrong field asks for calibration on the same reading | PASS | 0.001 |
| SteadyAccuracyTest | the facing claim comes back only when the window is three quarters good again | PASS | 0.002 |
| SteadyAccuracyTest | the first reading shows at once, good or bad | PASS | 0.000 |
| SunPositionTest | Rasd al-Qibla 2026 falls on the published days, with the sun straight over the Kaaba | PASS | 0.004 |
| SunPositionTest | at Rasd al-Qibla the sun's bearing is the Qibla bearing, so shadows point away from it, far from Makkah | PASS | 0.009 |
| SunPositionTest | at adhan-java's sunrise and sunset the sun is 0_833 degrees below the horizon, everywhere | PASS | 0.001 |
| SunPositionTest | the 2026 equinox and solstices | PASS | 0.000 |
| SunPositionTest | the Rasd shadow check is offered only where it is true and readable | PASS | 0.002 |
| SunPositionTest | the azimuth is east in the morning, south at noon in London, west in the evening | PASS | 0.001 |
| SunPositionTest | the screen mentions Rasd al-Qibla in the three days before it and the hour after | PASS | 0.016 |
| SunPositionTest | turning from the sun to the Qibla | PASS | 0.000 |

## 3. Planted bugs: do the tests actually catch mistakes?

Passing tests prove little on their own. `planted-bugs.py` plants one deliberate bug at a time in the real code, runs the tests that guard it, records the result, and restores the file from git. A bug that gets through means a missing test.

| # | Planted bug | Caught | Test that failed |
|---|---|---|---|
| M01 | Kaaba point moved back to the old one, 105 m west | yes | QiblaGuidanceTest > the 20 Dec field case |
| M02 | Trust the phone's 68% accuracy figure as it is (no 2x margin) | yes | QiblaGuidanceTest > the worked numbers in HANDOVER 5_47 |
| M03 | Worst case measured at 4 points instead of 720, no allowance | yes | QiblaGuidanceTest > near the Kaaba's antipode the same rule applies, because every direction converges there too |
| M04 | Allow the hand inside the Haram radius | yes | QiblaGuidanceTest > inside the Haram radius the hand is never shown, however good the fix claims to be |
| M05 | Tolerate 30 degrees of position error instead of 5 | yes | QiblaGuidanceTest > the worked numbers in HANDOVER 5_47 |
| M06 | Smooth the magnet in the phone's frame again (the 1.7.0 lag) | yes | MagnetWorldFieldTest > a chip 15 degrees out is inside the limit and passes |
| M07 | Loosen the compass cross check from 20 to 40 degrees | yes | MagnetWorldFieldTest > a chip that is really 32 degrees out, as the S23 was on 13 Nov, still raises the notice |
| M08 | Sun azimuth off by 180 degrees | yes | SunPositionTest > at Rasd al-Qibla the sun's bearing is the Qibla bearing, so shadows point away from it, far from Makkah |
| M09 | Equation of time applied with the wrong sign | yes | SunPositionTest > Rasd al-Qibla 2026 falls on the published days, with the sun straight over the Kaaba |
| M10 | Rasd al-Qibla offered even where the shadow is 43 degrees off | yes | SunPositionTest > the Rasd shadow check is offered only where it is true and readable |
| M11 | Left and right swapped in the sun directions | yes | SunPositionTest > turning from the sun to the Qibla |
| M12 | Point before any fresh fix (blocker never set) | yes | QiblaRulesTest > nothing points before a fresh fix, unless the person chose the saved place |
| M13 | Keep a fix forever (no age limit) | yes | QiblaRulesTest > a fix is kept only while younger than a minute by its own time |
| M14 | Save the precise position unrounded | yes | QiblaRulesTest > saved positions stay approximate, about 2 km, and prayer-time places barely move |
| M15 | Show the hand while still finding the position | yes | QiblaRulesTest > the hand shows only with no blocker and a SHOW verdict, in every combination |

**First run: 13 of 15 caught.** M04 (letting the hand show inside the Haram radius) and M10 (offering Rasd al-Qibla where the shadow is wrong) got through, because every existing case stopped at an earlier rule. Tests were added for both (`QiblaGuidanceTest` "inside the Haram radius...", `SunPositionTest` "the Rasd shadow check..."), the two bugs were planted again, and both are now caught. **Final: 15 of 15.** Exact code changes for each bug are in `planted-bugs-results.json`.

## 3b. Planted bugs in the round 4 fixes (24 Dec 2026)

After Fable's fourth review (stability and accuracy near Makkah), five more bugs were planted in the new logic in `QiblaRules`. All
caught. (M16 first planted as code that did not compile; planted again as compiling code, caught by four tests.)

| # | Planted bug | Caught | Test that failed |
|---|---|---|---|
| M16 | Settler stops on the first passing reading (no confirmation) | yes | QiblaRulesTest > the settler stops only on two passing readings in a row that agree |
| M17 | No hysteresis: a failing reading always replaces a passing one | yes | QiblaRulesTest > the hand does not flicker when the accuracy figure wobbles across the 5 degree line |
| M18 | Lone readings taken at their word | yes | QiblaRulesTest > review round 4 case, one optimistic 38 m claim among towers no longer shows the hand |
| M19 | Pick the most accurate reading even if it fails | yes | QiblaRulesTest > after the waits a passing reading is never discarded for a more accurate failing one |
| M20 | Readings agree however far apart | yes | QiblaRulesTest > two passing readings that disagree do not confirm each other |

After these fixes: core 312 and app 398 tests on the 1.8.3 branch, 0 failures, lint 0 errors.

## 4. Independent sources the tests check against

- Kaaba position: Wikipedia, latlong.net and a scholarly gazetteer agree within about 5 m; the old point was 105 m west.
- Qibla bearings: the existing Aladhan agreement to 0.01° across ten cities still passes.
- Sun: the published 2026 equinox and solstices; adhan-java's own sunrise and sunset in Makkah, London, Jakarta and Oslo across four seasons; the published Rasd al-Qibla days (28 May 12:18, 15/16 July 12:27 Makkah time).
- Fable's independent reviews (read only): four rounds on the position rule, one on the sun maths (its own port and the ephem library, 20,000 cases, largest difference 0.017°).
- Ali's field case, 20 Dec 2026, by the Clock Towers (screenshots deleted on 1 Jan 2027; the measurements are in HANDOVER §5.47): a permanent test.

## 5. NOT tested, and why

- **On a real phone or an emulator: nothing.** No emulator can run in this cloud workspace. `QiblaGuidanceDeviceTest` (9 tests) and `QiblaSunDeviceTest` (4 tests) are written and compile, not run.
- The precise location permission flow (allow, approximate only, refuse, Settings fallback), the 20 s refresh loop and the stop on background: Android behaviour, needs a device.
- The real compass and sun on the S23 outdoors, and screenshots in light, dark, 2x text and right to left.
- The watch: compiles and its 27 tests pass; the new watch message was not seen on a watch (watch testing is finished, by Ali's rule).

## 6. Reproduce

```
git checkout main   # was claude/qibla-sun-checks, deleted 1 Jan 2027
./gradlew clean :core:testDebugUnitTest :app:testDebugUnitTest :wear:testDebugUnitTest --rerun-tasks
python3 docs/research/test-evidence-2026-12-20/planted-bugs.py   # run from the repository root
```
