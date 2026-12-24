# SajdaTime: project brief (snapshot 16 Dec 2026; 1.8.2 (the compact Today widget) is LIVE since 16 Dec 2026)

The source of truth is `docs/HANDOVER.md` §11 (first block). This file is the short version Ali's claude.ai project reads live from GitHub (raw.githubusercontent.com/aliimrankhan86/SajdaTime/main/docs/PROJECT_BRIEF.md), so **every commit that moves the project updates it too** (CLAUDE.md commit rule). If they disagree, HANDOVER wins. Trimmed to the current state on 2 Dec 2026; older history is in HANDOVER and git.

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
- **Git:** only `main` (PR 27 merged, its branch deleted). Old release scripts and briefs are in git history (`802d34c` has those up to 1.8.0).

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
- The religious disclaimer is never removed, softened or buried. Its dua request is the app's only ask.
- The only rating prompt is Google's in-app review card at a calm moment (at most 3 times, 120 days apart). Review replies
  never ask for stars.
- Translations are Claude's own, with no native review. Only new or changed strings are re-checked
  (`docs/translation/reviewed.json`).
- Design: Quiet Glass only (`docs/DESIGN_SYSTEM.md`), checked in light, dark and right to left. Large text: a quick look at 1.3 only, 2.0 is not checked (Ali, 24 Dec 2026).
- Android 7 to 13 are supported but not tested; emulator testing is enough. Ali never tests the watch.
- Ali presses every Merge, Submit and Publish button unless he says otherwise for that job.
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
- Release script to copy for the next release: `docs/release-tools/release-1.8.2.sh` (next phone versionCode 16).
- Privacy policy: https://aliimrankhan86.github.io/SajdaTime/privacy.html (data handling unchanged since 1.7.0).
- GBrain (Ali's memory on the Mac): `projects/sajdatime`.

## Contact
The public email for the app is aikstudies@gmail.com.
