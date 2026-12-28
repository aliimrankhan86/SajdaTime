# Madinah adhan, recorded by Ali (28 Dec 2026)

**Status: draft sounds for Ali to listen to. NOT in the app. Not on any release.**

- **Source:** Ali recorded it himself at Masjid an-Nabawi on his S23 Ultra, 28 Dec 2026 about 19:12 (Isha).
  `source-audio.m4a` is the untouched audio track of his video (AAC, 229 s).
- **Which adhan:** 12 sung lines were found, matching the Sunni adhan without the Fajr line (Fajr has 14). Isha by the time.
- **Recording started late:** the first "Allahu Akbar, Allahu Akbar" is cut off (only its last 7 s exist). In the full version
  line 1 is rebuilt from the same muezzin's complete closing "Allahu Akbar, Allahu Akbar" (line 11), so all four opening
  takbirs are there with the correct words. Ali must approve this or record again.
- **Version 2 (28 Dec 2026, after Fable's review; Ali allowed about 1 min 50 for the full adhan):**
  - Left channel only (the phone's two mics were out of phase in the voice band; summing them dulled the voice).
  - Gentler noise cleaning to avoid watery artefacts: high pass 120 Hz, low pass 8 kHz, afftdn nr=10 nf=-40 gs=8 with a noise
    sample from the pause at 7.8 to 11.4 s.
  - Lines joined with 0.5 s of the flattest room tone (from 131.5 s), fade in 0.03 s, fade out 0.35 s, last line 1.2 s.
  - Rubberband 1.8x (the built-in Sunni adhan is 1.75x), pitch and voice kept. Volume: compressor, +16 dB, limiter at -2 dB
    (no loudnorm, it pumped). Opus 64 kbps mono.
  - **Full** `sajdatime-adhan-madinah-full.ogg`: 110.6 s, -10.6 LUFS, peak -1.3 dBFS, fades out cleanly.
  - **Takbir** `sajdatime-adhan-madinah-takbir.ogg`: 9.3 s, the first complete "Allahu Akbar, Allahu Akbar" at 1.8x, -10.5 LUFS.
  - Rebuilt line 1: the real opening was sung lower (about 328 Hz against 448 Hz), so the copy of line 11 has the right words
    and voice but not his actual opening melody. Only a recording that starts before the adhan fixes that.
  - Lines 3 to 10 are matched to the adhan by count and length, not by listening: Ali confirms by ear.
- **Before it ships (Ali's decisions):** that the sound is good enough on his phone; the rebuilt first line; the permission
  point (the voice is the muezzin's performance; the November email to the muezzin agency is unanswered). Not blocking 1.8.3.
- **To ship:** copy to `app/src/main/res/raw/`, add the choices in Settings (full Madinah adhan, short Allahu Akbar), credit
  in About, `docs/licences/ADHAN.md` entry, six languages.
