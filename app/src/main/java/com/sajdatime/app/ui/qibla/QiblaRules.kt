package com.sajdatime.app.ui.qibla

import com.sajdatime.app.data.QiblaFix
import com.sajdatime.app.ui.QiblaFixStatus
import com.sajdatime.core.Coordinates
import com.sajdatime.core.QiblaGuidance

/**
 * The Qibla screen's safety decisions as plain functions, so the JVM tests can prove them without a device
 * (QiblaRulesTest, 20 Dec 2026: Ali asked for evidence, not claims). The screen and the view model call these and
 * nothing else decides whether the hand is shown.
 */
internal object QiblaRules {

    /**
     * Why the screen is not pointing yet, apart from the position's verdict, or null if nothing blocks it. [searchFailed]: a
     * search since the screen opened ended with nothing usable, also when an old reading was still in memory (review,
     * 30 Dec 2026: an aged reading kept the status HAVE, so "could not read" was never said).
     */
    fun blocker(hasFix: Boolean, useSaved: Boolean, status: QiblaFixStatus, searchFailed: Boolean = false): Blocker? = when {
        hasFix || useSaved -> null
        status == QiblaFixStatus.FAILED || status == QiblaFixStatus.NOT_ALLOWED || searchFailed -> Blocker.UNAVAILABLE
        else -> Blocker.FINDING
    }

    /**
     * The reading the screen judges, aged, or null when it counts as no reading (review, 30 Dec 2026): over [SHOWN_MAX_MS]
     * old, or stopped only by its age. An old reading is not a rough position, so it must never ask for precise location
     * or say "not good enough" (it did, in London, for a reading 10 minutes old): it counts as none, so the screen says it
     * is finding the position while a search runs, and that it could not read it after. A rough reading is kept, so that
     * is said about it: since 31 Dec 2026 "rough" means one that could not hold its lead ([leadMs]) when it was taken.
     */
    fun usable(fix: QiblaFix?, nowElapsedMs: Long): QiblaFix? {
        if (fix == null || nowElapsedMs - fix.atElapsedMs >= SHOWN_MAX_MS) return null
        fun verdictOf(f: QiblaFix) = QiblaGuidance.verdict(f.coordinates, f.accuracyM, f.precise, f.precise)
        // Steady or not at all (Ali, 31 Dec 2026: "a steady arrow or the notice, never a flash"): until [leadMs] after the
        // screen took it, a reading is judged as it will be then, so one that would not hold that long never points, and one
        // that does points for at least that long. The search stops on, and renews by, the same rule ([holds]).
        val aged = aged(fix, maxOf(nowElapsedMs, fix.heldFromMs + leadMs(fix)))
        // "Fresh": what it could promise when it was taken. A reading good enough then that only its age has stopped counts
        // as none; one that never could hold the lead is a rough reading, and the screen says so.
        val fresh = verdictOf(aged(fix, fix.atElapsedMs + leadMs(fix)))
        val pointed = fresh == QiblaGuidance.Verdict.SHOW || fresh == QiblaGuidance.Verdict.AT_HARAM
        return if (pointed && verdictOf(aged) != fresh) null else aged
    }

    /**
     * True when [fix] will still point (or still place the person at the Haram) [leadMs] from [nowElapsedMs]: the search
     * stops on such a reading and the screen renews one that no longer does (SajdaViewModel), the same rule [usable] shows by.
     */
    fun holds(fix: QiblaFix, nowElapsedMs: Long): Boolean =
        aged(fix, nowElapsedMs + leadMs(fix)).let {
            QiblaGuidance.verdict(it.coordinates, it.accuracyM, fix.precise, fix.precise)
        }.let { it == QiblaGuidance.Verdict.SHOW || it == QiblaGuidance.Verdict.AT_HARAM }

    /**
     * Near Makkah, [raw] (a GPS reading as Android gave it) as the one that keeps the arrow [showing] draws, or null when it
     * may not (2 Jan 2027). Before, every renewal had to promise its whole lead again, from when the screen took it: at the
     * Ajyad hotel an 18 m claim has a quarter of a second to spare on that, so a reading delivered a little late was refused
     * each time, the one in hand ran out, and the arrow went off and on. The lead is the price of starting an arrow. To keep one, a reading must be newer,
     * agree with the one showing (by its bare claim), have been able to start an arrow itself when it was taken (so "about 18 m
     * points, anything rougher gets the notice" still stands), count no worse now than the one showing, so the arrow never
     * ends earlier for it, and be within the 5° line at its age now. It takes over the arrow's start. Never starts an arrow.
     */
    fun carried(raw: QiblaFix, showing: QiblaFix, nowElapsedMs: Long): QiblaFix? {
        fun shows(f: QiblaFix) = usable(f, nowElapsedMs)?.let {
            QiblaGuidance.verdict(it.coordinates, it.accuracyM, f.precise, f.precise)
        } == QiblaGuidance.Verdict.SHOW
        if (raw.atElapsedMs <= showing.atElapsedMs || !approximateCannotPoint(raw.coordinates) || !agree(showing, raw)) return null
        val new = judged(raw, "gps", showing).copy(heldFromMs = showing.heldFromMs)
        return new.takeIf {
            shows(showing) && holds(new, new.atElapsedMs) &&
                aged(new, nowElapsedMs).accuracyM <= aged(showing, nowElapsedMs).accuracyM && shows(new)
        }
    }

    /**
     * Whether the Qibla screen listens to the GPS all the time it is open (2 Jan 2027): near Makkah only, by the [last] reading
     * of this visit, kept after a move was seen so that driving out of the ring ends it; the [saved] place only before any
     * reading. Not at the Haram, where no reading will ever point.
     */
    fun listensOn(last: QiblaFix?, saved: Coordinates?, atHaram: Boolean): Boolean =
        !atHaram && (last?.coordinates ?: saved)?.let(::approximateCannotPoint) == true

    /**
     * Whether the phone has moved, while an arrow shows near Makkah and the GPS is listened to (2 Jan 2027). One reading alone that
     * disagrees can be a reflection off a tower, and dropping the arrow for it also let it start the next one, from the wrong
     * place. So it takes a second in a row; but never long: with no answer to the first within [DOUBT_MS], or when the GPS had been
     * silent for over [GAP_MS] before it (a tunnel, a street between towers), the first one is enough, as it was before. And two
     * within [AGAIN_MS] that agree with each other are enough though one from the old place came between: a true reading and a
     * reflection by turns held the old arrow for as long as they lasted (Fable's review). They must agree, or two unrelated
     * reflections would count.
     */
    class MoveWatch {
        private var doubt: QiblaFix? = null
        private var doubtAtMs = 0L
        private var agreedAtMs = 0L
        private var earlier: QiblaFix? = null

        /** One pass: [reading] is the GPS reading that came, if any. The reading that proves the move from [showing], or null. */
        fun moved(showing: QiblaFix, reading: QiblaFix?, nowElapsedMs: Long): QiblaFix? {
            val first = doubt
            if (reading != null && reading.atElapsedMs > showing.atElapsedMs) {
                if (!movedAway(showing, reading)) {
                    // A rough reading fits both places, so it is no answer to a doubt: among towers it would cancel each good
                    // one that says "moved", and the old arrow stayed (second review).
                    if (first == null || !agree(lone(first), lone(reading))) {
                        doubt = null
                        agreedAtMs = reading.atElapsedMs
                        return null
                    }
                    return first.takeIf { nowElapsedMs - doubtAtMs >= DOUBT_MS }?.also { doubt = null }
                }
                val silentBefore = reading.atElapsedMs - maxOf(agreedAtMs, showing.atElapsedMs) > GAP_MS
                val thereAgain = earlier?.let { reading.atElapsedMs - it.atElapsedMs <= AGAIN_MS && agree(lone(it), lone(reading)) } == true
                if (first != null || silentBefore || thereAgain) {
                    doubt = null
                    earlier = null
                    return reading
                }
                earlier = reading
                doubt = reading
                doubtAtMs = nowElapsedMs
                return null
            }
            return first?.takeIf { nowElapsedMs - doubtAtMs >= DOUBT_MS }?.also { doubt = null }
        }
    }

    const val DOUBT_MS = 1_500L
    const val GAP_MS = 2_000L
    const val AGAIN_MS = 5_000L

    /**
     * How long ahead a reading is judged. Near Makkah ([approximateCannotPoint]) [LEAD_NEAR_MS] (Ali, 31 Dec 2026): ageing at
     * walking pace, 8 s added 16 m, so at the Ajyad hotel a steady arrow needed a GPS claim of about 13 m where 21 m pointed
     * for a moment; at 3 s about 18 m points steadily and anything rougher gets the notice. A GPS reading comes every second
     * there, so 3 s still leaves time to renew. Elsewhere [LEAD_MS], where 16 m is nothing against the 5° line.
     */
    fun leadMs(fix: QiblaFix): Long = if (approximateCannotPoint(fix.coordinates)) LEAD_NEAR_MS else LEAD_MS

    const val LEAD_MS = 8_000L
    const val LEAD_NEAR_MS = 3_000L

    /** Beyond this a reading is not judged at all; well before it, its age has already stopped it pointing. */
    const val SHOWN_MAX_MS = 30L * 60 * 1000

    /**
     * Near Makkah: an approximate reading here could not point the way (within about 45 km of the Kaaba), so the GPS is
     * started at once with the ordinary reading (review, 30 Dec 2026). Elsewhere it waits for the ordinary one to fall short.
     */
    fun approximateCannotPoint(at: Coordinates): Boolean =
        QiblaGuidance.verdict(at, APPROXIMATE_M, false, false) != QiblaGuidance.Verdict.SHOW

    /** Android's own approximate location blur, about 2 km. */
    const val APPROXIMATE_M = 2_000.0

    /**
     * Everyday use (Ali, 30 Dec 2026: "they just want to know where the Qibla is", no waiting, messages only when it is
     * really hard; design by Fable the same day). A reading is not thrown away when the screen closes or the app goes to
     * the background. Instead it is judged as it ages: its error grows by [WALK_MPS] a second for the first [WALK_S]
     * (someone walking round a hotel or a mosque) and by [TRAVEL_MPS] a second after that (an airliner, so a train from
     * Madinah or a flight to Jeddah can never leave an old reading trusted). Then the same [QiblaGuidance] verdict as any
     * fresh reading. In London (5 degrees is about 150 km) a reading under about 10 minutes old points at once; near the
     * Haram (5 degrees is tens of metres) a 20 m reading lasts about 10 seconds, so there a fresh one is always taken.
     */
    fun aged(fix: QiblaFix, nowElapsedMs: Long): QiblaFix {
        val ageS = (nowElapsedMs - fix.atElapsedMs).coerceAtLeast(0L) / 1000.0
        val extra = WALK_MPS * minOf(ageS, WALK_S) + TRAVEL_MPS * maxOf(0.0, ageS - WALK_S)
        return fix.copy(accuracyM = fix.accuracyM + extra)
    }

    const val WALK_MPS = 2.0
    const val WALK_S = 60.0
    const val TRAVEL_MPS = 250.0

    /** The anchor is forgotten after this, whatever else happens (Fable, 30 Dec 2026). */
    const val ANCHOR_MAX_MS = 12L * 60 * 60 * 1000

    /**
     * A new reading checked against the [anchor], the last reading that pointed the way in this app session (kept in
     * memory only, never saved). Agreeing with it, a precise looking reading keeps its claim at the larger of the two
     * errors, as two agreeing GPS readings do in [Settler]; a hotel guest's second and later openings then point on the
     * first GPS reading instead of a full settle. Otherwise it is counted as a [lone] reading. GPS readings only
     * (LocationRepository.qiblaFix): a network one can come from a Wi-Fi scan taken at the anchor's own spot.
     */
    fun confirm(fix: QiblaFix, anchor: QiblaFix?): QiblaFix =
        if (anchor != null && fix.accuracyM < LONE_LIMIT_M && agree(anchor, fix)) {
            // The anchor is already a judged reading: double only the new one, never the anchor again. And never worse than
            // the new reading counted alone (final review, 30 Dec 2026): a rough anchor must not pin a good reading down.
            anchored(fix, anchor)
        } else {
            lone(fix)
        }

    /** A reading confirmed by the [anchor]: the larger of the two counts, but never worse than the reading alone ([lone]). */
    fun anchored(fix: QiblaFix, anchor: QiblaFix): QiblaFix =
        fix.copy(accuracyM = minOf(lone(fix).accuracyM, maxOf(amongTowers(fix).accuracyM, anchor.accuracyM)))

    /**
     * Within [TOWERS_M] of the Kaaba a confirmed reading keeps the doubled count too (review of fab53b0, 30 Dec 2026): among
     * the towers two agreeing readings, or one agreeing with the anchor, can share the same reflection, so the bare claim
     * is never restored there. Further out a confirmed reading keeps its claim, as before.
     */
    fun amongTowers(fix: QiblaFix): QiblaFix =
        if (com.sajdatime.core.QiblaEngine.distanceToKaabaKm(fix.coordinates) * 1000 <= TOWERS_M) lone(fix) else fix

    const val TOWERS_M = 5_000.0

    /**
     * Without precise location Android blurs the position to about 2 km, whatever accuracy figure it reports, so a reading
     * is never counted as better than that (review of fab53b0, 30 Dec 2026).
     */
    fun honest(fix: QiblaFix): QiblaFix =
        if (!fix.precise && fix.accuracyM < APPROXIMATE_M) fix.copy(accuracyM = APPROXIMATE_M) else fix

    /**
     * What the screen keeps when it closes or the app goes to the background: near Makkah nothing (review of fab53b0, 30 Dec
     * 2026: a taxi across Makkah can outrun the ageing while the screen is closed and nothing is read); elsewhere the
     * reading, judged by its age next time. The anchor is kept either way.
     */
    fun keptOnClose(fix: QiblaFix?): QiblaFix? = fix?.takeUnless { approximateCannotPoint(it.coordinates) }

    /**
     * While it is finding, "Use saved place" is offered after the quiet time only when the saved place is over
     * [SAVED_OFFER_KM] from the Kaaba (Ali, 30 Dec 2026), and the notice names it: there an unknown accuracy still points
     * within 5°, and a person who is not there can see the name is wrong. And only when the saved place was set in this app
     * session from a reading under [SAVED_FRESH_MS] old ([readAtElapsedMs], the reading's own time, which can be another
     * app's from before this session; null for a searched city or a place set in an earlier session; Ali, 31 Dec 2026): an
     * older place may be a city the person has since left. Otherwise it is offered only after the search fails.
     */
    fun offersSavedPlace(saved: Coordinates?, readAtElapsedMs: Long?, nowElapsedMs: Long): Boolean =
        saved != null && readAtElapsedMs != null && nowElapsedMs - readAtElapsedMs < SAVED_FRESH_MS &&
            com.sajdatime.core.QiblaEngine.distanceToKaabaKm(saved) > SAVED_OFFER_KM

    const val SAVED_OFFER_KM = 240.0
    const val SAVED_FRESH_MS = 30L * 60 * 1000

    /**
     * While a search is still running and nothing points yet, the screen stays quiet for [QUIET_MS] and then says only that
     * it is finding the position (Ali, 30 Dec 2026). A reading that is merely not good enough yet counts as finding too:
     * "not good enough" is said only once the search has ended. The screen passes [searching] as false during the quiet
     * retries after a failed search, so that search's message stays instead of flickering back (30 Dec 2026).
     */
    fun finding(blocker: Blocker?, verdict: QiblaGuidance.Verdict, searching: Boolean): Boolean =
        blocker == Blocker.FINDING || (searching && verdict == QiblaGuidance.Verdict.IMPROVE_FIX)

    const val QUIET_MS = 3_000L

    /** True when the hand, written bearing, distance, "facing" text and buzz must all be withheld. */
    fun withheld(blocker: Blocker?, verdict: QiblaGuidance.Verdict): Boolean =
        blocker != null || verdict != QiblaGuidance.Verdict.SHOW

    /**
     * The fix the screen keeps after a reading (review round 4, 24 Dec 2026). Both must be younger than [maxAgeMs] by their
     * own time. A new reading that [shows] wins. A new one that does not show the hand does not replace an old one that did,
     * if the two agree (each inside the other's error): the phone has not moved, only the accuracy figure wobbled, so the
     * hand stays instead of flickering off and on every 20 seconds at the 5 degree line. If they disagree, the person may
     * have moved: the new one wins, and the hand goes until it is good enough again.
     */
    fun keptFix(new: QiblaFix?, old: QiblaFix?, nowElapsedMs: Long, maxAgeMs: Long, shows: (QiblaFix) -> Boolean = { false }): QiblaFix? {
        val youngOld = old?.takeIf { nowElapsedMs - it.atElapsedMs < maxAgeMs }
        val youngNew = new?.takeIf { nowElapsedMs - it.atElapsedMs < maxAgeMs } ?: return youngOld
        if (shows(youngNew)) return youngNew
        if (youngOld != null && shows(youngOld) && agree(youngOld, youngNew)) return youngOld
        return youngNew
    }

    /**
     * The phone has moved beyond the reading in hand (30 Dec 2026): with the Qibla screen open in a car or on the train, the
     * ageing ([aged], walking pace for a minute) fell behind and an instant jump left the old arrow up to 59° wrong. Only a
     * NEWER reading counts (a cached copy of the one in hand proves nothing), the held one is aged to that reading's own
     * time, and the new one is judged as the search judges a lone reading ([lone]), so one optimistic tower reading does
     * not drop a confirmed fix.
     */
    fun movedAway(held: QiblaFix, check: QiblaFix): Boolean =
        check.atElapsedMs > held.atElapsedMs && !agree(aged(held, check.atElapsedMs), lone(check))

    /**
     * After a move was seen, a reading that still describes the old place: it agrees with the reading the phone moved away
     * [from] but not with the one that showed the move ([to]). A network reading stamped after the move can come from a Wi-Fi
     * scan taken before it (Android throttles scans), and would point the old arrow again (review, 30 Dec 2026). Applied for
     * [BACK_AT_OLD_MS] after the move only, so a phone that really goes back is not refused for long. Near Makkah, since
     * 1.9.0, a reading counted at 2 km ([notGps]) agrees with both places for a move under about 2 km, so it is not
     * refused here; it cannot point either.
     */
    fun backAtOld(from: QiblaFix, to: QiblaFix, reading: QiblaFix): Boolean =
        reading.atElapsedMs - to.atElapsedMs < BACK_AT_OLD_MS && agree(from, reading) && !agree(to, reading)

    const val BACK_AT_OLD_MS = 120_000L

    /**
     * Where the screen keeps checking for movement. Beyond this the ageing outruns any ground vehicle within a minute and a
     * few km move the arrow under 1°, so far away nothing more is read (review, 30 Dec 2026).
     */
    fun checksMovement(at: Coordinates): Boolean =
        com.sajdatime.core.QiblaEngine.distanceToKaabaKm(at) * 1000 <= MOVE_CHECK_RADIUS_M

    const val MOVE_CHECK_RADIUS_M = 300_000.0

    /** Two readings agree when each lies inside the other's error: their distance is at most the sum of their accuracies. */
    fun agree(a: QiblaFix, b: QiblaFix): Boolean = metresBetween(a.coordinates, b.coordinates) <= a.accuracyM + b.accuracyM

    /**
     * A lone reading's claim is counted at [LONE_FACTOR] times its stated error when it claims under [LONE_LIMIT_M]
     * (review round 4): among Makkah's towers a single GPS or Wi-Fi reading can claim 38 m while being 120 m out. Two
     * agreeing readings ([Settler]) are needed to keep the claimed figure. Approximate readings (Android's own 2 km blur)
     * are already conservative and are left alone, so nothing changes far from Makkah.
     */
    fun lone(fix: QiblaFix): QiblaFix =
        if (fix.accuracyM < LONE_LIMIT_M) fix.copy(accuracyM = fix.accuracyM * LONE_FACTOR) else fix

    /**
     * Any reading that is not the GPS's own (network, fused, or a source Android does not name): counted as a [lone] one and,
     * near Makkah ([approximateCannotPoint]), never better than Android's 2 km blur. So there it speaks ("getting a more
     * exact position") but never points, never says "at the Haram" and never ends the search before the GPS (Ali, 31 Dec
     * 2026, for 1.9.0). Why: Android throttles Wi-Fi scans, so a reading stamped now can be computed from a scan taken
     * before a taxi ride; in 1.8.3 that could point the old hotel's arrow, about 90° out, for 20 to 60 s indoors. Cost,
     * accepted by Ali: Wi-Fi alone indoors gives no arrow there. Do not soften it with a better claim or an agreement:
     * neither says when the scan was taken. Not covered, known: the place is the reading's own, so an old scan that says
     * Jeddah, outside the ring, can still point for someone now in Makkah. And an old scan over about 2 km from a held GPS
     * reading still takes its arrow away until the GPS answers ([keptFix]): no arrow is the safe side.
     */
    fun notGps(fix: QiblaFix): QiblaFix = lone(fix).let {
        if (it.accuracyM < APPROXIMATE_M && approximateCannotPoint(it.coordinates)) it.copy(accuracyM = APPROXIMATE_M) else it
    }

    /** How a reading counts, by the [provider] Android names: only "gps" may lean on the [anchor] or point near Makkah. */
    fun judged(fix: QiblaFix, provider: String?, anchor: QiblaFix?): QiblaFix =
        if (provider == "gps") confirm(fix, anchor) else notGps(fix) // "gps" is LocationManager.GPS_PROVIDER

    /** After the waits, the reading to use: one that [passes] first (never discard a good one), else the most accurate. */
    fun pick(candidates: List<QiblaFix>, passes: (QiblaFix) -> Boolean): QiblaFix? =
        candidates.firstOrNull(passes) ?: candidates.minByOrNull { it.accuracyM }

    /**
     * Collects GPS readings while the phone settles (Ali, 24 Dec 2026: "as precise as possible ... near the Kaaba"). A first
     * GPS reading is often 30 to 50 m out and improves over 10 to 20 s. Stops only when TWO readings in a row pass and agree
     * with each other (review round 4: the best claim out of 20 is not a 99% bound, a confirmed one is far safer); the
     * confirmed fix carries the larger of the two errors. Without confirmation, [result] is the most accurate reading counted
     * as a [lone] one. No averaging: errors among tall buildings are not independent.
     */
    class Settler(private val passes: (QiblaFix) -> Boolean, private val anchor: QiblaFix? = null) {
        private var lastPassing: QiblaFix? = null
        private var best: QiblaFix? = null
        var confirmed: QiblaFix? = null
            private set

        /** Adds a reading; true when two passing readings in a row agree and listening can stop. */
        fun offer(fix: QiblaFix): Boolean {
            val current = best
            if (current == null || fix.accuracyM < current.accuracyM) best = fix
            // Among the towers a reading is judged at its doubled count even once confirmed ([amongTowers]).
            if (!passes(amongTowers(fix))) {
                lastPassing = null
                return false
            }
            // One reading that agrees with the last trusted one is as good as two agreeing with each other (30 Dec 2026), and it
            // stops the listening only if what it confirms still passes (final review, 30 Dec 2026).
            if (anchor != null && agree(anchor, fix)) {
                val anchoredFix = anchored(fix, anchor)
                if (passes(anchoredFix)) {
                    confirmed = anchoredFix
                    return true
                }
            }
            val previous = lastPassing
            if (previous != null && agree(previous, fix)) {
                confirmed = amongTowers(fix.copy(accuracyM = maxOf(fix.accuracyM, previous.accuracyM)))
                return true
            }
            lastPassing = fix
            return false
        }

        fun result(): QiblaFix? = confirmed ?: best?.let(::lone)
    }

    private fun metresBetween(a: Coordinates, b: Coordinates): Double {
        val p1 = Math.toRadians(a.latitude)
        val p2 = Math.toRadians(b.latitude)
        val dp = p2 - p1
        val dl = Math.toRadians(b.longitude - a.longitude)
        val h = kotlin.math.sin(dp / 2).let { it * it } + kotlin.math.cos(p1) * kotlin.math.cos(p2) * kotlin.math.sin(dl / 2).let { it * it }
        return 2 * 6_371_008.8 * kotlin.math.asin(kotlin.math.sqrt(h))
    }

    const val LONE_FACTOR = 2.0
    const val LONE_LIMIT_M = 500.0

    /**
     * True when a fresh fix places the person within [NEAR_KAABA_M] of the Kaaba even at the far edge of its error, so the
     * screen may say "You are close to the Kaaba" (Ali, 24 Dec 2026: a message that tells people why there is no arrow).
     * Judged only from a fresh fix, never from a saved place, which may be from another city.
     */
    fun nearKaaba(fix: QiblaFix?): Boolean =
        fix != null &&
            com.sajdatime.core.QiblaEngine.distanceToKaabaKm(fix.coordinates) * 1000 +
            com.sajdatime.core.QiblaGuidance.CONFIDENCE_FACTOR * fix.accuracyM <= NEAR_KAABA_M

    /** Covers Mina, Muzdalifah and Arafat; beyond it "close" and "if you can see it" would not be true (review, 24 Dec). */
    const val NEAR_KAABA_M = 25_000.0

    /** The saved position once precise location is allowed: rounded to a [gridDegrees] grid, about 2 km at 0.02. */
    fun approximate(at: Coordinates, gridDegrees: Double = 0.02): Coordinates =
        Coordinates(Math.round(at.latitude / gridDegrees) * gridDegrees, Math.round(at.longitude / gridDegrees) * gridDegrees)
}
