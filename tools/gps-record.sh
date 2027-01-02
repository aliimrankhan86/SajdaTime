#!/bin/bash
# Records how a real phone's GPS speaks, with the sideload test copy's recorder screen (HANDOVER section 11, 2 Jan 2027).
#   tools/gps-record.sh <serial> start [fast]  opens the recorder, a new recording; fast: every reading the GPS has, not one a second
#   tools/gps-record.sh <serial> save <name>   fetches it, also after a walk without the cable, and closes the recorder
# No position in it: times, claimed accuracy, speed, metres from the first reading. Saved in ~/Developer/sajda-gps (outside the repo, never in git); delete it once they are replayed.
# Only the .sideload test copy is opened or closed; nothing is installed.
set -u
STEP=false # true: each line also holds the metres from the reading before. Ali has not answered yet, so off
cd "$(dirname "$0")/.." || exit 1
ADB="${ADB:-$HOME/Library/Android/sdk/platform-tools/adb}"; S="${1:?serial}"; COPY=com.sajdatime.app.sideload; mkdir -p build
KEEP="build/gps-$S.id"
a() { "$ADB" -s "$S" "$@" < /dev/null; }
stop() { echo "STOP: $*"; exit 1; }
open() { local o; o="$(a shell am start -n $COPY/com.sajdatime.app.GpsRecorderActivity "$@" 2>&1)"; grep -qiE "error|exception" <<< "$o" && stop "the recorder did not open: $o"; return 0; }
log() { a logcat -d -s SajdaGps:I 2>/dev/null | tr -d '\r'; }
[ "$(a get-state 2>/dev/null)" = device ] || stop "$S is not connected."
case "$S" in emulator-*) ;; *) "$ADB" devices -l | grep "^$S " | grep -q " usb:" || stop "$S is not on a cable. Cable only.";; esac
echo "== $(a shell getprop ro.product.model | tr -d '\r'), Android $(a shell getprop ro.build.version.release | tr -d '\r')"
case "${2:-}" in
  start)
    [ -n "${FAKE_OK:-}" ] || { a shell dumpsys location | grep "last location=" | grep -qi mock && stop "a fake place is still there: tools/phone-day.sh $S cleanup"; }
    for p in ACCESS_COARSE_LOCATION ACCESS_FINE_LOCATION; do a shell pm grant $COPY android.permission.$p || stop "location could not be allowed. On a Redmi: Developer options, USB debugging (Security settings) on."; done
    [ -f "$KEEP" ] && stop "the recording from before was not saved. Save it first, or delete $PWD/$KEEP to give it up."
    ID="$(date +%H%M%S)"; echo "$ID" > "$KEEP"
    open --es new "$ID" --ez step $STEP --el every "$([ "${3:-}" = fast ] && echo 0 || echo 1000)"
    echo "Waiting for the first reading. Phone unlocked, Location on, near a window or outdoors."
    for i in $(seq 1 60); do log | grep -q " id=$ID n=3 " && { log | grep " id=$ID n=3 " | sed 's/.*id=/id=/'; echo "RECORDING. The screen counts the readings; keep it open: no locking, no other app. The cable may come out."; exit 0; }; sleep 3; done
    stop "three minutes without readings. Look at the phone's screen: it says why, or go nearer the sky. Delete $PWD/$KEEP and start again." ;;
  save)
    OUT="$HOME/Developer/sajda-gps"; mkdir -p "$OUT"; F="$OUT/gps-$S-${3:?a name, such as window}.txt"; [ -e "$F" ] && stop "$F is there already, take another name."
    [ -f "$KEEP" ] || stop "no recording was started on this phone."
    ID="$(cat "$KEEP")"; a logcat -c || stop "the log could not be cleared, so old lines could pass for new."
    open --ez again true
    for i in $(seq 1 20); do sleep 1; log | grep -q "again end " && break; done
    log | grep "again " | sed 's/.*again //' > "$F.part"
    end="$(tail -1 "$F.part")"; got="$(grep -c '^n=' "$F.part")"
    [[ "$end" == "end "* ]] || stop "nothing complete came back ($got lines). Unlock the phone, leave the recorder open, save again."
    [[ "$end" == *" id=$ID "* ]] || stop "the phone closed the recorder meanwhile, so that recording is lost: '$end'. Delete $PWD/$KEEP and start again."
    [ "$end" != "${end#end $got }" ] && [ "$got" -gt 0 ] || stop "$got readings came back, '$end'. Save again."
    grep -q " fake" "$F.part" && [ -z "${FAKE_OK:-}" ] && stop "some readings were fake."
    mv "$F.part" "$F" || stop "could not be written: $F"
    rm -f "$KEEP"; a shell am force-stop $COPY
    echo "ok: $F"; echo "    $end (minutes covered; largest: longest silence in ms)" ;;
  *) stop "start, or save <name>" ;;
esac
