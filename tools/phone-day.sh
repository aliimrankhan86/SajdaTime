#!/bin/bash
# The near Makkah part of a phone day, on a real phone by cable, in one step (HANDOVER section 11, "Phone day").
#   tools/phone-day.sh <serial>            install the test copy, run the near Makkah checks, clean up
#   tools/phone-day.sh <serial> cleanup    only the clean up
#   CHECKS="<name> <name>" tools/phone-day.sh <serial>    only these checks
# Only the .sideload test copy is installed. The Play copy (com.sajdatime.app) is read before and after and never touched.
# Build first: ./gradlew :app:assembleSideload :app:assembleSideloadAndroidTest -PtestBuildType=sideload
# Exit code 0 only when every check passed and the phone was read back clean.
set -u
cd "$(dirname "$0")/.." || exit 1
ADB="${ADB:-$HOME/Library/Android/sdk/platform-tools/adb}"
S="${1:?the serial from: adb devices}"; MODE="${2:-run}"
PKG=com.sajdatime.app; COPY=$PKG.sideload; TESTS=$COPY.test; MAIN=$COPY/$PKG.MainActivity
APK=app/build/outputs/apk/sideload/app-sideload.apk; TAPK=app/build/outputs/apk/androidTest/sideload/app-sideload-androidTest.apk
KEEP="build/phone-day-$S.txt"; SEED="build/phone-day-$S.needs-set-up"; mkdir -p build
DROP=/sdcard/Download/SajdaTime-test.apk
stop() { echo "STOP: $*"; exit 1; }
a() { "$ADB" -s "$S" "$@" < /dev/null; }
sh_() { a shell "$@" 2>/dev/null | tr -d '\r'; }
here() { [ "$(a get-state 2>/dev/null)" = device ]; }
geo() { sh_ cmd time_zone_detector is_geo_detection_enabled; }
play() { sh_ "pm list packages --show-versioncode" | grep "^package:$PKG "; sh_ "dumpsys package $PKG" | grep -E "firstInstallTime|lastUpdateTime|installerPackageName" | sort -u; }
# An empty answer (the cable pulled) is not a clean phone.
noFakePlace() { local d; d="$(sh_ "dumpsys location" | grep "last location=")"; [ -n "$d" ] && ! grep -qi mock <<< "$d" && here; }
# The installed file is the one just built: a refused install must never let an old copy pass.
same() { [ "$(sh_ "sha256sum \$(pm path $1 | head -1 | cut -d: -f2)" | cut -d' ' -f1)" = "$(shasum -a 256 "$2" | cut -d' ' -f1)" ]; }

case "$S" in emulator-*) ;; *) "$ADB" devices -l | grep "^$S " | grep -q " usb:" || stop "$S is not on a cable. Cable only.";; esac
case "$MODE" in run|cleanup) ;; *) stop "'$MODE' is not known: nothing, or cleanup.";; esac
here || stop "$S is not connected, or USB debugging was not allowed on the phone."

notClean() {
  echo "NOT CLEAN: $1"
  echo "  Do not open the normal SajdaTime on this phone yet. Then run: tools/phone-day.sh $S cleanup"
}
cleanup() {
  local code=$? ok=yes now note=
  trap 'echo; notClean "the clean up was stopped."; exit 130' INT TERM HUP
  echo; echo "== Clean up"
  if ! here; then notClean "the phone is not connected. Plug it in."; exit 1; fi
  a shell am force-stop $COPY
  a shell rm -f $DROP
  for p in gps network fused; do a shell cmd location providers remove-test-provider $p >/dev/null 2>&1; done
  a shell appops set 2000 android:mock_location default
  grep -q "MOCK_LOCATION: allow" <<< "$(sh_ appops get 2000 android:mock_location)" && { ok=no; notClean "the shell may still set fake places."; }
  # A fake place can stay as the passive and fused last location, and the live app reads passive (lesson 216): a real
  # reading has to replace it, and only then may the time zone follow the place again (lesson 218).
  if ! noFakePlace; then
    echo "Waiting for a real position. SajdaTime (test) is open on the phone: tap Qibla in it, near a window."
    echo "Do not open the normal SajdaTime until this says clean."
    a shell am start -n $MAIN >/dev/null 2>&1
    for i in $(seq 1 40); do sleep 5; noFakePlace && break; here || break; done
  fi
  if noFakePlace; then
    echo "ok: no fake place left"
    if [ "$GEO" = false ]; then echo "ok: time zone detection was off before and stays off"
    else
      a shell cmd time_zone_detector set_geo_detection_enabled true
      if [ "$(geo)" = true ]; then echo "ok: time zone detection back on"; else ok=no; notClean "time zone detection did not go back on."; fi
    fi
  else
    ok=no; here && notClean "a fake place is still the last location. Open Qibla in SajdaTime (test), near a window." || notClean "the phone is not connected. Plug it in."
    [ "$GEO" = true ] && echo "  Time zone detection stays off until then."
  fi
  a uninstall $TESTS >/dev/null 2>&1
  now="$(sh_ getprop persist.sys.timezone)"
  if [ "$now" = "$ZONE" ]; then echo "ok: time zone $now, as before"; else ok=no; echo "LOOK NOW: time zone '$now', was '$ZONE'"; fi
  now="$(play)"
  if [ "$now" = "$BEFORE" ]; then echo "ok: the Play copy is exactly as before"
  elif ! here; then ok=no; echo "The Play copy could not be read: the phone is not connected."
  elif ! grep -q "^package:$PKG " <<< "$now" || [ "$(grep firstInstallTime <<< "$now")" != "$(grep firstInstallTime <<< "$BEFORE")" ]; then
    ok=no; echo "LOOK NOW: the Play copy is gone or was installed anew. Stop, and tell Ali."; echo "before: $BEFORE"; echo "after:  $now"
  else
    # An update from Google Play (1.8.3 is in review) is not our doing and must not keep the phone "not clean" for ever.
    note="The Play copy was updated meanwhile, its data kept. Check that Google Play did it, then run the checks again."; echo "before: $BEFORE"; echo "after:  $now"; code=1
  fi
  trap - EXIT
  if [ $ok = yes ]; then rm -f "$KEEP"; echo "CLEAN"; [ -z "$note" ] || echo "$note"; exit $code; fi
  exit 1
}

if [ "$MODE" != cleanup ]; then
  for f in "$APK" "$TAPK"; do [ -f "$f" ] || stop "$f is missing, build it first."; done
  AAPT2="$(ls -d "$HOME"/Library/Android/sdk/build-tools/*/aapt2 | tail -1)"
  [ "$("$AAPT2" dump packagename "$APK")" = "$COPY" ] && [ "$("$AAPT2" dump packagename "$TAPK")" = "$TESTS" ] || stop "these are not the test copy's files."
fi
if [ -f "$KEEP" ]; then
  echo "The last run on this phone did not end clean: what it found at its start is what gets put back."; . "./$KEEP"
else
  BEFORE="$(play)"; GEO="$(geo)"; ZONE="$(sh_ getprop persist.sys.timezone)"
  [ -n "$BEFORE" ] || stop "there is no Play copy to protect on this phone. Ask Ali first."
  case "$GEO" in true|false) ;; *) stop "time zone detection could not be read ('$GEO').";; esac
  [ -n "$ZONE" ] || stop "the time zone could not be read."
  declare -p BEFORE GEO ZONE > "$KEEP"
fi
echo "== $(sh_ getprop ro.product.model), Android $(sh_ getprop ro.build.version.release)"; sh_ "pm list packages --show-versioncode" | grep sajdatime
trap cleanup EXIT; trap 'exit 130' INT TERM HUP
[ "$MODE" = cleanup ] && exit 0

echo "== Install, built $(date -r "$APK" '+%d %b %H:%M')"
sh_ "pm list packages $COPY" | grep -qx "package:$COPY" || touch "$SEED"
same $COPY "$APK" || a install -r "$APK" 2>&1 | tail -1
if ! same $COPY "$APK"; then
  # HyperOS refuses the app over USB, its own installer takes it (30 Dec 2026).
  a push "$APK" $DROP >/dev/null || stop "the file could not be copied to the phone."
  echo "The phone refused it over the cable. On the phone: Files, Downloads, tap SajdaTime-test.apk, Install. Waiting 5 minutes."
  for i in $(seq 1 60); do same $COPY "$APK" && break; here || stop "the phone is not connected any more."; sleep 5; done
  a shell rm -f $DROP
fi
same $COPY "$APK" || stop "the test copy on the phone is not the one just built."
same $TESTS "$TAPK" || a install -r -t "$TAPK" 2>&1 | tail -1
same $TESTS "$TAPK" || stop "the phone refused the test package. On a Redmi: Developer options, Install via USB on, SajdaTime switched off in Denied installation via USB, then tap Install when it asks."
echo "ok: the test copy and its test package are the ones just built"
[ "$(play)" = "$BEFORE" ] || stop "the Play copy changed."
for p in ACCESS_COARSE_LOCATION ACCESS_FINE_LOCATION; do
  a shell pm grant $COPY android.permission.$p || stop "location could not be allowed. On a Redmi: Developer options, USB debugging (Security settings) on."
done
a shell cmd time_zone_detector set_geo_detection_enabled false
[ "$(geo)" = false ] || stop "time zone detection would not switch off, so fake places could move this phone's clock."
a shell input keyevent 224
# A fresh test copy stops at the first run screens, and no check could start (rehearsal, 2 Jan 2027). Only the
# test copy is set, and one that was there already keeps its settings. The mark stays until it worked.
if [ -f "$SEED" ]; then
  sh_ am instrument -w -e class $PKG.ScreenSeedDeviceTest#seed_london_and_skip_the_first_run_screens $TESTS/androidx.test.runner.AndroidJUnitRunner \
    | grep -q "^OK (1 test)" || stop "the test copy could not be set up."
  rm -f "$SEED"
fi

pass=0; n=0
echo "== Near Makkah. Keep the phone awake and unlocked, and do not open the normal SajdaTime. About 15 minutes."
for m in ${CHECKS:-nearMakkahNetworkReadingsAloneSpeakButNeverPoint nearMakkahAfterARideWifiStillAtTheOldHotelNeverPointsItsWay \
         nearMakkahAClosedScreenDoesNotPointFromTheCachedReading nearMakkahANewStartDoesNotPointFromAReadingTakenBeforeIt \
         nearMakkahAReadingFromBeforeTheOpeningIsNotUsed madinahToMakkahShowsNoArrowUntilAFreshReading \
         ajyadSecondOpeningPointsWithinThreeSeconds nothingIsSaidInTheFirstThreeSeconds ajyadClaimsPointSteadilyOrGiveTheNotice \
         ajyadAWobblingClaimWithoutNetworkKeepsTheArrow nearMakkahAMoveEndsTheOldArrowSoonAndAStrayReadingDoesNot}; do
  here || stop "the phone is not connected any more."
  n=$((n+1)); out="$(sh_ am instrument -w -r -e class $PKG.QiblaEverydayDeviceTest#$m -e realPhone true -e everydayField makkah $TESTS/androidx.test.runner.AndroidJUnitRunner)"
  grep "^everyday:" <<< "$out" | sed 's/^everyday:/     /'
  if grep -q "^OK (1 test)" <<< "$out" && grep -q "^INSTRUMENTATION_STATUS_CODE: 0" <<< "$out"; then pass=$((pass+1)); echo "PASS  $m"
  else echo "FAIL  $m: $(grep -A1 "^1) " <<< "$out" | tail -1 | cut -c1-220)"; grep -qE "^INSTRUMENTATION_STATUS_CODE: -[34]" <<< "$out" && echo "      (skipped: nothing was checked)"; fi
done
echo "$pass of $n near Makkah checks passed"
[ "$pass" = "$n" ]
