# Start here: briefing for any AI working on SajdaTime

Self-contained. Read all of it before you change anything or ask Ali a question. It tells you what the app
is, what is live, which branch to use, how the design system works, the rules that cause the most mistakes,
and how to finish. Kept current by every session that moves the project (last updated 1 Jan 2027).

> **Work in progress (1 Jan 2027): 1.8.3 is PR 32 against `main` (it holds PRs 29, 30 and 31 too), signed off by Ali, to be squash merged by him; not on `main` yet; tested on the emulators (final code, 31 Dec 2026, Ali's last round included) and checked on the S23 and the Xiaomi on that code (no wrong arrow, crash or missed alarm); code frozen by Ali (no change unless a phone test finds one of those); the watch update and the near-Makkah Wi-Fi fix are for the next update, after 1.8.3; compared with live 1.8.2 on the emulator with the same compass readings (`tools/compass-compare.sh`); Ali presses "Squash and merge", then internal testing before production.** Check out
> `claude/adhan-madinah-app` (it holds all three) and read the first STATE OF PLAY block in `docs/HANDOVER.md` §11 on that branch. It has what was
> done, the decisions Ali made or delegated, and the numbered steps to finish. Do them without asking him except where marked.

`AGENTS.md` (loaded by Codex, Cursor and similar tools) and `CLAUDE.md` (loaded by Claude) both point here.

---

## 1. What SajdaTime is

A free, ad free, privacy first Muslim prayer times and Qibla app for Android phones, home screen widgets and
Wear OS. Charity (*sadaqah jariyah*): no ads, no accounts, no own server, no revenue, ever. Prayer times are
calculated on the phone and never need the network. It must work for the masses: no signal, old phones,
people who never change a setting, people who cannot read English, right to left readers.

**Ali** is the owner. He is not technical. Write to him in plain UK English, recommendation first, short, no
hyphens or em dashes. He decides anything visual, from screenshots. Before he sees any visual, run the §0.5
sameness check and, for anything non trivial, an Opus audit. When unsure, ask him (with a
recommendation) instead of guessing. Never ask him to test the watch.

How a job is split between Ali, Claude Code on his Mac and the claude.ai project session (the `build/` progress and review
files): `docs/AI-WORKFLOW.md`.

## 2. What is live, and which branch to use

Check what is live yourself: the public page
`https://play.google.com/store/apps/details?id=com.sajdatime.app` shows "Updated on"; that date moves only
when a release publishes.

| Branch | What it is | What you do with it |
|---|---|---|
| `main` | **1.8.2** (phone 15, watch 1003 / 1.7.0): the Today widget only (slim countdown band in a taller widget, rows at their own height, the card ends under its last row; DESIGN_SYSTEM §9, 16 Dec 2026), **LIVE since 16 Dec 2026** (public page "Updated on 16 Dec 2026"). 1.8.1 (phone 14: adhkar and Friday reminders, share today's times as a picture, steady Qibla; HANDOVER 5.43 to 5.46) was live before it (public page "Updated on 2 Dec 2026") until the page moves again | Never push to it or merge into it yourself. Cut new work from it |
| `claude/qibla-steady-1-8-3` (PR 29), `claude/qibla-sun-checks` (PR 30, on 29), `claude/adhan-madinah-app` (PR 32, against `main`, holds all of 1.8.3) | 1.8.3: Qibla fix, sun checks, Madinah adhan, everyday Qibla (merged 30 Dec 2026); emulator tested 30 Dec 2026, not released | Finish per HANDOVER §11 first block, on `claude/adhan-madinah-app` |
| your branch | `claude/<task>` or `deepseek/<task>`, cut from `main` | Commit and push here; a pull request into `main` only when Ali says so, after review |

Besides `main`, only the 1.8.3 branches exist (30 Dec 2026: 29, 30, 32, 31 notes, `claude/qibla-everyday` and its fixes branch
`claude/qibla-everyday-fixes`, both merged into 32, plus the superseded `claude/adhan-madinah`). Right after Ali squash merges PR 32, every one that holds the deleted pictures or
recording is deleted (HANDOVER §11, Next, step 1); any other, after 1.8.3 is live.
Two sessions on one Mac: each its own worktree and emulator port (HANDOVER §15 lesson 208).

**Nothing depends on Ali's Mac (Ali, 24 Dec 2026: "even if I've lost this laptop, an AI can understand the current situation").**
Everything an AI needs lives on GitHub: the code, every branch and pull request, `docs/HANDOVER.md` §11 (state and to-do),
`docs/PROJECT_BRIEF.md`, this file, `DESIGN_SYSTEM.md`, store text, test evidence in `docs/research/` (field screenshots are never kept, HANDOVER lesson 221).
Any machine can pick up with a fresh clone of `aliimrankhan86/SajdaTime`. GBrain (on the Mac) and the claude.ai project docs
are copies for convenience; if they disagree with GitHub, GitHub wins. Two things are not on GitHub, on purpose: the
upload key (never read, copy or commit it), and Ali's raw Madinah adhan recording, kept privately on his Mac (nothing builds
from it). The app is signed by Google (Play App Signing), so a lost upload key is not fatal:
Ali asks Play Console support for an upload key reset and a new one is made on the new machine. Every session that moves the
project pushes its notes before it ends, so a lost Mac loses nothing but uncommitted work. The 1.8.1 branch `claude/qibla-steady` was merged at Ali's word on 1 Dec and deleted. On 2 Dec 2026 old release scripts, finished one-off briefs and superseded store text were removed (git history keeps them; `802d34c` is the last commit that has them).

Every other branch was deleted on 30 Oct 2026 at Ali's word ("delete the old branches ... which could cause confusion"):
all of them were already wholly inside `claude/1-6-0`, except two dropped on purpose, kept as tags
`archive/analytics-default-on-1-4-0` and `archive/customer-review-pain-points-9d35kl`. DeepSeek's picture record of the
design deviations was dropped on 31 Oct 2026 (Ali: "if it is not required then remove it"), kept as tag
`archive/ds-deviations-record`: the deviations themselves are listed in `03-components.md` (Drive "SajdaTime (private)" > 01 Design system) §3.6. Tag `v1.5.0` is old (it marks 1.5.0, not what is live now); releases since are not tagged, the public Play page is the record.

Version numbers: phone 1.8.2 / versionCode 15 on `main` (the watch stays 1.7.0 / 1003: `:wear` did not change); the next phone release is versionCode 16. Release steps for any release: bump the phone versionCode (and the watch only if it changes), retake `docs/store/screenshots/` (Times, Ramadan, widget), update the store listing so it sells the whole app first then the changes (`CLAUDE.md` rule, HANDOVER §5.38), `RELEASE-<version>.md`, the privacy page date only if data handling changed (`set-release-date.sh` on release day; 1.8.0 did it on 26 Nov 2026). The release script is `docs/release-tools/release-<version>.sh`, copied from the last one (`release-1.8.2.sh` now). Ali presses every merge, submit and publish button.

## 3. Read before you work, in this order

1. `CLAUDE.md`: the hard rules. Several are owner decisions that must never be reversed.
2. `docs/HANDOVER.md` section 11, **the first 📍 block only**: what is true now, what is left, whose job it is.
   Everything below that block is dated history: reasoning, not tasks. Do not invent work from it.
3. `README.md` (Drive "SajdaTime (private)" > 01 Design system), then the page it points to for your job (section 5 below).
4. A helper model (DeepSeek or similar): `docs/AI-WORKER-BRIEF.md`, which sets your limits. Never
   translations, user facing words, alarms, widgets, usage counts, privacy, signing, calculations, data
   logic or design, even with a spec.
5. For a specific feature: `05-screens-and-features.md` (Drive "SajdaTime (private)" > 01 Design system), then the code it names.

## 4. The app in one screen

Four tabs, fixed order: **Times, Qibla, My prayers, Settings**. Floating glass tab bar. Everything else opens
as a dialog or bottom sheet over the tab. Code under `app/src/main/java/com/sajdatime/app/`; rules and
calculations in `core/` (plain Kotlin, portable to iPhone); watch in `wear/`.

- **Times**: the current period's sky (dawn, day, evening, night), a sky band under the date (a full width arc
  of the five prayers, ticks fill as prayers pass), the city, Gregorian and Hijri date (opens Islamic dates),
  the next prayer card with a countdown, notices (Makkah fallback, approximate times, Eid, Ramadan,
  permissions), six prayer rows with Now and Next and a bell each, time left on the Now row, an optional Duha
  row (off by default, Sunni only), Timetable with Save as PDF, and "Different from your mosque?".
- **Qibla**: a turn sentence first, the dial (the needle is you, the Kaaba stays upright), legend, details.
- **My prayers**: a private checklist, off by default; ticks, pause, week rings, Last 30 days, fasts to make up.
  Records, never judges.
- **Settings**: prayer times (location, school, method, jama'ah times, match your mosque, Islamic dates),
  appearance (theme, language), reminders, My prayers, About (disclaimer first).
- Also: three home screen widgets (all restyled to one look in 1.7.0; sizes set from measured heights, `WidgetRenderEvidenceTest`, run with `-e widgetEvidence true`, see HANDOVER section 11),
  notifications, Ramadan card and timetable, the Wear OS app and tile.

Languages: English, Urdu, Turkish, Indonesian (`values-in`), Arabic, Bengali (30 Oct 2026). Urdu and Arabic are right
to left. Adding one: the checklist in `06-content-and-language.md` (Drive "SajdaTime (private)" > 01 Design system) §6.6; the tests find a new
`values-<lang>/` folder on disk and fail until it is registered. Text held to one line shrinks to fit (`shrinkToFit`).

Not in 1.6, do not build without Ali: the jama'ah reminder (dropped, 2 Nov 2026: mosque times are not reliable). Sunnah fast reminders ARE in 1.6.0 since 2 Nov 2026 (HANDOVER 5.41); their old note, kept as history: (1.6.1, logic built and
switched off), tasbih, adhan choice per prayer. Never: a missed or qada prayer counter, network for times,
anything that sells or nags.

## 5. The design system (added 25 Oct 2026)

The design system pages (Google Drive, "SajdaTime (private)" > 01 Design system; the token JSON is in `docs/design-system/tokens/`) are the reference for anything a user sees.

| Page | Use it for |
|---|---|
| `README.md` | Reading order, what wins when sources disagree, code map of every UI file |
| `01-principles.md` | Identity (Quiet Glass), what green and amber mean, what the app never does |
| `02-foundations.md` | Colour, type, spacing, layout, shape, elevation, motion, haptics, icons |
| `03-components.md` | Every component: anatomy, sizes, states, accessibility, iPhone equivalent; known deviations in §3.6 |
| `04-patterns.md` | Navigation, messages, choices, states every screen needs, undo, permissions, religious content |
| `05-screens-and-features.md` | Every 1.6 screen top to bottom with every state; features; defaults |
| `06-content-and-language.md` | Voice, house style, banned words, numbers and dates, languages, right to left |
| `07-accessibility.md` | Contrast, targets, text size, screen readers, checklist |
| `08-surfaces.md` | Widgets, Wear OS, notifications, PDF, launcher icon, store pictures |
| `09-ios-mapping.md` | Tokens, components and icons (Material to SF Symbol) for the future iPhone app |
| `10-new-feature-playbook.md` | **Follow it start to finish for any new feature or screen** |
| `CHANGELOG.md` | Every change to the folder, dated, with the reason |
| `tokens/*.json` | Exact values: colour, typography, spacing, motion, shape |

How it stays true:

- **`DesignTokensTest`** (12 checks, app unit tests) fails the build if a colour, Material role, widget or
  watch colour, gap, duration or type style differs between the code and `tokens/`, if any hex quoted in a
  page is not a token, or if a phone UI file is not named in the pages.
- So: change a value in `app/src/main/java/com/sajdatime/app/ui/theme/` **and** the token JSON in the same
  commit, and add a line to `CHANGELOG.md` (Drive "SajdaTime (private)" > 01 Design system). Add a UI file → describe it in the right page
  and add it to the README code map. Add a colour pair → add it to `ColorContrastTest`.
- **Never invent a value.** A new colour, size, gap or timing is a design decision for Ali.
- `docs/DESIGN_SYSTEM.md` still owns Ali's rules (§0, read before any visual change), the **button inventory**
  (§4.1, enforced by `DesignRulesTest`: a new button needs a row there), the decision log (§9) and **open
  decisions** (§11: never build an answer to an OPEN item). Its older value tables lose to `tokens/`.
- What wins: Ali's decisions and `DESIGN_SYSTEM.md` §0 and §4.1 → §11 open items → the code → `tokens/` → the pages.

**Known deviations (open item `ds-deviations`): do not copy them, do not fix them without Ali.** Listed in
`03-components.md` §3.6: `bodySmall`, `labelSmall`, `titleSmall` used 13 times though `Type.kt` does not
define them (below the 14sp floor); two cards not at 24dp; older dialog rows; the Qibla tab's 20dp gutter;
one red error line in setup; the watch tile's own greens; the old icon green on the watch and Android 7
icons. New work follows the rule column; each fix is a visible change Ali decides from pictures.

## 6. Rules that cause the most mistakes

Visual:
- Every action is a solid `CtaButton` with white bold text. The only text links are "Close" and "Got it" at
  a dialog's foot (plus the usage question's two bold links). No outlined or tonal buttons.
- Gaps from `Space` (4, 8, 12, 16, 24) by relationship, never a number. Durations from `Motion` (150, 250,
  400); no springs, loops or entrance animation. Colours from `MaterialTheme` roles; no hex in a composable;
  read the theme from `LocalDarkTheme`.
- No two icon buttons side by side. Every dialog the user can leave has a close X (a must answer question
  does not).
- Never show meaning by colour alone. Targets at least 48dp. Text in sp, nothing below 14.

Words:
- No hyphens or em dashes in app text (except names like Eid al-Fitr). Sentence case. Never uppercase in code.
- Every new string in every language in the same commit. Prayer and madhab names exactly as written.
- "SajdaTime" is never translated or written in another script, in any language: it is the Play Store name
  (Ali, 30 Oct 2026). `TranslationIntegrityTest` and `tools/check-translation.py` fail if it is.
- Translations already reviewed are not reviewed again: `python3 tools/translation-ledger.py` lists what is new or
  changed, review only that, `stamp` after the reviewer passes (Ali, 30 Oct 2026).
- Never "missed", "qada", "must", "valid" for prayers; explanations end "follow your mosque".
- The religious disclaimer is never removed or softened; its dua request is the only ask in the app.
- No rating or sharing asks in our words (only Google's own card and the passive About rows).
- Every release, the store description names everything the app offers first, then What's new gives the changes
  (Ali, 30 Oct 2026, hard rule; HANDOVER §5.38).

Privacy and safety:
- No network for prayer times, ever. Location coarse, foreground, on device. No new usage count event,
  parameter or user property without Ali and a privacy policy change. Never send sect, method or settings.
- Never touch, request or view the release signing key or `keystore.properties`.

Platform:
- iPhone is planned: every plan states its iPhone effect in one line (none, carries over, or Android only
  because); new rules and calculations go in `core/` as plain Kotlin with no `android.*` import; stored data
  as plain values or JSON; name the SF Symbol beside any new Material icon. No iOS code until Ali decides.
- Install on Ali's phone only with `./gradlew installSideload`, never `installDebug`.

## 7. Before you say done

```bash
# Design, contrast and token checks
./gradlew :app:testDebugUnitTest --tests '*DesignTokensTest' --tests '*DesignRulesTest' --tests '*ColorContrastTest'
# Full gate before anything merges (Ali's Mac needs JAVA_HOME set to 21 first)
./gradlew clean test lint :app:bundleRelease :wear:bundleRelease
```

- Unit test counts on 2 Dec 2026 (1.8.1): **app 386, core 295 (1 skipped), wear 27**, 0 failed. If you add tests, update
  `EXPECTED_COUNTS` in `docs/release-tools/release-1.8.2.sh` and the counts in `docs/AI-WORKER-BRIEF.md`.
- Run the checks in `10-new-feature-playbook.md` (Drive "SajdaTime (private)" > 01 Design system) §6 and paste the counts. Never write
  "done", "every" or "all" without them.
- Any visual change: screenshots in light, dark and Urdu (one quick look at 1.3 text; 2.0 text is not checked, Ali 24 Dec 2026), shown to Ali with the install command and
  the commit he should see. He decides.
- Get an independent review of the diff before committing (the `reviewer` agent, or ask Ali).
- Commit messages explain why, what was rejected and what was not tested. Update the first block of
  `docs/HANDOVER.md` §11 and `docs/PROJECT_BRIEF.md` when the state changes. Push your branch.
- Say plainly what you did not check.

If anything here conflicts with `CLAUDE.md` or Ali's own words, stop and ask Ali.
