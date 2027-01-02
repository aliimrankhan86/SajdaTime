# SajdaTime: project brief (snapshot 1 Jan 2027; 1.8.2 is LIVE; 1.8.3 signed off by Ali and on `main`, SUBMITTED to production 1 Jan 2027, full rollout, in review)

The source of truth is `docs/HANDOVER.md` §11 (first block). This file is the short version Ali's claude.ai project reads live from GitHub (raw.githubusercontent.com/aliimrankhan86/SajdaTime/main/docs/PROJECT_BRIEF.md), so **every commit that moves the project updates it too** (CLAUDE.md commit rule). If they disagree, HANDOVER wins. Trimmed to the current state on 2 Dec 2026; older history is in HANDOVER and git.

## Next: 1.9.0 (phone 17, watch 1004), checked on the emulators 1 Jan 2027, NOT on Ali's phones, NOT merged, NOT released
- **What it changes:** near Makkah the arrow waits for a GPS reading; a Wi-Fi reading can only say "Getting a more exact
  position". Wi-Fi alone indoors there gives no arrow (Ali, 31 Dec 2026). On the watch emulator the watch no longer asked for
  a figure of eight after a turn in a clean field (0 of 20 turns; the old code 8 of 8); not tried on a real watch (Ali: add it
  if it passes on the watch emulator; it did). Within about 230 km of Makkah, Jeddah included, the
  watch shows no arrow and points to the phone (Ali: ship as it is).
- **Also fixed, an older bug:** near the date line (Samoa, Tonga, and Fiji for part of the year) today's list, tracker and some
  reminders used the neighbouring day's prayer times, and in some of these places (Fiji, Chatham, Tuvalu) alarms were missed on a
  day or two a year. Only places close to the date line change, or a phone whose clock is far from its saved place.
- **Checked:** unit tests, lint, both bundles, the full emulator suite six times (twice on the final code), the Qibla checks several times, phone beside watch.
  Results, failures included, in HANDOVER §11, first block.
- **Reviewed again by Fable (Ali's wish):** no wrong arrow, time or missed alarm; small faults fixed, among them a watch compass
  that kept running with the screen off; on newer watches (Wear OS 6) a dimmed screen could have kept an old arrow.
- **Fixed 2 Jan 2027 (Ali: "more stable but accuracy should win"; dropped if it does not hold):** near Makkah, with GPS good to only
  about 17 to 18 m, the arrow could go away for a second or more and come back, never a wrong direction. Now the app listens to the
  GPS steadily while the Qibla is open within 3 km of the Kaaba (more battery there, nowhere else), so it blinks less, and the first reading that
  says you have moved takes the arrow away at once. A stray reading therefore still blinks it for about a second.
- **Decided (Ali, 1 Jan 2027):** a rare old Wi-Fi reading from Jeddah can still point in Makkah, left as it is; late Asr inside the
  Arctic Circle is looked at after 1.9.0; the date line fix is not mentioned in What's new.
- **First real phone, 2 Jan 2027 (Ali's Samsung, lying still, fake Makkah positions):** the arrow stayed steady; one check of 11 failed once, most likely disturbed by a
  real position, and passed twice after. At its real place the Qibla bearing and all six times were right. The phone was left as found.
- **Still open before release:** GPS recorded on a walk and a drive has to show the blink fix is no worse than before, or it comes out. Also turning the phone, one alert, and the Redmi.
- **Order (Ali):** emulators, then Ali's phones, then a talk about going live. Never submit before 1.8.3 is live.

## In review: 1.8.3 (16), submitted to Google Play 1 Jan 2027, full rollout, with the new descriptions in six languages. It goes live by itself when approved
- **Why:** at the Kaaba on 19 and 20 Dec 2026 (Ali, S23 Ultra) live 1.8.2 kept saying "calibrating" and then showed a settled
  arrow about 100° wrong. Causes: a rough or old position (the compass was right), magnet smoothing that lagged after a turn,
  and a Kaaba point 105 m off. Ali: "any miscalculation is not affordable".
- **What 1.8.3 has:** an arrow only when the position is good enough for 5° or better, never within 600 m of the Kaaba;
  precise location asked for the Qibla only, near Makkah; titled messages near the Kaaba; no false "calibrating" after a
  turn; the sun on the dial, sun directions without a compass, Rasd al-Qibla days; two new sounds from Ali's own recording at
  Masjid an-Nabawi, "Madinah adhan" (Sunni, 110 s) and "Allahu Akbar (short)" (Sunni and Shia, 9 s). Since 30 Dec also
  "Qibla for everyday use" (Ali): it points at once when it is safe, without "hold the phone still for 30 seconds".
- **Where:** on `main` since 1 Jan 2027, as one commit with the same app code as the reviewed `84d2b63`. The old 1.8.3
  branches are deleted.
- **Checked 30 Dec 2026 on the emulator:** unit tests and lint; device tests; every permission path and eight places in
  Makkah, Jeddah and London in light, dark, Urdu and larger text, with bearings matching hand calculation; turning and
  walking checked by a script (`tools/qibla-motion-check.sh`): no false notice in 20 turns, the walk through Makkah 13 of 13;
  both new sounds played as alarms in full. Store text for six languages written and reviewed; version 1.8.3 (16).
- **Fixed 30 Dec evening:** with the Qibla screen open, a sudden change of position (a car, the train) could leave the old arrow
  pointing up to 79° wrong for nearly a minute. Now, within 300 km of the Kaaba, the app checks every few seconds (within 3 km of the Kaaba, since 1.9.0, every GPS reading) and drops the
  arrow at once if the phone has moved. Checked by script on the emulator (32 of 32), reviewed three times.
- **S23 Ultra (30 Dec, hands off, test copy only, then removed):** away from metal the arrow showed 2.4 s after opening the
  Qibla tab, its bearing equal to an independent calculation (to 0.001°), the heading equal to the phone's compass; the
  short Allahu Akbar played through a real prayer notification (9.5 s). Not checked: the movement check on a moving phone.
- **30 Dec, late:** an independent review asked for seven more safety fixes (all in; the Makkah fallback point kept for the
  live watch; no arrow carried past a closed screen near Makkah; stricter counting within 5 km of the Kaaba, so a hotel room
  near the Haram needs a better GPS reading to point). The Xiaomi passed on the final build: arrow within about 3 s, bearing
  equal to an independent calculation, no false calibrating, both new sounds as alarm and notification, battery saver, screen
  off. A last review then found that near Makkah a closed screen (or the app swiped away) could still point from
  Android's cached reading on reopening; fixed, reviewed again, and tested on the emulator: every check passes, and each
  new check fails without its fix (the Xiaomi's UK results are unaffected). **S23 on the final build (31 Dec):** arrow in
  2.4 s, bearing exact, and the near-Makkah cases run on the phone itself with fake positions, all passed. **Next:** Ali's
  merges (only when he says).
- **Last round (31 Dec, Ali's three points):** near Makkah nothing cached from before the Qibla screen opened is used; a
  steady arrow or the notice, never a flash (at the Ajyad hotel about 18 m GPS or better points); "Use saved place" while
  searching only from a recent reading. Reviewed by Opus and Fable; every check passes on the emulators and each new check
  fails without its fix.
- **Phones on the final code (31 Dec afternoon):** the S23 passed all 9 near-Makkah cases with fake positions and played the
  Madinah adhan to its end through a real notification; the Xiaomi delivered a real alarm; bearings exact on both. Neither
  showed a UK arrow: both compasses asked for calibrating (the S23's field ended weak where it lay, though which check
  raised the notice at its first opening was not logged; the Xiaomi's chip most likely reported itself uncalibrated). The
  35% field check and its limits are the same as in 1.8.2. No wrong arrow, crash or missed alarm.
- **Ali's decisions (31 Dec):** no more code changes for 1.8.3 unless a phone test finds a wrong arrow, a crash or a missed
  alarm. Next update, after 1.8.3: near Makkah a Wi-Fi reading should speak but never point (today it can, and an old scan
  can show a wrong arrow for about 2 s outdoors, about 20 to 60 s indoors); and the watch update (the live watch near Makkah
  still points from the saved place).
- **1.8.2 against 1.8.3 on the emulator (31 Dec evening, the same compass readings for both, 144 main cases each):** in
  those cases 1.8.3 never ended on "calibrating" where 1.8.2 pointed, and once settled both gave the same answer every time.
  1.8.3 says it less: not at every opening (1.8.2 flashes it for 0.2 s at its slow magnet rate), not after a turn (1.8.2
  did in 20 of 20 at that rate) and not when the phone is picked up (1.8.2: 4 of 4). Two ways 1.8.3 says it more or sooner:
  a disturbance of half a second to two seconds shows it briefly (6 of 8; 1.8.2 none), then it clears by itself; and a field
  just inside the limit with chip noise reaches it sooner (32.3 µT: about 4 s against about 8 s; both end on it). Both can keep it while the screen
  stays open after a field settles just inside the limit; 1.8.3 clears it on Home and back, 1.8.2 (on the emulator) only on
  another tab.
- **Signed off (31 Dec 2026):** Ali listened to both new sounds and approves them; the independent review passed the final
  app code.
- **Privacy clean up (1 Jan 2027):** two map screenshots kept as evidence on the public 1.8.3 branches also showed another person's
  live shared location. All 8 research pictures and the raw recording are deleted from the branch (Ali keeps the
  recording privately), the notes no longer name the hotel or give exact bearings from home. PR 32 went in as a merge commit by mistake, so with
  Ali's approval `main` was rewritten to one commit with the same files, after a full private backup; GitHub's block on
  force pushes was off for that one push only. `main`'s history now holds none of it.
- **Left:** Google's review; GitHub Support ticket #5245767 (erase the old pull request commits). Data safety did not need a change.
- **Ali's rule (1 Jan 2027): no internal testing, no tester or email lists, no staged percentage. Releases go straight to
  everyone, and nothing he did not ask for is added without asking him.**

## Where it stands (16 Dec 2026)
- **Live on Google Play:** phone 1.8.2 (versionCode 15; public page "Updated on 16 Dec 2026", its What's new is the widget
  line, read 16 Dec 2026 18:40), watch 1.7.0 (1003). It went live the same day it was submitted.
- **1.8.2 is the Today widget only.** Users said the widget had big gaps, did not show
  which prayer is now, and took too much space. Now: in a taller widget a slim band shows the next prayer and its countdown, the
  rows keep their own height, and on Android 12 and later the widget's card ends under its last row (the wallpaper shows below)
  instead of filling a tall slot with empty card (Ali, from emulator pictures: "I want them to have height only for the content
  area"). The store description and pictures stay as they are; only What's new changes (six languages).
- **For Ali: open the unread 15 Dec 2026 Play policy notice in Play Console** (a review replies session flagged it; it may carry a deadline). Nothing else is pending for him. No scheduled check runs.
- **After-release clean up done 16 Dec 2026** (a cloud session: records, branches; GBrain and Drive are not reachable from
  the cloud, so the first session that has them compares GBrain with HANDOVER §11 and updates it).
- **Git (1 Jan 2027):** `main`, and `claude/1-9-0` until Ali merges it; the 1.8.3 branches are deleted. Old release scripts and briefs are in git history (`802d34c` has those up to 1.8.0).

## What 1.8.1 contains
- **From 1.8.0:** optional morning and evening adhkar reminders after Fajr and Asr (tap opens the Tasbeeh); an optional Friday
  reminder an hour before Jumu'ah or Dhuhr, with Surah Al-Kahf; today's times as a picture to share from the Timetable.
- **Steadier Qibla compass (Ali's report, 1 Dec 2026: the calibration message kept appearing and the screen was not stable).**
  The phone's own calibration report is judged over the last two seconds instead of reading by reading, so a flickering
  report no longer swaps the dial and the message back and forth. On Ali's Redmi recording with the report made to flicker
  at random: 218 swaps in 3 minutes on 1.7.1, 24 on 1.8.1. A real calibration loss still shows the message within about a
  second, a magnet at once, and "You are now facing the Kaaba" needs a full second of confidence. **The direction itself is
  calculated exactly as before.**
- **What was found on his Redmi:** its compass chip reported itself uncalibrated on every reading for minutes, so there the
  message is correct and no app may hide it. A figure of eight away from magnets, cases and chargers brings the dial back.
- **Checked:** unit tests (core 295, app 386, watch 27, 0 failed), lint 0 errors, both bundles, the Qibla device tests on the
  emulator, independent review rounds. **Not checked:** a phone whose report really flickers, and a phone being moved.
- **What's new** in the store: the 1.8.0 line, then the Qibla line, in all six languages (`docs/store/LISTING.md`,
  `docs/store/LISTING-LOCALES.md`).

## Decisions in force (Ali)
- No ads, no accounts, no server of our own, no revenue, ever. Sadaqah jariyah.
- Usage counts stay opt in, off by default, a closed list of events, never about belief, method, settings or location.
- Store listings in six languages only, the same as the app: English, Arabic, Urdu, Bengali, Turkish, Indonesian.
- New features live inside existing tabs. Tasbeeh stays in My prayers.
- Qibla: accuracy outranks looks. Keep the 1.7.0 dial (hand points at the Kaaba) and the confidence gate. The chip's own
  calibration report is judged over 2 s and never overridden (HANDOVER 5.46).
- Qibla from 1.8.3 (Ali delegated, 20 to 24 Dec 2026): no arrow unless the position's worst case error is 5° or less, never
  within 600 m of the Kaaba; precise location for the Qibla only, on the phone, the exact position never saved (HANDOVER 5.47).
- Large text (24 Dec 2026): text scales with the phone setting; a quick look at 1.3 is enough, 2.0 is not checked or a blocker.
- Phone tests are hands off: Ali only plugs the phone in; only the `.sideload` copy is used and it is removed once all passes.
- The religious disclaimer is never removed, softened or buried. Its dua request is the app's only ask.
- The only rating prompt is Google's in-app review card at a calm moment (at most 3 times, 120 days apart). Review replies
  never ask for stars.
- Translations are Claude's own, with no native review. Only new or changed strings are re-checked
  (`docs/translation/reviewed.json`).
- Design: Quiet Glass only (`docs/DESIGN_SYSTEM.md`), checked in light, dark and right to left. Large text: a quick look at 1.3 only, 2.0 is not checked (Ali, 24 Dec 2026).
- Android 7 to 13 are supported but not tested; emulator testing is enough. Ali never tests the watch.
- Ali presses every Merge, Submit and Publish button unless he says otherwise for that job.
- Releases: straight to production, full rollout. No internal testing, tester lists or staged percentages (Ali, 1 Jan 2027).
- Play Console trader status: Non-trader (already declared; checked 2 Dec 2026).

## Known, not fixed
- Timetable day cards in Urdu print "AM 5:37" (pre-existing, for a later release).
- The calibration message could mention magnets, cases and chargers (Ali's call).
- On a small round watch at large text, the disclaimer's top line touches the clock at the end of the scroll.
- Saved places for travel is a real gap (medium effort, not planned).
- Morning and evening remembrance reminders were asked for on 10 Nov 2026; 1.8.0 added the adhkar reminders.

## Where things are
- Code: GitHub `aliimrankhan86/SajdaTime`, `main`, cloned on Ali's Mac at `~/Developer/SajdaTime`.
- Rules: `CLAUDE.md`. Briefing for any AI: `docs/AI-START-HERE.md`. How a job and a release day run: `docs/AI-WORKFLOW.md`.
- Release script to copy for the next release: `docs/release-tools/release-1.9.0.sh` (next phone versionCode 18 after 1.9.0).
- Privacy policy: https://aliimrankhan86.github.io/SajdaTime/privacy.html (updated 30 Dec 2026 for 1.8.3: precise location, near Makkah, for the Qibla only).
- GBrain (Ali's memory on the Mac): `projects/sajdatime`.

## Contact
The public email for the app is aikstudies@gmail.com.
