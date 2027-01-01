#!/usr/bin/env python3
"""Mutation check: plant one deliberate bug at a time, run the tests that guard it, record whether they catch it,
then restore the file from git. A test suite that lets a planted bug through is not good enough."""
import subprocess, json, os, sys, time
R=os.environ.get('SAJDA_REPO', os.getcwd())
C='core/src/main/java/com/sajdatime/core/'
A='app/src/main/java/com/sajdatime/app/ui/qibla/QiblaRules.kt'
M=[
 ("M01","Kaaba point moved back to the old one, 105 m west",C+"QiblaEngine.kt","longitude = 39.826167)","longitude = 39.8251832)","core",["*QiblaGuidanceTest","*SunPositionTest"]),
 ("M02","Trust the phone's 68% accuracy figure as it is (no 2x margin)",C+"QiblaGuidance.kt","const val CONFIDENCE_FACTOR = 2.0","const val CONFIDENCE_FACTOR = 1.0","core",["*QiblaGuidanceTest"]),
 ("M03","Worst case measured at 4 points instead of 720, no allowance",C+"QiblaGuidance.kt","private const val SAMPLES = 720","private const val SAMPLES = 4","core",["*QiblaGuidanceTest"]),
 ("M04","Allow the hand inside the Haram radius",C+"QiblaGuidance.kt","if (d - margin > HARAM_RADIUS_M && worstCaseErrorDegrees","if (worstCaseErrorDegrees","core",["*QiblaGuidanceTest"]),
 ("M05","Tolerate 30 degrees of position error instead of 5",C+"QiblaGuidance.kt","const val MAX_ERROR_DEGREES = 5.0","const val MAX_ERROR_DEGREES = 30.0","core",["*QiblaGuidanceTest"]),
 ("M06","Smooth the magnet in the phone's frame again (the 1.7.0 lag)",C+"MagnetWorldField.kt","val e = rotation[0] * x.toDouble() + rotation[1] * y + rotation[2] * z","val e = x.toDouble()","core",["*MagnetWorldFieldTest"]),
 ("M07","Loosen the compass cross check from 20 to 40 degrees",C+"HeadingCrossCheck.kt","const val ENTER_DEGREES = 20.0","const val ENTER_DEGREES = 40.0","core",["*MagnetWorldFieldTest","*HeadingCrossCheckTest"]),
 ("M08","Sun azimuth off by 180 degrees",C+"SunPosition.kt","cosD(lat))) + 180.0,","cosD(lat))) + 0.0,","core",["*SunPositionTest"]),
 ("M09","Equation of time applied with the wrong sign",C+"SunPosition.kt","utcMinutes + eotMinutes + 4","utcMinutes - eotMinutes + 4","core",["*SunPositionTest"]),
 ("M10","Rasd al-Qibla offered even where the shadow is 43 degrees off",C+"SunPosition.kt","const val RASD_MAX_ERROR_DEGREES = 1.0","const val RASD_MAX_ERROR_DEGREES = 90.0","core",["*SunPositionTest"]),
 ("M11","Left and right swapped in the sun directions",C+"SunPosition.kt","else QiblaEngine.relativeTurn(sky.azimuth, qiblaTrueBearing)","else QiblaEngine.relativeTurn(qiblaTrueBearing, sky.azimuth)","core",["*SunPositionTest"]),
 ("M12","Point before any fresh fix (blocker never set)",A,"hasFix || useSaved -> null","true -> null","app",["*QiblaRulesTest"]),
 ("M13","Keep a fix forever (no age limit)",A,"(new ?: old)?.takeIf { nowElapsedMs - it.atElapsedMs < maxAgeMs }","(new ?: old)","app",["*QiblaRulesTest"]),
 ("M14","Save the precise position unrounded",A,"Coordinates(Math.round(at.latitude / gridDegrees) * gridDegrees, Math.round(at.longitude / gridDegrees) * gridDegrees)","at","app",["*QiblaRulesTest"]),
 ("M15","Show the hand while still finding the position",A,"blocker != null || verdict != QiblaGuidance.Verdict.SHOW","verdict != QiblaGuidance.Verdict.SHOW","app",["*QiblaRulesTest"]),
]
only=set(sys.argv[1:])
results=json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'planted-bugs-results.json'))) if os.path.exists(os.path.join(os.path.dirname(os.path.abspath(__file__)),'planted-bugs-results.json')) else {}
env=dict(os.environ)
for mid,desc,path,old,new,mod,tests in M:
    if only and mid not in only: continue
    p=os.path.join(R,path); s=open(p,encoding='utf-8').read()
    assert s.count(old)==1,(mid,s.count(old))
    open(p,'w',encoding='utf-8').write(s.replace(old,new))
    try:
        args=['./gradlew',f':{mod}:testDebugUnitTest','--console=plain','--max-workers=1']
        for t in tests: args+=['--tests',t]
        t0=time.time(); r=subprocess.run(args,cwd=R,env=env,capture_output=True,text=True,timeout=900)
        log=r.stdout+r.stderr
        failed=[l.strip() for l in log.splitlines() if l.strip().endswith('FAILED') and '>' in l]
        compile_err=[l for l in log.splitlines() if l.startswith('e: ')]
        caught=r.returncode!=0
        results[mid]=dict(desc=desc,file=path,change=f"{old}  ->  {new}",caught=caught,failing_tests=failed[:8],compile_errors=compile_err[:3],seconds=round(time.time()-t0))
        print(mid,'CAUGHT' if caught else 'MISSED',failed[:3] or compile_err[:1],flush=True)
    finally:
        subprocess.run(['git','checkout','--',path],cwd=R,check=True)
    json.dump(results,open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'planted-bugs-results.json'),'w'),indent=1)
print('clean:', subprocess.run(['git','status','--short'],cwd=R,capture_output=True,text=True).stdout or 'yes')
