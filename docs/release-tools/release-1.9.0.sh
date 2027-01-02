#!/bin/bash
# SajdaTime 1.9.0 (near Makkah only a GPS reading points; the watch update): run the full gate, build both bundles, check
# both signed bundles. Built from main (the default; SAJDA_BRANCH overrides). Copied from release-1.8.3.sh on 1 Jan 2027
# (git history keeps that one). Run a copy from outside the repo: it switches to main, and bash reads a script while it
# runs. It never prints or opens the signing key: Gradle signs from the sajdatime.* values in ~/.gradle/gradle.properties.
#
# DO NOT SUBMIT 1.9.0 BEFORE 1.8.3 IS LIVE: it would replace 1.8.3 in review. If Google rejects 1.8.3, its fix takes
# versionCode 17 and 1.9.0 becomes 18 (here: PHONE_VC). Ali presses Merge and Submit.
#
# What changed from 1.8.3, and why:
# - Phone 17 / 1.9.0, and the WATCH IS RELEASED TOO: 1004 / 1.9.0. Both bundles are for upload (the watch on its own track).
# - No new permission on either. The size limit is 1.8.3 as uploaded plus 300 KB.
# - No emulator step: the emulator runs are recorded in HANDOVER §11 before the merge.
#
# Results land in build/release-1.9.0/ (summary.txt first), both signed bundles in ~/Developer/SajdaTime/SajdaTime-1.9.0/
# (gitignored). Nothing here submits anything to Google Play.
set -o pipefail
PHONE_VC=17; WATCH_VC=1004; VN=1.9.0
MAIN_REPO="$HOME/Developer/SajdaTime"
BRANCH="${SAJDA_BRANCH:-main}"
REPO="$(git -C "$MAIN_REPO" worktree list --porcelain 2>/dev/null \
  | awk -v b="refs/heads/$BRANCH" '/^worktree /{w=substr($0,10)} $0=="branch "b{print w; exit}')"
[ -n "$REPO" ] || REPO="$MAIN_REPO"
OUT="$REPO/build/release-1.9.0"
DEST="$MAIN_REPO/SajdaTime-1.9.0"
PKG="com.sajdatime.app"
mkdir -p "$OUT"
# The bundles of an earlier run go first of all: wherever this run stops, nothing old is left looking ready for upload.
mkdir -p "$DEST"
rm -f "$OUT/finished" "$OUT"/*.png "$OUT"/*.xml "$OUT"/test-*.txt "$OUT"/*.aab "$DEST"/*.aab "$DEST/sha256.txt"
rm -rf "$OUT"/renders-*
SUM="$OUT/summary.txt"
: > "$SUM"
exec > >(tee "$OUT/log.txt") 2>&1

step()   { echo; echo "===== $1 ====="; }
result() { echo "$1: $2" | tee -a "$SUM"; }

cd "$REPO" || { echo "Cannot find $REPO"; exit 1; }
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
SDK="$(sed -n 's/^sdk.dir=//p' local.properties)"
export ANDROID_HOME="$SDK"
ADB="$SDK/platform-tools/adb"
EMU="$SDK/emulator/emulator"
AAPT2="$(ls -d "$SDK"/build-tools/*/aapt2 2>/dev/null | tail -1)"
START_BRANCH="$(git rev-parse --abbrev-ref HEAD)"
echo "Started $(date). Working in $REPO, on $START_BRANCH. JDK $JAVA_HOME. SDK $SDK."

# First of all: is this the tree that was merged? After Ali's Merge on GitHub the copy on this Mac is behind, and the old code
# would be built and signed (Fable review, 1 Jan 2027). Brought forward when that is a plain step forward, otherwise stop.
stop() {
  result "$1" "FAIL ($2)"
  [ "$(git rev-parse --abbrev-ref HEAD)" = "$START_BRANCH" ] || git switch -q "$START_BRANCH"
  touch "$OUT/finished"; exit 1
}
step "1. The branch, brought up to date with GitHub"
DIRTY="$(git status --porcelain --untracked-files=all | cut -c4- | tr '\n' ' ')"
if [ "$START_BRANCH" != "$BRANCH" ]; then
  [ -z "$DIRTY" ] || stop checkout "uncommitted changes, nothing was touched: $DIRTY"
  git switch "$BRANCH" || stop checkout "could not switch to $BRANCH"
  result checkout PASS
fi
git fetch origin "$BRANCH" || stop up-to-date "could not reach GitHub, so this may be old code; nothing was built"
git merge-base --is-ancestor FETCH_HEAD HEAD || git merge --ff-only FETCH_HEAD \
  || stop up-to-date "this copy of $BRANCH is behind GitHub and could not be brought forward; nothing was built"
# Ahead is wrong too: the push below would put those commits on main without Ali's Merge.
if [ "$BRANCH" = main ] && [ "$(git rev-parse HEAD)" != "$(git rev-parse FETCH_HEAD)" ]; then
  stop up-to-date "main on this Mac has commits GitHub does not; nothing was pushed or built"
fi
result up-to-date "PASS ($(git rev-parse --short HEAD) has everything GitHub has)"

step "2. Push, and what is being built"
if git push -u origin "$BRANCH"; then result push PASS; else result push FAIL; fi
# Built from the working tree. A clean tree with push PASS means the bundles are exactly the pushed commit.
if [ -z "$DIRTY" ]; then result tree "PASS ($(git rev-parse --short HEAD), nothing uncommitted)"
else result tree "CHECK ($(git rev-parse --short HEAD) plus uncommitted changes, so the bundles are not a pushed commit: $DIRTY)"; fi

step "3. Full release gate: clean, unit tests, lint, both bundles"
# --no-build-cache so every test really runs: with the cache on, clean can still restore test results.
GATE=fail
if ./gradlew --no-build-cache clean test :app:bundleRelease :wear:bundleRelease && ./gradlew lint; then
  # No apostrophe anywhere in this heredoc, not even in a comment: bash 3.2 cannot parse it inside $( ).
  COUNTS="$(python3 - <<'EOF'
import glob, xml.etree.ElementTree as ET
t = {}
for f in glob.glob('*/build/test-results/test*UnitTest/TEST-*.xml'):
    r = ET.parse(f).getroot(); m = f.split('/')[0]; a = t.setdefault(m, [0, 0])
    a[0] += int(r.get('tests')); a[1] += int(r.get('failures')) + int(r.get('errors'))
print(', '.join(f'{m} {a[0]} tests {a[1]} failed' for m, a in sorted(t.items())))
EOF
)"
  LINT="$(for f in */build/reports/lint-results-debug.xml; do printf '%s %s errors, ' "${f%%/*}" "$(grep -cE 'severity="(Error|Fatal)"' "$f")"; done)"
  # Gate counts at 25 Oct 2026 (core 238 tests, 1 of them skipped; app 335 since DesignTokensTest added 12; wear 27). Update with the code.
  # 12 Nov 2026: app 354, core 266 (tasbeeh, Timetable list, Qibla geometry added), wear 27.
  # 24 Nov 2026 (1.7.1): app 367 (WidgetStateTest gained the Today rows test), core 276, wear 27.
  # 26 Nov 2026 (1.8.0): app 385 (adhkar, Friday and picture tests), core 276, wear 27.
  # 1 Dec 2026 (1.8.1): app 386 (field strength hysteresis), core 295 (SteadyAccuracyTest, judged over a window), wear 27.
  # 16 Dec 2026 (1.8.2): the same counts; the widget change added no unit test.
  # 31 Dec 2026 (1.8.3, 84d2b63): app 435, core 321 (1 skipped), wear 28.
  # 1 Jan 2027 (1.9.0): app 442 (near Makkah only the GPS points, and its edge), core 331 (1 skipped; DateLineTest added 10), wear 30 (CompassWaitingTest).
  EXPECTED_COUNTS="app 442 tests 0 failed, core 331 tests 0 failed, wear 30 tests 0 failed"
  if [ "$COUNTS" = "$EXPECTED_COUNTS" ]; then result gate "PASS ($COUNTS; lint: ${LINT%, })"
  else result gate "CHECK (counts are $COUNTS, expected $EXPECTED_COUNTS; lint: ${LINT%, })"; fi
  GATE=pass
else result gate FAIL; fi

step "4. bundletool"
BT="$OUT/bundletool.jar"
# 1.18.3, the copy every release since 1.4.0 used. Checked before it runs, wherever it came from.
BT_SHA=a099cfa1543f55593bc2ed16a70a7c67fe54b1747bb7301f37fdfd6d91028e29
bt_ok() { [ -f "$BT" ] && [ "$(shasum -a 256 "$BT" | cut -d' ' -f1)" = "$BT_SHA" ]; }
bt_ok || cp "$MAIN_REPO/build/release-1.8.3/bundletool.jar" "$BT" 2>/dev/null
bt_ok || curl -fsSL -o "$BT" https://github.com/google/bundletool/releases/download/1.18.3/bundletool-all-1.18.3.jar
bt_ok || stop bundletool "not the known 1.18.3 file, so it was not run; the bundles were not checked"
if java -jar "$BT" version; then result bundletool PASS; else stop bundletool "did not run"; fi

step "5. Signed bundles: signature, version, languages, permissions, size"
check_bundle() {  # label, aab, expected versionCode, expected versionName, copy (yes/no)
  local label="$1" aab="$2" want_vc="$3" want_vn="$4" copy="$5" verify signer vc vn bad=""
  # A bundle from an earlier run, or one whose lint failed, must never look ready for upload.
  if [ "$GATE" != pass ]; then result "$label" "FAIL (not checked or copied, because the gate above failed)"; return 1; fi
  verify=""; [ -f "$aab" ] && verify="$("$JAVA_HOME/bin/jarsigner" -verify -verbose -certs "$aab" 2>&1)"
  # Not `echo | grep -q`: under pipefail grep -q quits at the match, echo gets SIGPIPE on jarsigner's
  # long output and a good bundle reads as unsigned (independent review, 18 Oct 2026: 8 to 100 of 300 runs).
  if ! grep -q "jar verified" <<< "$verify"; then
    result "$label" "FAIL (no signed bundle: are the sajdatime.* values in ~/.gradle/gradle.properties?)"
    return 1
  fi
  signer="$(echo "$verify" | grep -o 'CN=[^,]*' | head -1)"
  vc="$(java -jar "$BT" dump manifest --bundle="$aab" --xpath /manifest/@android:versionCode 2>/dev/null)"
  vn="$(java -jar "$BT" dump manifest --bundle="$aab" --xpath /manifest/@android:versionName 2>/dev/null)"
  # Everything checked before anything is copied or called PASS.
  case "$signer" in ""|*"Android Debug"*) bad="signed by '$signer', not the release key; ";; esac
  [ "$vc" = "$want_vc" ] || bad="${bad}versionCode '$vc', expected $want_vc; "
  [ "$vn" = "$want_vn" ] || bad="${bad}versionName '$vn', expected $want_vn; "
  if [ -n "$bad" ]; then result "$label" "FAIL (not copied, do not upload: ${bad%; })"; return 1; fi
  if [ "$copy" = yes ]; then cp "$aab" "$DEST/" || { result "$label" "FAIL (could not copy to $DEST)"; return 1; }; fi
  cp "$aab" "$OUT/"
  result "$label" "PASS (signed by $signer, versionCode $vc, versionName $vn, $(wc -c < "$aab" | tr -d ' ') bytes, $([ "$copy" = yes ] && echo "copied to SajdaTime-1.9.0" || echo "gate check only, not for upload"))"
}
# A bundle that fails a later check must not stay where it looks ready for upload.
withdraw() { rm -f "$DEST/$(basename "$1")"; result "$2" "REMOVED from SajdaTime-1.9.0 (a check above failed: do not upload)"; }
AAB="app/build/outputs/bundle/release/app-release.aab"
WAAB="wear/build/outputs/bundle/release/wear-release.aab"
if check_bundle bundle "$AAB" "$PHONE_VC" "$VN" yes; then
  FAILS_BEFORE="$(grep -c FAIL "$SUM")"
  # What Google Play would install on an English-only Galaxy S23 Ultra, from this exact file.
  echo '{"supportedAbis":["arm64-v8a"],"supportedLocales":["en-GB"],"screenDensity":480,"sdkVersion":35}' > "$OUT/s23-en.json"
  rm -rf "$OUT/s23-en" && mkdir -p "$OUT/s23-en"
  # Bundletool uses its default debug signer for this local split inspection.
  if java -jar "$BT" build-apks --bundle="$AAB" --output="$OUT/s23-en.apks" --device-spec="$OUT/s23-en.json" --overwrite \
     && unzip -q -o "$OUT/s23-en.apks" -d "$OUT/s23-en"; then
    LANGS="$(for a in "$OUT"/s23-en/splits/*.apk; do "$AAPT2" dump resources "$a" 2>/dev/null; done \
      | awk '/string\/app_language_tag$/{f=1;next} f&&/resource 0x/{f=0} f' | grep -o '([a-z]*)' | sort -u | tr -d '\n')"
    case "$LANGS" in *"(ar)"*"(bn)"*"(in)"*"(tr)"*"(ur)"*) result play-languages "PASS (English-only phone gets $LANGS)";;
                     *) result play-languages "FAIL (English-only phone gets only $LANGS)";; esac
  else
    result play-languages "FAIL (bundletool could not build the APK set)"
  fi
  # Nothing slipped in. The twelve of 1.7.0 (it added VIBRATE); 1.7.1 to 1.8.2 add none; 1.8.3 adds ACCESS_FINE_LOCATION; 1.9.0 adds none.
  PERMS="$(java -jar "$BT" dump manifest --bundle="$AAB" 2>/dev/null | grep -o 'uses-permission[^>]*name="[^"]*"' | sed 's/.*name="//;s/"//' | sort | tr '\n' ' ')"
  EXPECTED_PERMS="android.permission.ACCESS_COARSE_LOCATION android.permission.ACCESS_FINE_LOCATION android.permission.ACCESS_NETWORK_STATE android.permission.ACCESS_NOTIFICATION_POLICY android.permission.FOREGROUND_SERVICE android.permission.INTERNET android.permission.POST_NOTIFICATIONS android.permission.RECEIVE_BOOT_COMPLETED android.permission.SCHEDULE_EXACT_ALARM android.permission.VIBRATE android.permission.WAKE_LOCK com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE com.sajdatime.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION "
  if [ "$PERMS" = "$EXPECTED_PERMS" ]; then result permissions "PASS (the eleven of 1.5.0, VIBRATE, and ACCESS_FINE_LOCATION from 1.8.3, none new)"; else result permissions "FAIL (the permission list changed: $PERMS)"; fi
  # 1.8.3 as uploaded: 10,011,765 bytes. 1.9.0 adds no asset, so the limit is that plus 300 KB.
  SIZE="$(wc -c < "$AAB" | tr -d ' ')"
  if [ "$SIZE" -le 10311765 ]; then result bundle-size "PASS ($SIZE bytes, 1.8.3 was 10011765)"
  else result bundle-size "FAIL ($SIZE bytes, more than 300 KB over 1.8.3, 10011765)"; fi
  [ "$(grep -c FAIL "$SUM")" = "$FAILS_BEFORE" ] || withdraw "$AAB" bundle-copy
fi
if check_bundle watch-bundle "$WAAB" "$WATCH_VC" "$VN" yes; then
  FAILS_BEFORE="$(grep -c FAIL "$SUM")"
  # The watch asks for three permissions, unchanged by 1.9.0.
  WPERMS="$(java -jar "$BT" dump manifest --bundle="$WAAB" 2>/dev/null | grep -o 'uses-permission[^>]*name="[^"]*"' | sed 's/.*name="//;s/"//' | sort | tr '\n' ' ')"
  if [ "$WPERMS" = "android.permission.ACCESS_COARSE_LOCATION android.permission.WAKE_LOCK com.sajdatime.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION " ]
  then result watch-permissions "PASS (the same three)"; else result watch-permissions "FAIL (the permission list changed: $WPERMS)"; fi
  [ "$(grep -c FAIL "$SUM")" = "$FAILS_BEFORE" ] || withdraw "$WAAB" watch-bundle-copy
fi
ls "$DEST"/*.aab >/dev/null 2>&1 && ( cd "$DEST" && shasum -a 256 *.aab | tee sha256.txt )

step "6. Back to where it started"
if [ "$START_BRANCH" != "$BRANCH" ]; then
  git switch "$START_BRANCH" && result restore "PASS (repo back on $START_BRANCH)" || result restore FAIL
else
  result restore "PASS (never switched: $REPO stays on $BRANCH)"
fi

echo; echo "===== SUMMARY ====="; cat "$SUM"
echo "Finished $(date). Claude can read the results now."
touch "$OUT/finished"
! grep -qE "FAIL|CHECK" "$SUM"  # the exit code: 1 when anything failed or needs a look
