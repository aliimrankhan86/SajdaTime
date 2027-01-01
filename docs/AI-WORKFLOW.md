# How work gets done on SajdaTime (read this first, any AI)

Written 24 Nov 2026 after release 1.7.0 and the 1.7.1 widget redesign; release day steps added after 1.8.0 (26 Nov 2026). It records what worked, so the next AI can pick up any job quickly. Facts that change live in `docs/HANDOVER.md` §11. Rules live in `CLAUDE.md`. This file is the how.

## Who does what
- **Ali** (owner, not technical, minimal effort): decides what, presses Merge, signs and uploads with his own key, presses Send for review. Never ask him to paste long instructions or to test the watch.
- **Claude Code on his Mac** (Terminal in ~/Developer/SajdaTime): builds, tests, emulator, pictures, commits, pushes, opens pull requests. Must be in auto mode, or it cannot write files or run commands.
- **claude.ai SajdaTime project session** (cloud): plans, reviews pictures, checks GitHub and Play Console in Ali's Chrome, writes store text, merges the PR on GitHub when Ali has said so. It reads and writes the Mac folder but cannot type into Claude Code and cannot push.
- **Scheduled tasks** (cloud, run on his Mac): keep the work moving if a chat or usage limit stops. A one-off task finishes the job, then is switched off.

## The channel between the two Claudes (files in build/, gitignored)
- Claude Code writes `build/<job>-progress.md`, dated with the Mac clock (UTC), ends with `STATUS: DONE` or `STATUS: BLOCKED <need>`.
- The project session writes findings to `build/<job>-review.md`. Claude Code reads it before finishing.
- The job brief is `build/<job>.md`. Ali gets ONE paste line for Claude Code that points at it.

## A normal release or change, in order
1. Design shown first as a private artifact page (light, dark, large text, Urdu), Ali says yes.
2. Brief written to build/. Claude Code builds on a branch, full gate and lint, device tests, pictures in light, dark, Urdu, Arabic, smallest size (large text: a quick look at 1.3 only, Ali 24 Dec 2026). Fable (`ux-lead`) judges the pictures and an independent reviewer (Opus) checks the diff before commit. A widget change also means measuring its heights again on the emulator (`WidgetRenderEvidenceTest#today_needs`, then the fit tests).
3. Project session reads the pictures and the diff, then merges on GitHub when Ali has said so for that job (as for 1.7.1), and deletes the branch. Without that word Ali presses Merge himself (CLAUDE.md).
4. Store: What's new in the six languages (en-GB, ar, bn-BD, id, tr-TR, ur); the full description gains a line for each new feature (CLAUDE.md listing rule), everything else untouched unless Ali says. Release day steps below; Ali presses Submit.
5. Prove it is live from the public Play page "Updated on" date, signed out. Then clean up (CLAUDE.md "After every release") and update HANDOVER §11, PROJECT_BRIEF and GBrain together.

## Test only what is new (Ali, 26 Nov 2026)
- Shipped text and translations are already tested. `docs/translation/reviewed.json` records every checked string per language with a hash. Re-check a string only if it is new or its hash changed, in all six languages, then add it to the file.
- Pictures and device tests cover only new or changed screens and code. The automatic gate still runs in full. Write in the job's progress file what was checked, so nothing is tested twice.

## Always tell Ali whether work is running (Ali, 26 Nov 2026)
- He does not want to wait without knowing. Whenever a session or scheduled run stops, finishes, is blocked or needs him, tell him in plain words straight away (a push notification when he may be away): "Stopped" or "Still working", why, and the exact one line to paste or the one button to press next.
- Never end silently, and never leave him to guess whether anything is still happening.

## Traps that cost time
- Play sends no email when a review passes. Check the public page date.
- Never install the Play package name on his phones, only the `.sideload` copy.
- A scheduled-task session cannot delete its own task: it disables it, the project chat deletes it.
- The cloud session cannot reach GitHub over SSH. Pushes and pulls happen in Claude Code.
- Claude Code in "don't ask" mode blocks all writes. Shift+Tab to auto mode first.
- Raw widget and store numbers are read from pictures and tests, never assumed.

## Release day, as done for 1.8.0 (26 Nov 2026, about 40 minutes after Ali's Merge)
1. On `main`: `docs/release-tools/set-release-date.sh "<d Month yyyy>" <version>` if the privacy page changed; copy the last `release-<version>.sh`, change version, versionCode and size baseline; commit, push, run it. It builds and checks the signed bundle into `~/Developer/SajdaTime/SajdaTime-<version>/` (never open the key).
2. Play Console in Ali's Chrome (Claude in Chrome): Production, Create new release. Release name `<code> (<version>)`; paste What's new into the pre-filled language tags (Indonesian is `id`); Save as draft. A draft with no bundle can be saved while the previous release is still in review: it is not queued and does not touch that review (1.8.1, 1 Dec 2026). Adding the bundle and sending while the previous release is in review replaces it there and restarts Google's clock: that is Ali's call, as on 2 Dec 2026 (1.8.1 replaced 1.8.0). Then What's new must carry both releases' lines, because users on the live version never saw the replaced one's.
3. Store listings, Edit default listing: replace the full description language by language ("Next language"), Save as draft each, read each back. Then Next, leave the AI declaration on "Don't label assets", Save. Only that Save puts it in Publishing overview.
4. Ali drags the `.aab` into the draft, or clicks Upload and pastes the path in the file window with Cmd Shift G (the browser tool cannot upload a file over 3.8 MB; a bundle is about 9 MB). Claude presses Next, checks the preview (devices lost must be 0; "no debug symbols" is the usual only warning), Save.
5. Publishing overview lists every change (1.8.0: 7 = the release plus six descriptions). Ali presses Submit. It reads "Changes in review".
6. Records (HANDOVER §11, PROJECT_BRIEF, AI-START-HERE §2, AI-WORKER-BRIEF §2, GBrain), then the clean up in `CLAUDE.md` "After every release" (branches, local files, AI notes, Google Drive, GBrain); then set one one-off cloud routine about 14 days later to prove live, record it and email Ali (he will not remember to report it), unless Ali says no, as on 2 Dec 2026 for 1.8.1 (he deleted the routine himself: one made through the API cannot be deleted or switched off by an agent). Delete the signed bundle folder once Google shows the release in review.

## Example: 1.8.0 (26 Nov 2026)
Three features in one release (adhkar reminder, Friday reminder, share today's times as a picture). Brief and checklist in build/ written by the project session, built item by item in Claude Code on branch `claude/1-8-0`, versionCode 13 / 1.8.0, watch untouched at 1003 / 1.7.0, Play draft "13 (1.8.0)" with What's new and the full description in six languages.

## Example: 1.8.2 (16 Dec 2026)
Design only (the Today widget). Ali chose the emulator over his phone: `SajdaWidgetReview` (API 36), `installSideload`, the widget added with the picker's Add button (HANDOVER lesson 203), exact sizes from `WidgetRenderEvidenceTest`. Pictures went to Ali as one labelled sheet opened in Preview (`open file.png`), before and after side by side; he decides from pictures, not descriptions. His change after approval (no empty height) went on `claude/1-8-2-compact-widget`; the signed bundle was built from that branch before his Merge with `SAJDA_BRANCH=<branch> release-1.8.2.sh`. Play draft filled while the gate ran; Ali dragged the bundle, Claude checked the preview and saved, Ali submitted, then merged.

## Example: 1.8.1 (1 to 2 Dec 2026)
Ali reported the Qibla calibration message flickering. Fixed in `core/SteadyAccuracy.kt` on `claude/qibla-steady`, tested on his Redmi over USB from the Mac (the phone's own installer, since HyperOS refuses `adb install`), merged at his word, signed as 14 / 1.8.1. He chose to send it while 1.8.0 was still in review, so it replaced 1.8.0 and carried 1.8.0's What's new line plus the Qibla line in six languages. Submitted 2 Dec 2026, quick checks passed the same minute. Then the repo was trimmed to what is current.
