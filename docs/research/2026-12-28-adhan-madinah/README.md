# Madinah adhan, recorded by Ali (28 Dec 2026)

**Status: draft sounds for Ali to listen to. NOT in the app. Not on any release.**

- **Source:** Ali recorded it himself at Masjid an-Nabawi on his S23 Ultra, 28 Dec 2026 about 19:12 (Isha).
  `source-audio.m4a` is the untouched audio track of his video (AAC, 229 s).
- **Which adhan:** 12 sung lines were found, matching the Sunni adhan without the Fajr line (Fajr has 14). Isha by the time.
- **Recording started late:** the first "Allahu Akbar, Allahu Akbar" is cut off (only its last 7 s exist). In the full version
  line 1 is rebuilt from the same muezzin's complete closing "Allahu Akbar, Allahu Akbar" (line 11), so all four opening
  takbirs are there with the correct words. Ali must approve this or record again.
- **Full** `sajdatime-adhan-madinah-full.ogg`: 89 s. Noise reduced (afftdn with a noise sample from a pause, high pass 90 Hz,
  low pass 9 kHz: pauses about 9 dB quieter, voice unchanged), pauses cut to 0.5 s, then 2.24x faster with pitch and voice
  kept (rubberband). Opus 96 kbps mono, about -12 LUFS (the current built-in adhan is -9).
- **Takbir** `sajdatime-adhan-madinah-takbir.ogg`: 13 s, the first complete "Allahu Akbar, Allahu Akbar", 1.3x.
- **Before it ships (Ali's decisions):** that the sound is good enough on his phone; the rebuilt first line; the permission
  point (the voice is the muezzin's performance; the November email to the muezzin agency is unanswered). Not blocking 1.8.3.
- **To ship:** copy to `app/src/main/res/raw/`, add the choices in Settings (full Madinah adhan, short Allahu Akbar), credit
  in About, `docs/licences/ADHAN.md` entry, six languages.
