#!/bin/bash
# Turning and moving the Qibla screen by machine, on an EMULATOR (HANDOVER §11 step 3b; Ali, 24 Dec 2026: testing by hand
# is sometimes accurate, sometimes not). Exact and repeatable: the emulator's virtual sensors and its test location
# providers are driven from here, and what the screen says is read through the accessibility tree, as TalkBack reads it.
#
# Never on a phone: it sets mock locations and fake sensor values. It refuses any serial that is not an emulator.
#
# Needs: the debug app installed and past setup (a saved place), precise location allowed, the app in English.
#   tools/qibla-motion-check.sh [emulator-serial]          (default emulator-5554)
#   TURNS=4 tools/qibla-motion-check.sh                     (fewer turns, for a quick look)
#   PARTS=turn|magnet|move|everyday tools/qibla-motion-check.sh   (one part only; default all four)
#
# `everyday` (Ali, 30 Dec 2026) runs QiblaEverydayDeviceTest, which watches the real app ten times a second (a UI dump
# from here takes 2.5 s): London points at once, the Ajyad hotel's second opening within 3 s, a jump from Madinah to Makkah
# shows no arrow until a fresh reading, nothing said in the first 3 s. It needs the test APK installed
# (`ANDROID_SERIAL=<emulator> ./gradlew :app:installDebug :app:installDebugAndroidTest`, never without the serial: lesson 193); this script sets the field and the permission for each.
#
# Why the gyroscope is turned too, not only the magnet: the emulator's rotation vector is Android's own fusion of the
# gyroscope, accelerometer and magnet. Moving the magnet alone, the fused heading takes 5 to 8 s to follow (measured
# 30 Dec 2026), which would be the emulator's lag, not the app's. A real phone turns all three together; so does this.
# Why the test providers and not `adb emu geo fix`: geo fix cannot set the accuracy, and the Qibla rule is all about it.
set -u
SERIAL="${1:-emulator-5554}"
case "$SERIAL" in emulator-*) ;; *) echo "Refusing $SERIAL: this script is for an emulator only."; exit 2 ;; esac
export SERIAL TURNS="${TURNS:-20}" PARTS="${PARTS:-turn magnet move everyday}"
exec python3 - <<'PY'
import atexit, math, os, re, signal, socket, struct, subprocess, sys, threading, time

SERIAL = os.environ["SERIAL"]; PORT = int(SERIAL.split("-")[1]); TURNS = int(os.environ["TURNS"]); PARTS = os.environ["PARTS"].split()
PKG = "com.sajdatime.app"
results = []

def adb(*a, check=False):
    return subprocess.run(["adb", "-s", SERIAL, *a], capture_output=True, text=True, check=check).stdout

class Console:
    """The emulator console over one socket: about a millisecond a command, so 50 updates a second keep their timing."""
    def __init__(self):
        self.s = socket.create_connection(("127.0.0.1", PORT)); self.f = self.s.makefile("rb")
        self._until_ok()
        token = open(os.path.expanduser("~/.emulator_console_auth_token")).read().strip()
        self.cmd(f"auth {token}")
    def _until_ok(self):
        while True:
            line = self.f.readline().decode(errors="replace").strip()
            if line == "OK" or line.startswith("KO"): return line
    def cmd(self, c):
        self.s.sendall((c + "\n").encode()); r = self._until_ok()
        if r.startswith("KO"): sys.exit(f"console refused '{c}': {r}")

con = Console()

# Earth's field as the phone lying flat sees it, at magnetic heading h (clockwise from magnetic north). World field
# (0, H, V) with V negative (pointing down) in the north; device x = (cos h, -sin h), y = (sin h, cos h).
def field(H, V, h):
    t = math.radians(h); return (-H * math.sin(t), H * math.cos(t), V)
LONDON_FIELD = (19.3, -45.3)   # about 49 uT, dip 67 down (WMM 2025 near London)
MAKKAH_FIELD = (37.3, -21.0)   # about 43 uT, dip 29 down (WMM 2025 near Makkah)

def pose(h, H_V=LONDON_FIELD, extra=(0.0, 0.0, 0.0), gyro_z=0.0):
    x, y, z = field(*H_V, h)
    con.cmd(f"sensor set magnetic-field {x + extra[0]:.4f}:{y + extra[1]:.4f}:{z + extra[2]:.4f}")
    # Both: Android's fusion reads the UNCALIBRATED gyroscope when there is one (seen in dumpsys sensorservice, 30 Dec 2026).
    con.cmd(f"sensor set gyroscope 0:0:{gyro_z:.5f}")
    con.cmd(f"sensor set gyroscope-uncalibrated 0:0:{gyro_z:.5f}")

def dump():
    """The screen's XML, read now. Removed first, so an old dump never passes for the screen; no dump stops the run:
    an empty screen would pass every "no arrow" check (1 Jan 2027, lesson 224)."""
    for _ in range(3):
        xml = adb("shell", "rm -f /sdcard/qmc.xml; uiautomator dump /sdcard/qmc.xml >/dev/null 2>&1; cat /sdcard/qmc.xml 2>/dev/null")
        if f'package="{PKG}"' in xml: return xml   # not the launcher or a crash message: no arrow there either
        time.sleep(0.5)
    sys.exit("could not read the app's screen (asleep, or not in front?): nothing after this was checked")

def screen():
    return [t for t in re.findall(r'(?:text|content-desc)="([^"]*)"', dump()) if t]

LONDON_BEARING = 118.99   # the app's Qibla bearing from London (QiblaDialDeviceTest)

def hand_heading(bearing=LONDON_BEARING):
    """The heading the dial shows, read off the screen's own pixels at this moment (well under a second, unlike a UI
    dump): the dial's centre and radius from its face colour, the hand's angle from its green pixels between a quarter
    and three quarters of the radius (clear of the pivot, the tail and the Kaaba mark). The hand lies at the bearing minus
    the heading, clockwise from straight up (QiblaDialDeviceTest measures the same drawing). Light theme, 1.0 text."""
    raw = subprocess.run(["adb", "-s", SERIAL, "exec-out", "screencap"], capture_output=True).stdout
    w, h, _ = struct.unpack_from("<III", raw, 0); hdr = len(raw) - w * h * 4
    fx = fy = fn = 0; pts = []
    for y in range(300, h - 300, 3):
        row = hdr + y * w * 4
        for x in range(0, w, 3):
            i = row + x * 4; r, g, b = raw[i], raw[i + 1], raw[i + 2]
            if abs(r - 237) <= 4 and abs(g - 239) <= 4 and abs(b - 232) <= 4: fx += x; fy += y; fn += 1
            elif abs(r - 11) <= 12 and abs(g - 90) <= 14 and abs(b - 67) <= 14: pts.append((x, y))
    if fn < 1000: return None
    cx, cy = fx / fn, fy / fn; radius = math.sqrt(fn * 9 / math.pi)
    sx = sy = 0.0; n = 0
    for x, y in pts:
        d = math.hypot(x - cx, y - cy)
        if 0.25 * radius < d < 0.75 * radius: sx += x - cx; sy += y - cy; n += 1
    if n < 20: return None
    angle = math.degrees(math.atan2(sx, -sy))
    return (bearing - angle) % 360

def sensor_heading():
    """The emulator's own fused heading now (Android's rotation vector, last event in dumpsys), lying flat: the
    quaternion's turn about the screen's normal. The app can only be as right as this; the gap between the two is the app's."""
    out = adb("shell", "dumpsys", "sensorservice")
    m = re.search(r"Rotation Vector Sensor: last \d+ events\s*\n\s*\d+ \(ts=[^)]*\) ([-\d.]+), ([-\d.]+), ([-\d.]+), ([-\d.]+)", out)
    if not m: return None
    _, _, z, w = map(float, m.groups())
    return (-2 * math.degrees(math.atan2(z, w))) % 360

def facing(words):
    for w in words:
        m = re.fullmatch(r"Facing (\d+)°", w)
        if m: return int(m.group(1))
    return None

CALIBRATE = "The compass needs calibrating"
def calibrating(words): return any(w.startswith(CALIBRATE) for w in words)
def hand(words): return facing(words) is not None or any(w == "You are now facing the Kaaba" for w in words)
def haram(words): return "You are at or near Masjid al-Haram" in words
def close(words): return "You are close to the Kaaba" in words

def record(name, ok, detail):
    results.append((name, ok)); print(f"{'PASS' if ok else 'FAIL'}  {name}: {detail}", flush=True)

def where(lat, lon, gps, net):
    for p, acc in (("gps", gps), ("network", net)):
        if acc is not None:
            adb("shell", "cmd", "location", "providers", "set-test-provider-location", p, "--location", f"{lat},{lon}", "--accuracy", str(acc))

# Where the phone is: sent once a second all the time, as a GPS would. Without it the screen rightly stops pointing once
# its reading is too old to trust (the first full run, 30 Dec 2026, lost the hand from turn 12 that way; since the everyday
# change a reading ages by QiblaRules.aged instead of a fixed 60 s).
here = [51.5074, -0.1278, 8, 30]
feeding = True   # off while a device test feeds its own readings
def feeder():
    while True:
        if feeding: where(*here)
        time.sleep(1)
threading.Thread(target=feeder, daemon=True).start()

def open_qibla():
    adb("shell", "am", "force-stop", PKG); time.sleep(1)
    adb("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity"); time.sleep(4)
    xml = dump()
    m = re.search(r'text="Qibla"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', xml)
    if not m: sys.exit("no Qibla tab on screen")
    x1, y1, x2, y2 = map(int, m.groups()); adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))

# ---- setup: providers on, the phone flat, London, a healthy compass -----------------------------------------------------
# Leave the emulator as found, on its own GPS, however this ends (30 Dec 2026; also when it stops early, 1 Jan 2027): a fake
# reading left near Makkah with nothing feeding it is rightly refused once the app restarts, and the device suite's sensor
# test then had no position at all.
def put_back():
    global feeding
    feeding = False; time.sleep(1.5)
    for p in ("gps", "network", "fused"):   # fused: a device test adds it, and cannot clean up if it is killed
        adb("shell", "cmd", "location", "providers", "remove-test-provider", p)
atexit.register(put_back)
signal.signal(signal.SIGTERM, lambda *_: sys.exit(143))  # stopped from outside: still put the fake places back
adb("shell", "appops", "set", "2000", "android:mock_location", "allow")
for p in ("gps", "network"):
    adb("shell", "cmd", "location", "providers", "add-test-provider", p)
    adb("shell", "cmd", "location", "providers", "set-test-provider-enabled", p, "true")
# Approximate too: Android never holds precise without it, and the app asks for approximate (a fresh emulator once
# failed here with precise alone, 30 Dec 2026).
adb("shell", "pm", "grant", PKG, "android.permission.ACCESS_COARSE_LOCATION")
adb("shell", "pm", "grant", PKG, "android.permission.ACCESS_FINE_LOCATION")
adb("shell", "cmd", "locale", "set-app-locales", PKG, "--locales", "en")
adb("shell", "cmd", "uimode", "night", "no"); adb("shell", "settings", "put", "system", "font_scale", "1.0")
con.cmd("sensor set acceleration 0:0:9.81")
heading = 0.0
pose(heading)
time.sleep(2)
open_qibla()

# ---- turning ------------------------------------------------------------------------------------------------------------
if "turn" in PARTS:
    time.sleep(25)                            # the fix, and the fusion settling on the first pose
    words = screen(); base = facing(words)
    if base is None or calibrating(words):
        record("turn: baseline", False, f"no settled heading at the start: {words[:6]}")
    else:
        decl = round(base - heading)            # Android's declination here, as the app applies it (about +1 in London)
        record("turn: baseline", True, f"facing {base}° at magnetic 0°, so declination about {decl:+d}°")
        stops = [1.0, 2.0, 3.0]; false_notices = 0; late = 0; worst = 0; lag = 0; worst_app = 0
        for i in range(TURNS):
            fast = i % 2 == 1; step = 90.0 if i % 4 < 2 else -90.0
            seconds = 0.3 if fast else 2.0; ticks = max(2, int(seconds * 50)); rate = math.radians(step) / seconds
            start = heading; t0 = time.time()
            for k in range(1, ticks + 1):
                pose(start + step * k / ticks, gyro_z=-rate)   # clockwise is a negative turn about the screen's normal
                while time.time() < t0 + k / 50: time.sleep(0.001)
            heading = (start + step) % 360; pose(heading)
            stop = stops[i % 3]; stopped = time.time()
            while time.time() < stopped + 1.0: time.sleep(0.005)   # "settles within about 1 s"
            fused = sensor_heading()                                   # read just before the picture, within ~0.3 s
            shown = hand_heading(); at = time.time() - stopped        # the screenshot is taken in the first ~0.3 s of this
            words = screen()
            want = (heading + decl) % 360
            gap = None if shown is None else abs((shown - want + 180) % 360 - 180)
            if calibrating(words): false_notices += 1
            app_gap = None if shown is None or fused is None else abs((shown - (fused + decl) % 360 + 180) % 360 - 180)
            if gap is None or gap > 2: late += 1
            if app_gap is None or app_gap > 1.5: lag += 1
            worst = max(worst, gap if gap is not None else 999)
            worst_app = max(worst_app, app_gap if app_gap is not None else 999)
            print(f"      turn {i + 1:2d}: {'fast' if fast else 'slow'} {step:+.0f}° to {heading:5.1f}°: at 1.0 s the hand shows "
                  f"{'none' if shown is None else f'{shown:5.1f}°'} (want {want:5.1f}°, {'?' if gap is None else f'{gap:.1f}'}° off; "
                  f"the emulator's own fused heading {'?' if fused is None else f'{(fused + decl) % 360:5.1f}°'}, app {'?' if app_gap is None else f'{app_gap:.1f}'}° from it), "
                  f"words then: facing {facing(words)}°{'  CALIBRATING' if calibrating(words) else ''}", flush=True)
            rest = stop - (time.time() - stopped)
            if rest > 0: time.sleep(rest)
        record("turn: no calibrating notice on a healthy field", false_notices == 0, f"{false_notices} of {TURNS} stops showed it")
        record("turn: the hand agrees with the emulator's own fused heading 1.0 s after each stop (within 1.5°)", lag == 0,
               f"{TURNS - lag} of {TURNS}, worst {worst_app:.1f}° apart")
        # Information, not a pass mark: the emulator's fusion itself can trail a 0.3 s turn by a degree or two, which no app can fix.
        print(f"INFO  turn: against the true heading at 1.0 s: {TURNS - late} of {TURNS} within 2°, worst {worst:.1f}° off", flush=True)

# ---- a magnet nearby ----------------------------------------------------------------------------------------------------
def wait_for(cond, seconds, every=1.5):
    t0 = time.time()
    while time.time() - t0 < seconds:
        w = screen()
        if cond(w): return time.time() - t0, w
        time.sleep(every)
    return None, screen()

if "magnet" in PARTS:
    pose(heading); time.sleep(6)
    # A magnet beside the phone: 50 uT added straight up, so the field's dip flips and its strength falls (the strength
    # and dip checks), while the horizontal part, and so the heading, is unchanged.
    pose(heading, extra=(0.0, 0.0, 50.0))
    took, w = wait_for(calibrating, 15)
    record("magnet: the notice appears", took is not None, f"after {took:.1f} s" if took is not None else f"not within 15 s: {w[:5]}")
    pose(heading)
    took, w = wait_for(lambda w: not calibrating(w) and hand(w), 20)
    record("magnet: the notice clears once the field is healthy", took is not None,
           f"after {took:.1f} s" if took is not None else f"still there after 20 s: {w[:5]}")
    # A field tilted the wrong way at its normal strength (the dip check alone): 20° down instead of 67.
    total = math.hypot(*LONDON_FIELD); tilted = (total * math.cos(math.radians(20)), -total * math.sin(math.radians(20)))
    pose(heading, H_V=tilted)
    took, w = wait_for(calibrating, 15)
    record("magnet: a tilted field at normal strength raises the notice", took is not None,
           f"after {took:.1f} s" if took is not None else f"not within 15 s: {w[:5]}")
    pose(heading)
    took, w = wait_for(lambda w: not calibrating(w) and hand(w), 20)
    record("magnet: and it clears again", took is not None, f"after {took:.1f} s" if took is not None else f"still there: {w[:5]}")

# ---- moving -------------------------------------------------------------------------------------------------------------
KAABA = (21.4225, 39.826167)
def bearing_to_kaaba(lat, lon):
    p1, p2 = math.radians(lat), math.radians(KAABA[0]); dl = math.radians(KAABA[1] - lon)
    return math.degrees(math.atan2(math.sin(dl) * math.cos(p2), math.cos(p1) * math.sin(p2) - math.sin(p1) * math.cos(p2) * math.cos(dl))) % 360

def arrow_bearing(words):
    """The bearing an arrow on screen points to: the heading it says plus its turn, the bearing itself when the turn rounds
    to nothing ("N° from north"), or None when there is no arrow. "You are now facing the Kaaba" gives the heading, which
    may be up to 4° (QiblaEngine's release) from the arrow: see ARROW_SLACK."""
    f = facing(words)
    if f is None: return None
    if "You are now facing the Kaaba" in words: return f
    for w in words:
        m = re.fullmatch(r"Turn (left|right) (\d+)°", w)
        if m: return (f + (int(m.group(2)) if m.group(1) == "right" else -int(m.group(2)))) % 360
        m = re.fullmatch(r"(\d+)° from north", w)
        if m: return int(m.group(1)) % 360
    return None

def arrow_slack(words):
    """How far an arrow may be from the true bearing and still be right: 5° by the rule, plus 4° when only "facing" says it."""
    return 9 if "You are now facing the Kaaba" in words else 5

wrong_arrows = []
here_bearing = [0.0]

def km(a, b):
    p1, p2 = math.radians(a[0]), math.radians(b[0]); dl = math.radians(b[1] - a[1]); dp = p2 - p1
    h = math.sin(dp / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(dl / 2) ** 2
    return 6371.0088 * 2 * math.asin(math.sqrt(h))

if "move" in PARTS:
    # Each step: where the phone is, GPS and network accuracy in metres, what the screen must come to, the field there.
    # The fix is retaken every 20 s while the screen is open, so each step allows 45 s.
    M = MAKKAH_FIELD; L = LONDON_FIELD
    walk = [
        ("London, good GPS",                       (51.5074, -0.1278), 8, 30,     "hand",   L),
        ("Jeddah, 70 km, good GPS",                (21.5433, 39.1728), 8, 30,     "hand",   M),
        # Rough: 2000 m, Android's own approximate blur. "Close" needs distance + 2 x accuracy within 25 km.
        ("30 km north, rough position only",       (21.6925, 39.8262), 2000, 2000, "nohand_notclose", M),
        ("Arafat, 18 km, rough position only",     (21.3549, 39.9841), 2000, 2000, "close",  M),
        ("Arafat, good GPS",                       (21.3549, 39.9841), 8, 30,     "hand",   M),
        ("Aziziyah, 6 km, good GPS",               (21.4100, 39.8840), 8, 30,     "hand",   M),
        ("Ajyad hotel, 970 m, good GPS",           (21.4155, 39.8320), 8, 30,     "hand",   M),
        ("Clock Towers, 350 m, walking in",        (21.4194, 39.8265), 8, 30,     "haram",  M),
        ("Inside the Haram",                       (21.4228, 39.8262), 8, 30,     "haram",  M),
        # Indoors straight after the Haram: a poor reading never inherits a hand (no passing fix to keep).
        ("Back to Ajyad, indoors, poor GPS",       (21.4155, 39.8320), 150, 300,  "nohand", M),
        ("Ajyad, by the window, good GPS",         (21.4155, 39.8320), 8, 30,     "hand",   M),
        ("A jump of 6 km to Aziziyah, good GPS",   (21.4100, 39.8840), 8, 30,     "hand",   M),
        ("Home to London",                         (51.5074, -0.1278), 8, 30,     "hand",   L),
    ]
    want = {
        # An arrow counts only when it points the true way from here (within 5°), not an old arrow from the last place.
        "hand": lambda w: arrow_bearing(w) is not None and abs((arrow_bearing(w) - here_bearing[0] + 180) % 360 - 180) <= arrow_slack(w),
        "nohand": lambda w: not hand(w),
        "nohand_notclose": lambda w: not hand(w) and not close(w) and not haram(w),
        "close": lambda w: not hand(w) and close(w),
        "haram": lambda w: not hand(w) and haram(w),
    }
    region = "L"
    for name, (lat, lon), gps, net, expect, HV in walk:
        here[:] = [lat, lon, gps, net]
        pose(heading, H_V=HV)
        if (HV is M) != (region == "M"):
            # A new country: opened afresh on arrival, as a traveller would, so the saved place (and with it the magnetic
            # model the compass checks against) is where the phone now is.
            region = "M" if HV is M else "L"; time.sleep(3); open_qibla()
        # The fix is retaken every 20 s, and a search that finds nothing good enough runs up to 30 s, so up to 75 s.
        t0 = time.time(); ok = False; w = []
        true_bearing = bearing_to_kaaba(lat, lon); here_bearing[0] = true_bearing
        while time.time() - t0 < 75:
            time.sleep(3); w = screen()
            # What the screen shows meanwhile, every poll (Ali, 30 Dec 2026: what does it show in the seconds after a jump?).
            # An arrow's bearing is "Facing" plus the turn; more than 5° from the true bearing here is a wrong arrow.
            seen = arrow_bearing(w)
            if seen is not None:
                off = abs((seen - true_bearing + 180) % 360 - 180)
                wrong = off > arrow_slack(w)
                if wrong: wrong_arrows.append(f"{name} +{time.time() - t0:.0f}s: arrow {seen}°, true {true_bearing:.0f}°")
                what = f"arrow to {seen}° (true here {true_bearing:.0f}°, {off:.0f}° off{', WRONG' if wrong else ''})"
            else:
                what = "no arrow: " + next((x for x in w if x.startswith(("You are", "Finding", "Getting", "Your position", "Could not", "The compass", "SajdaTime is not"))), "nothing said")[:70]
            print(f"      +{time.time() - t0:3.0f}s {what}", flush=True)
            if want[expect](w): ok = True; break
        took = time.time() - t0
        shown = "hand" if hand(w) else "haram notice" if haram(w) else "close notice" if close(w) else "no hand"
        record(f"move: {name} ({km((lat, lon), KAABA):.1f} km from the Kaaba)", ok,
               f"{expect} after {took:.0f} s" if ok else f"wanted {expect}, screen shows {shown}: {[x for x in w if len(x) > 3][:4]}")
        # Hold a hand-free state a little longer: it must not flicker back on from a single reading.
        if ok and expect != "hand":
            flicker = False
            for _ in range(4):
                time.sleep(2.5)
                if hand(screen()): flicker = True
            record(f"move: {name}, stays without a hand for 10 s more", not flicker, "a hand appeared" if flicker else "steady")

    # A new process near Makkah (final review, 30 Dec 2026): after the app is swiped away or killed, Android still holds the
    # last GPS fix from before, perhaps from before a taxi ride. 3 km out: the app first points (so the compass and screen
    # are ready), then with no new readings it is closed and started afresh; it must not point until a fresh reading comes.
    south3 = (KAABA[0] - 3_000 / 111_320, KAABA[1])
    here[:] = [south3[0], south3[1], 10, 30]; here_bearing[0] = bearing_to_kaaba(*south3)
    pose(heading, H_V=M); time.sleep(3); open_qibla()
    t0 = time.time(); ready = False
    while time.time() - t0 < 75 and not ready: time.sleep(3); ready = want["hand"](screen())
    feeding = False; time.sleep(1.5)
    open_qibla()   # force-stops the app first: a new process
    t0 = time.time(); early = []
    while time.time() - t0 < 10:
        time.sleep(1)
        if hand(screen()): early.append(f"+{time.time() - t0:.0f}s")
    feeding = True
    t0 = time.time(); back = False
    while time.time() - t0 < 45 and not back: time.sleep(2); back = want["hand"](screen())
    record("move: a new process 3 km out does not point from the phone's cached fix", ready and not early and back,
           f"pointed first: {ready}; arrow before a fresh reading: {early or 'none'}; arrow after one: {back}")
    here[:] = [51.5074, -0.1278, 8, 30]; pose(heading, H_V=L)

# ---- everyday use: the device test watches, this sets what only the computer can -----------------------------------------
if "everyday" in PARTS:
    feeding = False
    TEST = "com.sajdatime.app.QiblaEverydayDeviceTest"
    # (test, the field there, precise location allowed). London is approximate only, as the app asks far from Makkah.
    for method, HV, precise in [
        ("londonPointsAtOnce", LONDON_FIELD, False),
        ("ajyadSecondOpeningPointsWithinThreeSeconds", MAKKAH_FIELD, True),
        ("madinahToMakkahShowsNoArrowUntilAFreshReading", MAKKAH_FIELD, True),   # Madinah's field is within the checks too
        ("nothingIsSaidInTheFirstThreeSeconds", MAKKAH_FIELD, True),
        ("theScreenKeepsAnsweringWhileTheReadingIsRenewed", MAKKAH_FIELD, True),
        ("aWifiReadingAloneDoesNotLeanOnTheLastTrustedOne", MAKKAH_FIELD, True),
        ("nearMakkahNetworkReadingsAloneSpeakButNeverPoint", MAKKAH_FIELD, True),
        ("nearMakkahAfterARideWifiStillAtTheOldHotelNeverPointsItsWay", MAKKAH_FIELD, True),
        ("nearMakkahAClosedScreenDoesNotPointFromTheCachedReading", MAKKAH_FIELD, True),
        ("nearMakkahANewStartDoesNotPointFromAReadingTakenBeforeIt", MAKKAH_FIELD, True),
        ("nearMakkahAReadingFromBeforeTheOpeningIsNotUsed", MAKKAH_FIELD, True),
        ("ajyadClaimsPointSteadilyOrGiveTheNotice", MAKKAH_FIELD, True),
        ("ajyadAWobblingClaimWithoutNetworkKeepsTheArrow", MAKKAH_FIELD, True),
        ("ajyadReadingsAtUnevenTimesKeepTheArrow", MAKKAH_FIELD, True),
        ("nearMakkahTheFirstReadingFromElsewhereEndsTheOldArrow", MAKKAH_FIELD, True),
        ("ajyadAFirstVisitWithLateReadingsStillGetsItsArrow", MAKKAH_FIELD, True),
        ("inACarNearMakkahTheArrowStaysAndIsRight", MAKKAH_FIELD, True),
        ("theGpsIsListenedToOnlyWhileTheQiblaIsOpenNearMakkah", MAKKAH_FIELD, True),
    ]:
        adb("shell", "am", "force-stop", PKG)
        adb("shell", "pm", "grant", PKG, "android.permission.ACCESS_COARSE_LOCATION")
        adb("shell", "pm", "grant" if precise else "revoke", PKG, "android.permission.ACCESS_FINE_LOCATION")
        pose(heading, H_V=HV); time.sleep(2)
        out = adb("shell", "am", "instrument", "-w", "-r", "-e", "class", f"{TEST}#{method}",
                  "-e", "everydayField", "london" if HV is LONDON_FIELD else "makkah",
                  f"{PKG}.test/androidx.test.runner.AndroidJUnitRunner")
        for line in out.splitlines():
            if line.startswith("everyday:"): print("      " + line[len("everyday: "):], flush=True)
        failed = re.search(r"(?s)There (?:was|were) \d+ failures?:\n1\) \w+\(.*?\)\n(.*?)\n", out)
        # "OK (1 test)" is also what a skipped test prints; only code 0 is a pass (1 Jan 2027).
        ran = "OK (1 test)" in out and re.search(r"(?m)^INSTRUMENTATION_STATUS_CODE: 0\s*$", out) is not None
        skipped = re.search(r"(?m)^INSTRUMENTATION_STATUS_CODE: -[34]\s*$", out) is not None
        record(f"everyday: {method}", ran,
               "passed" if ran else "SKIPPED, so nothing was checked" if skipped else (failed.group(1) if failed else out.strip()[-300:]))
    adb("shell", "pm", "grant", PKG, "android.permission.ACCESS_FINE_LOCATION")
    feeding = True

if "move" in PARTS:
    # Polls are about 5 s apart (3 s pause, 2.5 s UI dump): an arrow wrong for less than that can be missed.
    record("move: no arrow more than 5° from the true bearing at any poll", not wrong_arrows,
           "none" if not wrong_arrows else "; ".join(wrong_arrows[:6]))

passed = sum(1 for _, ok in results if ok)
print(f"\n{passed} of {len(results)} checks passed")
sys.exit(0 if passed == len(results) else 1)
PY
