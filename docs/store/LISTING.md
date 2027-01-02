# Play Store listing copy

> **Hard rule (Ali, 30 Oct 2026; HANDOVER §5.38):** every release, the full description sells the whole app first: every
> feature the build has, benefit first, easy to scan, inside the limits, in every language. What's new then gives the
> improvements and fixes. A feature added in a release gets its description line in that release.

Everything Google asks you to type into the Play Console, written out so you can paste it.
Character limits are Google's and are checked below each block.

---

## App name (max 30)

```
SajdaTime: Prayer Times, Qibla
```

`30 / 30` — the ampersand version is one character over, hence the comma.

---

## Short description (max 80)

Live since 1.6.0 and unchanged since (checked signed out 13 Nov 2026):

```
Offline prayer times (namaz), adhan, Qibla and a private salah tracker. Wear OS.
```

`80 / 80`. The notes below are the reasoning behind the wording rules, kept because they still apply.


> **Changed 3 Oct 2026, to be applied in the Console with the 1.3.0 release.** It used to end
> `No tracking.` The app now offers optional, opt in usage counts (docs/ANALYTICS_PLAN.md), so
> that line would be misleading even though the counts are off by default. `No accounts` replaces
> it: true, short, and a privacy word, which this section shows the checker accepts. `No accounts`
> has not been tested on its own, so use the method at the end of this section (change one phrase,
> save, reload, re-read) and revert to a wording without it if the promotion notice returns. **Live
> since 1.3.0 (4 Oct 2026). Confirmed on the public page on 16 Oct 2026: the short description ends
> "No accounts." and the word "No tracking" appears nowhere.**

### Do not put "Free" or "No ads" back

This used to end `… no accounts, no tracking. Free.` and the Console answered with a
promotability notice:

> "Your app may not be promoted on Google Play because your short description does not meet
> the following guidelines: • Should not use keywords that indicate price or promotion"

That is **advisory, not blocking** — the listing saves and publishes either way. What it
costs is eligibility to be featured or included in Play's curated collections. For an app
with no marketing, no budget and no reviews yet, organic discovery *is* the distribution
model, so the notice is worth more than the word.

It was also the weakest word in the sentence. Play prints **Free** next to the Install
button by itself, and the full description gives it a whole section, so the short
description was buying nothing with its last five characters.

**What replaced it, and why that and not something else.** The freed space went to
*"for Sunni and Shia"*, because it is the only claim in this listing a competitor cannot
easily copy. Most prayer apps treat Shia conventions as an afterthought or omit them; this
one implements the Jafari Maghrib rule and the correct Asr rule per madhab, and a Shia user
previously had no way to learn that from the store page at all.

Rejected, and why:

| Candidate | Why not |
|---|---|
| `… No ads, no accounts, no tracking.` (73) | Safe, but leaves seven characters unused and says nothing a dozen other apps do not |
| `… for Sunni and Shia. Private by design.` (77) | "Private by design" is marketing abstraction. `CLAUDE.md` requires this app to work for someone who has never changed a setting and may not read English well; "no ads, no tracking" is concrete and survives translation, "private by design" does not |
| Adding *Adhan* for search volume | Rejected while the app played only a user-chosen sound. **Since 1.5.0 a built-in adhan ships for Sunni and Shia users** (one recording per school), so the word is now accurate. 19 Oct 2026: it is in the 1.5.0 short description below, which goes up only with 1.5.0 and only with the owner's yes at paste time |
| Adding *Namaz* / *Salah* for search volume | ~~Keyword stuffing in an English sentence, and Play flags that separately~~ — **this was later reversed for `namaz` only.** See "Why *namaz* went in after all" below |

`no accounts` was the item dropped from the trust triad — it is the least sharp of the
three and is still in the full description.

**One judgment call worth knowing about.** Naming both traditions is inclusive and true, and
it is a deliberate choice to say it on the front of the listing rather than only inside.
If you would rather the store page not foreground the distinction, dropping `for Sunni and
Shia` is a straight swap and nothing else in the listing depends on it.

### "No ads" is also a promotion keyword — this was measured, not guessed

Removing `Free.` **did not clear the notice.** The listing was saved and the page reloaded
from the server, and the identical bullet came back on a fresh render:

> "Should not use keywords that indicate price or promotion"

So the check is real and re-evaluated, not a stale message left over from the previous text.
Working through what was left — `Offline`, `prayer times`, `Qibla compass`, `Sunni and
Shia`, `No ads`, `no tracking` — only one of those is about money at all. `No ads` describes
how the app is (not) monetised, which is exactly the class of claim the guideline names.
Google does not publish the keyword list, so this is elimination, not a rule anyone can read.

Losing it costs less than it looks like it should. Play renders a **Contains ads** badge on
listings that have ads, and shows nothing on listings that do not. The absence of ads is
therefore already stated by Play itself, in its own UI, in a place users trust more than
they trust the developer's own sentence — the same argument that retired `Free`. The claim
still appears in the full description's second line, where the metadata policy is content
for it to be.

The freed characters were deliberately not spent *at the time*. They were spent later, on
`(namaz)` — see the next section, which is the argument for why that is not the keyword
stuffing this paragraph was guarding against.

**Confirmed cleared.** After saving with `No ads` removed and reloading the page from the
server, the notice is gone — checked by searching the rendered page for both "may not be
promoted" and "price or promotion" and finding neither, on a listing whose header now reads
*Ready to send for review*. So the diagnosis was right: with `Free` and `No ads` both out,
nothing in this sentence reads as price or promotion to Google's checker.

That also settles, by elimination, that **`No tracking` is not a flagged phrase** — it
survived the check untouched. Privacy words are fine; commercial ones are not.

If the notice ever comes back after an edit, the method is the thing to reuse rather than
the answer: change one candidate phrase, save, reload, and re-read. It does not re-evaluate
live, so a notice still on screen after an edit means nothing until the round trip.

### Why *namaz* went in after all

**Play has no keyword field.** It indexes the app name, the short description and the full
description, and nothing else. So a word that is not in one of those three places is a word
this app cannot be found by, and the short description is one of only three chances.

`namaz` is the everyday word for the five daily prayers across South Asia, Turkey, Iran,
Central Asia, Afghanistan and the Balkans — several hundred million Muslims, a large share of
whom type it in Latin script into an English-language Play search. Before this edit, a search
for "namaz time" matched nothing in this listing at all. That is not a marketing loss, it is
a reachability one, and reach is the entire point of a *sadaqah jariyah* app.

The earlier objection was keyword stuffing, and it was a fair objection to the thing it was
aimed at — a bare list of synonyms bolted onto the end of a sentence. A parenthetical gloss
immediately after the English term is a different construction: it reads as a translation
aid, because that is what it is. `CLAUDE.md` requires this listing to work for a user who
does not read English well, and for that reader the gloss is the *most* useful word in the
line, not decoration around it.

Only `namaz` went in. `salah` and `salat` did not, for two reasons: there is no room left at
`79 / 80`, and both already appear in the full description's fourth line — *"Whether you call
them namaz, salah or salat, these are the same five daily prayers"* — which Play indexes
just as it indexes this one. Putting all three here would have bought nothing and cost the
sentence its readability.

**Checked, not assumed:** after saving, the page was reloaded from the server and searched
again for "may not be promoted" and "price or promotion". Neither is present. A language word
is not a promotion word, which was the open question and is now closed.

---

### Proposed 16 Oct 2026, adopted in 1.6.0: carry "Wear OS" in the short description

```
Offline prayer times (namaz) and Qibla compass for Sunni and Shia, with Wear OS.
```

`80 / 80`. The research found that a Play search for "prayer times wear os" returns only 13 apps (measured 16 Oct 2026, by a read only
research pass, not re-checked by hand), and SajdaTime has a real watch app, so this is a phrase where a high position is realistic.
"No accounts" moves to line 2 of the full description, which Play also indexes. **Apply it only with the same method as above:** paste, save,
reload the listing page from the server, search the page for "may not be promoted" and "price or promotion", and revert to the live text if a
notice appears. "Wear OS" is a platform name, not a price or promotion word, so none is expected, but "No accounts" was also expected to be safe
and was only confirmed after saving.

## Full description (max 4000)

The 1.8.3 block was sent to Google with 1.8.3 on 1 Jan 2027 and is in review. Until it is approved, Play shows the 1.8.0 block below.
Every older listing was removed from this file on 2 Dec 2026 to keep it current; git history holds them.

### 1.9.0 What's new, phone and watch (1 Jan 2027): paste with 1.9.0, only after 1.8.3 is live. The full description stays the 1.8.3 text

Every feature 1.9.0 has is already in the 1.8.3 description, so it does not change (HANDOVER 5.38; Qibla, Wear OS and privacy
lines checked against the code, 1 Jan 2027). English wording by Fable. The other five languages are in
[LISTING-LOCALES.md](LISTING-LOCALES.md).

**What's new**, phone `243 / 500`

```
Near Makkah, the Qibla arrow now waits for a GPS position from your phone. A Wi-Fi position can be from where you were before your journey. Getting a GPS position is quicker near a window or outdoors. Everywhere else the Qibla works as before.
```

**What's new**, Wear OS release `220 / 500`

```
On the Qibla screen, the watch now asks for a figure of eight less often after you turn, when nothing is wrong. Within about 230 km of Makkah, Jeddah included, the watch shows no arrow. Use the Qibla on your phone there.
```

### 1.8.3 listing (30 Dec 2026): paste with 1.8.3. Until 1.8.3 is live, the 1.8.0 text further down is what Play shows

Ali's rule (HANDOVER 5.38): every feature named, then What's new. Added in 1.8.3: the Madinah adhan (Sunni only) and a short
Allahu Akbar on the adhan line, with the app's own sound names in every language; a sun line under the Qibla (the sun checks the
compass, shows the way without it, and Rasd al-Qibla days); the privacy bullet says precise location is used only for the Qibla
near Makkah, if allowed. "On the dial" is not said: the sun is drawn on the dial only with a working compass, and without one the
way is a line of text (review, 30 Dec 2026). Every wording change made for room (Ali, 26 Nov 2026: keep every feature, tighten
wording only), against the 1.8.0 text below:
- Hijri line: "Hijri date (Islamic calendar) and the year's Islamic dates, Shia dates too, shiftable a day or two".
- "Fajr ... time left, a changing sky" (no "and"); Islamic midnight line: "the night's last third, which method made your times".
- "Timetable for today and the next six days ..." became "A 7 day timetable, the month or Ramadan as a PDF, today's times as a
  picture to share". "Qibla direction:" is kept (search phrase, VISIBILITY-KEYWORDS.md).
- Alerts: the full stop after "even with the app closed" dropped; "any sound on your phone" became "any phone sound".
- My prayers: "move to a new phone". Ramadan: "iftar times, countdown, ... Eid al-Fitr and Eid al-Adha greetings"; suhoor reminder
  "before it ends"; "Monday, Thursday" for "Mondays, Thursdays".
- Mosque: "13 calculation methods, such as ..." (was "including"); "move it up to 30 minutes" (was "move a prayer").
- Privacy: "Coordinates never reach the developer or usage counts" (was "Your coordinates never go to the developer or the usage
  counts"); "Town names come from your phone's place service" (was "Your town's name comes from").
- Honesty paragraph, same meaning in fewer words: "from the sun's position", "No mosque, scholar or authority supplies them" (the
  semicolon goes), "One person wrote the app, with help from artificial intelligence, and the app can get things wrong".
- Library paragraph: "Prayer times come from adhan-java", "open source" (no hyphen), "independent timetables" (was "independent
  reference timetables"), "no warranty or promise of accuracy", "where being exact matters" (was "matters to you").
The dua request and "FREE, AND STAYING FREE" are unchanged. Counts by script (Python len, line breaks included): full description
3991 / 4000, What's new 263 / 500. The other five languages are in [LISTING-LOCALES.md](LISTING-LOCALES.md).
Translations by Claude, checked by Claude, no native review.

Data safety (Ali presses Submit): Location → Precise location: optional, used only on the device for the Qibla, never sent off
the phone. Decide collected or not collected with Ali at the Data safety screen (Google: data processed only on the device is
not "collected"; the §5.47 draft said collected).

What's new:

```
The Qibla is steadier and more accurate. Close to the Kaaba it asks for precise location, or tells you to face the Kaaba, instead of guessing. The sun checks the compass, or shows the way without it. New sounds: the Madinah adhan (Sunni) and a short Allahu Akbar.
```

Full description:

```
SajdaTime gives you prayer times (namaz, salah or salat), adhan alerts, a Qibla compass and a private salah tracker, for Sunni and Shia Muslims, on your phone and Wear OS watch.
In English, Arabic, Urdu, Bengali, Turkish and Indonesian. Worked out on your phone, no signal needed. No ads, no account.

PRAYER TIMES AND QIBLA

• Fajr, Sunrise, Dhuhr, Asr, Maghrib and Isha, time left, a changing sky
• Optional Duha window (Sunni)
• Hijri date (Islamic calendar) and the year's Islamic dates, Shia dates too, shiftable a day or two
• Qibla direction: a true north compass that says which way to turn and buzzes facing the Kaaba
• The sun checks the compass, or shows the way without it. Rasd al-Qibla days
• Islamic midnight, the night's last third, which method made your times
• A 7 day timetable, the month or Ramadan as a PDF, today's times as a picture to share

ALERTS AND ADHAN

• Each prayer: off, a notification, or an alarm loud enough for Fajr, even with the app closed
• Adhan (azan) for Sunni and Shia, Madinah adhan (Sunni), a short Allahu Akbar or any phone sound. Hear it first
• A quiet reminder 5 to 30 minutes before a prayer, a silent next prayer notification
• A bell on each prayer turns its alert on or off
• Alert check: what your phone is blocking
• Optional reminders: morning and evening adhkar, Surah Al-Kahf on Fridays

MY PRAYERS

• Private: tick each prayer, see your week as rings and 30 days as a calendar
• It records, never judges. Optional streak, Pause, move to a new phone
• Fasts to make up: one count that goes down as you make them up
• Tasbeeh counter: 33, 99, 100 or no target

RAMADAN AND EID

• Suhoor (sehri) and iftar times, countdown, the fast's length, a Ramadan table, Eid al-Fitr and Eid al-Adha greetings
• A suhoor reminder 15 to 60 minutes before it ends, on by default in Ramadan
• Optional reminders the evening before a Sunnah fast: Monday, Thursday, White Days, Ashura, Arafah, Shawwal

WIDGETS AND WEAR OS

• Three widgets: next prayer, today's times, five prayers in a row
• Wear OS app, tile and Qibla, with your phone or alone

FOR EVERYONE

• Light and dark themes, large text, screen readers

YOUR SCHOOL, YOUR MOSQUE

• Sunni: Hanafi, Shafi'i, Maliki, Hanbali, each with its Asr rule
• Shia: Jafari / Ithna Ashari, with the correct Maghrib rule
• 13 calculation methods, such as Muslim World League, ISNA, Umm al-Qura, Karachi, Diyanet and Jafari
• Your mosque's jama'ah (iqamah) and Jumu'ah times
• Match your mosque: see each time, move it up to 30 minutes or copy its board

YOUR PRIVACY

• Nothing to buy, no accounts, no login
• Optional usage counts, off unless you say yes. No crash reports
• Approximate location while the app is open (precise only for the Qibla near Makkah, if allowed), or type your town. Coordinates never reach the developer or usage counts
• Town names come from your phone's place service, usually Google. A town you type is looked up online there, or by Open-Meteo

HONEST ABOUT WHAT IT IS

SajdaTime is a helper, not a religious authority. Your phone works these times out from the sun's position using published calculation methods. No mosque, scholar or authority supplies them. One person wrote the app, with help from artificial intelligence, and the app can get things wrong. Where SajdaTime and your mosque disagree, follow your mosque. If a time or a direction ever looks off, or you are unsure, please ask them or someone else qualified to advise you.

Prayer times come from adhan-java by Batoul Apps, a widely used open source library, and are checked against independent timetables before each release. Even so, the app is given free and as it is, with no warranty or promise of accuracy, so where being exact matters, please do not rely on it alone.

FREE, AND STAYING FREE

No paid tier, nothing locked away. SajdaTime is given freely as an ongoing charity for the Ummah.

I ask only one thing in return: please remember me, my family, and my parents in your duas. JazakAllah Kher.
```

### 1.8.2 What's new (16 Dec 2026, a design improvement only; the FULL DESCRIPTION IS NOT TOUCHED and stays the 1.8.0 text below)

**What's new** `143 / 500`. Ali, 16 Dec 2026: the description stays about the app and its features, this release is only the
widget redesign. 1.8.1 is live (Play page "Updated on 2 Dec 2026"), so this line stands alone, no 1.8.0 or 1.8.1 line before it.
The other five languages are in [LISTING-LOCALES.md](LISTING-LOCALES.md).

```
A cleaner Today widget: in a tall widget, a slim band shows the next prayer and its countdown, and the rows no longer spread out into big gaps.
```

### 1.8.1 What's new, AS PUT IN THE PLAY DRAFT 2 Dec 2026 (1.8.1 replaces 1.8.0 in review, so it carries both lines); the 1.8.0 descriptions stay

**What's new** `446 / 500`. Ali, 2 Dec 2026: send 1.8.1 now rather than wait for 1.8.0. Users on 1.7.1 never see 1.8.0's notes,
so the 1.8.0 line comes first, then the Qibla line. The Qibla line was checked against `SteadyAccuracy` on 1 Dec. The other
five languages are in [LISTING-LOCALES.md](LISTING-LOCALES.md).

```
New: optional morning and evening adhkar reminders, after Fajr and after Asr; tap one to open the Tasbeeh. An optional Friday reminder an hour before Jumu'ah or Dhuhr, with Surah Al-Kahf. Today's times as a picture, to share from the Timetable.
Steadier Qibla compass: the calibration message no longer flickers on and off. It still appears straight away near a magnet, and the app never says you are facing the Kaaba while the compass is unsure.
```

### 1.8.0 listing, the current text: submitted with 1.8.1 on 2 Dec 2026, in Google's review

Ali's rule (HANDOVER 5.38): the full description sells the whole app first, every feature named; What's new says what changed.
The 1.7.0 full description was 3994 / 4000, so the three 1.8.0 features (adhkar reminder, Friday reminder with Surah Al-Kahf,
share today's times as a picture) needed room. **Ali chose "Tighten wording" on 26 Nov 2026** (multiple choice): keep every
feature, shorten only wording. Changes against the 1.7.0 text: the Timetable bullet gains the picture (and loses "in one tap"); a new bullet "Optional reminders: morning and evening adhkar, Surah Al-Kahf on Fridays" under Alerts and adhan; the 13 methods line names six well known methods instead of all thirteen (the count stays); the Free paragraph drops "no subscription". To fit their limits, Turkish names five methods (no Karachi), Indonesian names Kemenag/MUIS in place of ISNA and Karachi and also writes "1 atau 2 hari" and "salin papan masjid". Store picture 06 (Timetable) still shows the 1.7.0 header without Share picture: left on purpose, the brief keeps the rest of the listing untouched. What's new describes the picture rather than asking anyone to share it (review, 26 Nov 2026). Checked against the code on the branch: the adhkar
reminder comes after Fajr and after Asr; the Friday one an hour before the user's Jumu'ah time (Sunni with a time typed) or
Dhuhr; the picture is shared from the Timetable. Counts by script (Python len): full description 3991 / 4000,
What's new 244 / 500. The five translations are in `LISTING-LOCALES.md`, mirroring these edits.

What's new:

```
New: optional morning and evening adhkar reminders, after Fajr and after Asr; tap one to open the Tasbeeh. An optional Friday reminder an hour before Jumu'ah or Dhuhr, with Surah Al-Kahf. Today's times as a picture, to share from the Timetable.
```

Full description:

```
SajdaTime gives you prayer times (namaz, salah or salat), adhan alerts, a Qibla compass and a private salah tracker, for Sunni and Shia Muslims, on your phone and Wear OS watch.
In English, Arabic, Urdu, Bengali, Turkish and Indonesian. Worked out on your phone, no signal needed. No ads, no account.

PRAYER TIMES AND QIBLA

• Fajr, Sunrise, Dhuhr, Asr, Maghrib and Isha, time left, and a changing sky
• Optional Duha window (Sunni)
• The Hijri date (Islamic calendar) and the Islamic dates of the year, with Shia dates, shiftable by a day or two
• Qibla direction: a true north compass that says which way to turn and buzzes facing the Kaaba
• Islamic midnight, the last third of the night, and which method made your times
• Timetable for today and the next six days, the month or Ramadan as a PDF, and today's times as a picture to share

ALERTS AND ADHAN

• Each prayer: off, a notification, or an alarm loud enough for Fajr, even with the app closed.
• Adhan (azan) for Sunni and Shia, or any sound on your phone. Hear it first
• A quiet reminder 5 to 30 minutes before a prayer, a silent next prayer notification
• A bell on each prayer turns its alert on or off
• Alert check: what your phone is blocking
• Optional reminders: morning and evening adhkar, Surah Al-Kahf on Fridays

MY PRAYERS

• Private: tick each prayer, see your week as rings and 30 days as a calendar
• It records, never judges. Optional streak, Pause, move it to a new phone
• Fasts to make up: one count that goes down as you make them up
• Tasbeeh counter: 33, 99, 100 or no target

RAMADAN AND EID

• Suhoor (sehri) and iftar times, a countdown, the fast's length, a Ramadan table, and a greeting on Eid al-Fitr and Eid al-Adha
• A suhoor reminder 15 to 60 minutes before suhoor ends, on by default in Ramadan
• Optional reminders the evening before a Sunnah fast: Mondays, Thursdays, White Days, Ashura, Arafah, Shawwal

WIDGETS AND WEAR OS

• Three widgets: next prayer, today's times, five prayers in a row
• Wear OS app, tile and Qibla, with your phone or alone

FOR EVERYONE

• Light and dark themes, large text, screen readers

YOUR SCHOOL, YOUR MOSQUE

• Sunni: Hanafi, Shafi'i, Maliki, Hanbali, each with its Asr rule
• Shia: Jafari / Ithna Ashari, with the correct Maghrib rule
• 13 calculation methods, including Muslim World League, ISNA, Umm al-Qura, Karachi, Diyanet and Jafari
• Your mosque's jama'ah (iqamah) and Jumu'ah times
• Match your mosque: see each time, move a prayer up to 30 minutes or copy its board

YOUR PRIVACY

• Nothing to buy, no accounts, no login
• Optional usage counts, off unless you say yes. No crash reports
• Approximate location, read while the app is open, or type your town instead. Your coordinates never go to the developer or the usage counts
• Your town's name comes from your phone's place service, usually Google. A town you type is looked up online there, or by Open-Meteo

HONEST ABOUT WHAT IT IS

SajdaTime is a helper, not a religious authority. Your phone works these times out from the position of the sun using published calculation methods; they are not supplied by any mosque, scholar or authority. The app was written by one person, with the help of artificial intelligence, and it can get things wrong. Where SajdaTime and your mosque disagree, follow your mosque. If a time or a direction ever looks off, or you are unsure, please ask them or someone else qualified to advise you.

Prayer times are calculated using adhan-java by Batoul Apps, a widely used open-source library, and are checked against independent reference timetables before each release. Even so, the app is given free and as it is, with no warranty and no promise of accuracy, so where being exact matters to you, please do not rely on it alone.

FREE, AND STAYING FREE

No paid tier, nothing locked away. SajdaTime is given freely as an ongoing charity for the Ummah.

I ask only one thing in return: please remember me, my family, and my parents in your duas. JazakAllah Kher.
```

## Category and tags

| Field | Value |
|---|---|
| App or game | App |
| App category | Lifestyle |
| Tags | Clock, alarm & timer · Lifestyle · Maps & navigation |
| Contains ads | **No** |
| In-app purchases | **No** |
| Content rating | Everyone / PEGI 3 (answer the questionnaire honestly, nothing applies) |
| Target audience | 13+ (not directed at children) |

### Three tags, not five, and none of the obvious ones

> **This table used to read `Prayer, Islam, Religion, Compass, Offline`. Not one of those five
> tags exists.** They were written from intuition instead of from the picker. The list is
> closed — Play offers a fixed set, you choose from it, and you cannot type your own.

The full set was enumerated from the dialog: **171 tags, and there is no religion tag and no
religion category.** The nearest thing in the entire list is `Religious text`, which belongs
to Books & reference and would describe a Qur'an app, not this one. Lifestyle is where prayer
apps actually sit, so that part was right by luck rather than by checking.

**Tags are not search keywords.** The dialog says so in its own words: they affect how the app
is grouped, placed and compared against its peers, not what it matches when someone searches.
That is why the reach work went into the short description — the field that *is* indexed — and
why it would be a mistake to treat this table as a second attempt at the same job.

Five slots are allowed and three are used, deliberately. Because a tag decides which apps this
one is measured against, a loose tag does not add a little reach — it drags the app into a peer
group it will compare badly in. The three chosen each describe something the app genuinely is:

| Tag | Why |
|---|---|
| `Clock, alarm & timer` | Times, countdown, notifications and alarm mode — the largest part of what it does |
| `Lifestyle` | Matches the category, which is where prayer apps live |
| `Maps & navigation` | The Qibla compass, which is real navigation and true-north corrected |

**One Console behaviour worth knowing:** the tag dialog's **Apply** button saves immediately to
the server. There is no second confirmation, and the page's own Save button is not involved.
Anything changed in that dialog is live the moment it closes.

---

## Privacy policy URL

```
https://aliimrankhan86.github.io/SajdaTime/privacy.html
```

Live once GitHub Pages is switched on — see `docs/RELEASING.md`, Step 4.

---

## Data safety form answers

Google asks these one at a time.

> **This section was previously wrong and has been corrected.** It used to say answer **No**
> to the collection question. That is a misdeclaration, and misdeclaration is one of the
> most common causes of an app being pulled after it goes live.

**Why it is Yes.** Google's [Data safety
page](https://support.google.com/googleplay/android-developer/answer/10787469) defines the
term narrowly and mechanically:

> "'Collect' means transmitting data from your app off a user's device."

When a user types a city name, that name leaves the device. That is collection by Google's
definition, regardless of the fact that nothing is stored and there is no server of ours for
it to be stored on.

**The good news is that declaring it honestly costs you nothing publicly.** The same page:

> "User data transmitted off device that is processed ephemerally needs to be included in
> your form response, but if it meets the standard below, it will **not** be disclosed in
> your app's Data safety section on Google Play."

So the store listing still shows a clean privacy card — you get there by declaring it, not by
staying silent about it.

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **Yes** |
| Which data type? | **Location → Approximate location** (Google's own definition names "the city a user is in") |
| Collected? | **Yes** |
| Shared? | **No** — Open-Meteo processes the query on our behalf and only because the user typed it, which is Google's "service provider" and "user-initiated action" carve-out. If you are ever unsure, answering Yes is the safe direction. |
| Is this data processed ephemerally? | **No — do not tick this.** See below. |

### Why not to tick "processed ephemerally", even though it is tempting

Ticking it hides the entry from the public privacy card, so it looks like the obvious answer.
But Google's standard is that the data *"is only stored in memory and retained for no longer
than necessary to service the specific request in real-time"* — and Open-Meteo's own
[terms](https://open-meteo.com/en/terms) say:

> "All log files will be deleted after a period of 90 days."

So the request is logged for 90 days at the other end. Our handling is genuinely ephemeral;
the round trip is not. Google has never resolved whose retention the standard refers to, and
guessing in our own favour on an unresolved ambiguity is exactly the shape of thing that gets
an app pulled later.

**The cost of declaring it honestly is small.** The store card gains one line — "Approximate
location · App functionality · Optional" — on an app whose whole pitch is privacy. That is a
fair trade for a declaration nobody can challenge, and the privacy policy explains it in
plain words. Over-declaring is never a violation. Under-declaring is.
| Purpose | **App functionality** for the city lookup. **Analytics** is added for the usage counts (see the table below). Never advertising or personalisation. |
| Is it required, or can users choose? | **Users can choose** — the app works from device location, or from a typed city, or not at all |
| Is all user data encrypted in transit? | **Yes** — HTTPS |
| Can users request deletion? | **No / not applicable** — nothing is retained to delete |
| Crash logs and diagnostics | **None.** No Crashlytics. Leave those boxes unticked. |
| Device or other IDs | **Yes**, for the optional usage counts only. See the table below. |

### Optional usage counts (added 3 Oct 2026, for release 1.3.0)

Every row below was read from Google's own pages on 3 Oct 2026 (Firebase "Data disclosure" and
the Data safety help page, which also says the form can be exported and imported as a CSV). The
declaration must match the app and `docs/privacy.html` exactly.

| Data type | Why it is declared | Collected | Shared | Optional | Purpose |
|---|---|---|---|---|---|
| **Location → Approximate location** | Google derives country and often city from the connection (Google's help page says inferred location "such as via IP address" must be disclosed). Adds **Analytics** to the existing App functionality purpose | Yes | No | Yes | App functionality, **Analytics** |
| **Device or other IDs** | The random Firebase installation ID | Yes | No | Yes | **Analytics** |
| **App activity → App interactions** | Sessions, time open, which main screen, which setup step, permission yes or no, how you found the app (install referrer) | Yes | No | Yes | **Analytics** |

- **Shared: No.** Google says an analytics provider that processes data "solely on your behalf"
  is a service provider, which is collection, not sharing. That holds only while the console
  data sharing settings and Google signals stay off (privacy.html says they are).
- **Optional: Yes.** Google's help says Optional includes the ability to opt in or opt out for all users; counts are opt in everywhere, so every user can opt in or out (checked 4 Oct 2026). The "Send feedback" row opens the user's own email app and collects nothing, so it adds nothing to Data safety.
- **Ephemeral: No.** Not in memory only.
- **Encrypted in transit: Yes.**
- **Users can request deletion: No.** The ID is random and cannot be matched to a person, and
  resetting it destroys the only handle. privacy.html says so plainly. Do not tick "deletable on request".
- The SDK also notes the time of first launch on the device before any choice and sends it only after a Yes. That is the same "App interactions" category and the same Collected / Optional answers; privacy.html says it in "Before you choose". Do not describe the app as recording nothing before consent.
- "App info and performance" is **not** on Google's list for Analytics, so it is not ticked.

Never claim nothing at all touches the network — the privacy policy already says it does, and
the two must agree.

---

## Advertising ID declaration

**Answer: No.** There are no ads. The Firebase Analytics library is present (optional usage
counts) but the advertising ID is not collected (`google_analytics_adid_collection_enabled` is
false) and the three advertising permissions the library adds are removed in the manifest with
`tools:node="remove"`.

Before you answer, confirm nothing pulled the permission in transitively — a Play Services
library can merge `AD_ID` into the manifest without you asking. A mismatch between this
answer and the merged manifest is a Console error. Run this against the **release** build:

```bash
grep -r -E "AD_ID|ADSERVICES" app/build/intermediates/merged_manifests/release 2>/dev/null || echo "clean — answer No"
```

Checked on 3 Oct 2026 against the merged release manifest with the Firebase library added:
no matches. `UsageCountsTest` also fails the build if the three removals disappear from the
manifest source.

---

## The other App content declarations

Work down **Policy → App content** in this order. All of these gate a closed test, not just
production.

| Form | Answer |
|---|---|
| Privacy policy | `https://aliimrankhan86.github.io/SajdaTime/privacy.html` — must be a live web page, not a PDF |
| App access | **All functionality is available without special access** — there is no login |
| Ads | **No** |
| Content ratings | Complete the IARC questionnaire. Unrated apps have been prohibited on Play since July 2026, so this is not optional. |
| Target audience and content | **13+**. Not directed at children — ticking any under-13 bracket pulls you into Families policy and a great deal of extra work. |
| News apps | **No** |
| COVID-19 contact tracing and status | **No** (this section still exists) |
| Data safety | See above |
| Government apps | **No** |
| Financial features | **My app doesn't provide any financial features** |
| Health apps | No health features |
| Advertising ID | **No** — see above |

---

## Assets

**One folder per Play Console upload box, under `upload/`.** Full instructions, including
the capture recipe, are in [`upload/README.md`](upload/README.md).

| Folder | Play field | Files | Size |
|---|---|---|---|
| `upload/app-icon/` | App icon | `icon-512.png` | 512 × 512 |
| `upload/feature-graphic/` | Feature graphic | `feature-graphic-1024.png` | 1024 × 500 |
| `upload/phone/en-GB/` | Phone screenshots, default listing | 8, upload all in filename order | 1080 × 1920 |
| `upload/phone/ar/`, `ur/`, `tr-TR/`, `id-ID/` | Phone screenshots in that language's listing | 4 each (01 to 04), in filename order | 1080 × 1920 |
| `upload/wear-os/` | Wear OS screenshots | `w1-times`, `w2-qibla`, `w3-tile`, `w4-location`, in that order | 454 × 454 |
| `upload/tablet-7in/`, `tablet-10in/`, `chromebook/` | those boxes | **empty on purpose** | — |

The three empty folders are a decision, not an omission: there is no tablet layout yet, and
Play's asterisk on those boxes is satisfied by the phone screenshots (its own error text
says *"at least 2 phone **or** tablet screenshots"*). Each folder carries a README saying so.

### Aspect ratio is the trap

Play accepts phone screenshots at **16:9 or 9:16 and nothing in between** — the Console's
own wording. A modern phone is 20:9, so a native capture off a current device is
automatically rejected.

> **This was previously wrong.** These notes used to say the rule was "the long side may not
> exceed twice the short side". That is a laxer rule than Play actually applies. The
> captures came off a Pixel 7 AVD at 1080 × 2400 and were scaled down onto a 9:16 canvas and
> pillarboxed in brand green. It complied, but it discarded a fifth of the frame and wrapped
> a green surround around an app that never draws one.

They are now captured **natively at 1080 × 1920** on a Pixel 2 profile AVD and copied
through untouched — no scaling, no reframing, no invented pixels.

### What the phone screenshots show (1.6.0 set, taken 25 Oct 2026)

Designed in `STEP-11-DESIGN.md`; the owner chose the set on 25 Oct 2026 ("Yes all recommended options"): My prayers and the
Timetable take the two slots the setup madhab step and Settings had. Captured on the `sajdastore` AVD (1080 × 1920, `-read-only`)
from the 1.6.0 debug build, London seeded by `ScreenSeedDeviceTest` (which also closes the "Does this match your mosque?" notice),
a week of ticks seeded by `TrackerSeedDeviceTest` and Dhuhr ticked by hand, then **the location permission revoked**: the AVD's
own GPS fix is Manchester, and with the permission granted the app moves itself there mid capture (it did on the first try;
the two screens briefly disagreed until it settled). Demo status bar with a full wifi icon. Clocks: 15 Aug 2026 15:00 London for
the light pictures, 18:30 for the widgets (Asr window, so the evening sky and Maghrib next), 22 Feb 2027 15:00 (15 Ramadan 1448)
for the dark ones. `05` was placed by hand on the launcher (widget picker, tap the preview, Add, then the Next widget's right
handle dragged to four columns); the strip shows no town chip at this width, by the owner's choice.

| File | Screen | Why it earns a slot |
|---|---|---|
| `01-times-light.png` | Times, light, day sky, bells, Timetable button, Now and Next | The core screen, with four of the 1.6 changes |
| `02-my-prayers.png` | My prayers: Fajr and Dhuhr ticked, the week, Pause and Last 30 days | The headline 1.6 feature, beside 01 in search |
| `03-qibla.png` | Qibla, "Turn right 58°", facing 61° | Free maths check: from London the Qibla is 119°, and 119 − 61 = 58 |
| `04-ramadan-dark.png` | Times, dark, 15 Ramadan 1448 | Dark theme and the Ramadan card |
| `05-widgets.png` | The five prayer strip above the Next prayer widget at four columns, evening sky | Both 1.6 widget changes |
| `06-timetable.png` | The Timetable sheet, August 2026, today marked, Save as PDF | New in 1.6, and the PDF |
| `07-alerts-and-adhan.png` | Settings, Reminders: "All five · Mixed", Adhan, 15 minutes before, the silent notification on | Seeded by `ScreenSeedDeviceTest#seed_store_alert_settings`, so it is reproducible |
| `08-ramadan-suhoor-reminder.png` | The Suhoor reminder dialog at its defaults, dark | The Ramadan settings |

Arabic, Urdu, Turkish and Indonesian get 01 to 04 in their own language (`raw/phone/<ar|ur|tr-TR|id-ID>/`). Arabic 01 to 03
were taken on Thursday 20 Aug 2026 15:00 instead (retaken 25 Oct, Fable's verdict): Arabic weeks start on Saturday, so on
Saturday 15 Aug the week card in `ar/02` showed only today; on Thursday it is full. The watch pictures are unchanged.

### Colours come from the design system

`tools/build-store-assets.sh` draws the icon and feature graphic from
`ui/theme/Color.kt` values, and the mihrab/minaret paths from `ic_launcher_foreground.xml`,
so the store art cannot drift from the app by hand.

> **It had already drifted.** The icon and both graphics sat on `#14624B`, the primary from
> before the light palette was revised for contrast, so the launcher icon and every store
> graphic were a revision behind the app. `Color.kt` records the same drift on
> `DarkInversePrimary`. Corrected to `#0E6B4F` (`LightPrimary`); the sand mark stays
> `#F0D69A`, which is 4.57:1 on that green and still clears WCAG AA for text.

The feature graphic is now the app's own hero gradient (`LightHeroStart/Middle/End`) with
`LightOnHero` ink, rather than a flat green slab invented for the listing. Worst contrast
pair on it is 4.99:1.

### The feature graphic carries no price words either

Its subtitle used to read `Free · No ads · No accounts · Works offline`. The Console flagged
**only the short description** for the price keyword, and said nothing about the banner —
because it validates form fields and cannot read a PNG. Fixing the flagged field alone would
have left the word in the one asset Play uses when it *does* promote an app.

`No ads` then had to go the same way, once the Console proved the guideline was still firing
with `Free` already removed (see the short description section above). The banner was never
flagged and never could be, so this is the second time the same fix had to be applied twice:
once where a validator could see it, once where nothing could.

It read `Sunni & Shia · No accounts · No tracking` until 3 Oct 2026, when `No tracking` came off
because of the optional usage counts (below). It now reads `Sunni & Shia · No accounts`. `Works offline` went for a different
reason — redundancy: the line directly above it already says "calculated on your phone".

Measured after each regeneration, not assumed. The line length changes where it ends in the
gradient, so the background underneath genuinely changes with the text:

| Check | Result |
|---|---|
| Subtitle `#2C4A3C` against the gradient beneath its full run | **7.01:1** — clears AA text (4.5:1) |
| Line width | Runs x359→774 of 1024, 250px right margin, no wrap |
| App icon background still `LightPrimary` | `#0E6B4F` ✅ |

The four-item version measured 6.90:1 and ended at x≈870; three items end earlier, before the
gradient reaches its warmest stop, which is why the number went up rather than down.

Run `./tools/build-store-assets.sh` to regenerate everything under `upload/`.

### What was verified, and what was not

- Prayer times in the captures were cross-checked between the phone and watch builds and
  agree exactly (Asr 5:28 pm, Maghrib 9:07 pm, Isha 11:28 pm for Greater Manchester).
- The Qibla capture is a free end-to-end check of the compass maths: facing 60°, Qibla 118°,
  and the app says "Turn right 58°".
- **Not verified on real hardware.** Every capture is from an emulator. The watch Qibla page
  in particular shows its bearing-from-north state because the Wear AVD has no
  magnetometer — a real state, but not the best version of that screen.

## 1.7.0 watch note, APPROVED by Ali 6 Nov 2026, translated into the five other store languages in LISTING-LOCALES.md (for the Wear OS release's What's new)

The watch is now in Bengali and marks the prayer that is current, like the phone.
