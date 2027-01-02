import org.gradle.api.tasks.PathSensitivity
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

// AGP 9 has built-in Kotlin support, so the kotlin-android plugin is no longer applied.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Upload key for Google Play. A fresh clone has no key and simply builds unsigned, which is what
// CI and anyone but the owner wants. See docs/RELEASING.md. The four values are looked for in two
// places, in this order:
//   1. Gradle properties named sajdatime.storeFile, sajdatime.storePassword, sajdatime.keyAlias and
//      sajdatime.keyPassword, normally in ~/.gradle/gradle.properties. That file is outside every
//      project folder an assistant session is ever given, so this is the preferred home.
//   2. keystore.properties in the repo root (storeFile, storePassword, keyAlias, keyPassword), the
//      original place. Gitignored, and still works, so nothing the owner already has stops working.
val keystoreProperties = rootProject.file("keystore.properties").takeIf { it.exists() }
    ?.let { file -> Properties().apply { file.inputStream().use(::load) } }

fun signingValue(name: String): String? =
    providers.gradleProperty("sajdatime.$name").orNull ?: keystoreProperties?.getProperty(name)

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

android {
    namespace = "com.sajdatime.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.sajdatime.app"
        minSdk = 24
        targetSdk = 36
        // 4 / 1.2.0, bumped 16 Aug 2026 for the production rollout.
        //
        // 3 was cut on 2 Aug as a patch carrying the Dhuhr fix, and was never uploaded.
        // A fortnight of work then landed on top of that same number without it moving:
        // the calculation-method step in onboarding (§5.17), the town-not-county place
        // label (§5.18), the redesigned compass, and the arrival hysteresis that stopped a
        // resting phone buzzing at itself (§5.9). "1.1.1, the Dhuhr fix" stopped describing
        // this build some time ago, and a minor bump is what that content is.
        //
        // The trap this closes: an .aab labelled versionCode 3 exists from any of those
        // builds, and they are not the same app. **Never upload a saved artifact — build
        // fresh from main.** Play accepts whichever file you hand it, so a stale one ships
        // silently and cannot be corrected without burning another version code.
        //
        // 7 / 1.3.2, 10 Oct 2026: language picker works from a Play install (every language
        // packaged, see the bundle block below) and the Do Not Disturb button finally lists
        // the app (ACCESS_NOTIFICATION_POLICY in the manifest). Phone only: the watch stays
        // 1001 / 1.2.0 and its bundle is never uploaded with a phone release.
        //
        // 8 / 1.4.0, 16 Oct 2026: Ramadan pack (card, timetable, PDF, optional suhoor reminder, Eid
        // greeting) and two home screen widgets. Phone only again: the watch stays 1001 / 1.2.0.
        // Docs: docs/plans/2026-10-widget-ramadan-tracker/. When the Ramadan content goes live is the
        // owner's decision (README Amendment 1), not something this number settles.
        //
        // 9 / 1.5.0, set 18 Oct 2026 for the January release: Quiet Glass design, Arabic, redesigned
        // widgets, built-in adhan and notification and alarm sounds, reminder before prayer, Turkey with
        // Diyanet's minutes. **Phone and watch together this time**: the watch shares the core, so the
        // Turkey change reaches it too, and its new translations ship (watch 1002 / 1.5.0).
        //
        // 10 / 1.6.0, 25 Oct 2026: My prayers tracker, bells, Timetable, jama'ah times, skies, the
        // widget strip. Phone only: the watch stays 1002 / 1.5.0 (docs/plans/2026-10-release-1.6.0/).
        //
        // 11 / 1.7.0, 13 Nov 2026: Tasbeeh, the 7 day Timetable, the Qibla hand on the Kaaba; phone and watch (1003 / 1.7.0).
        //
        // 12 / 1.7.1, 24 Nov 2026: the Today widget redrawn (Ali approved the mockup that day). Phone only: :core and :wear did
        // not change, so the watch stays 1003 / 1.7.0 and its bundle is not uploaded.
        //
        // 13 / 1.8.0 (set 26 Nov 2026): morning and evening adhkar reminder, Friday reminder with Surah Al-Kahf, share today's
        // times as a picture (brief build/release-1.8.0.md). Phone only: the watch stays 1003 / 1.7.0 and is not uploaded.
        //
        // 14 / 1.8.1 (set 1 Dec 2026): a steady Qibla compass (SteadyAccuracy, Ali's report of 1 Dec). Phone only: the
        // watch stays 1003 / 1.7.0 and is not uploaded. Submit only after 1.8.0 is live (do not replace it in review).
        // 15 / 1.8.2 (set 16 Dec 2026): the Today widget's slim countdown band and rows that keep their own height (Ali, user
        // feedback). Phone only: the watch stays 1003 / 1.7.0 and is not uploaded. The full description does NOT change.
        // 16 / 1.8.3 (set 30 Dec 2026): the Qibla fix after Ali's Kaaba report (no false calibrating, no arrow near the
        // Kaaba unless the position is good enough), the sun checks, and the Madinah adhan and short Allahu Akbar sounds.
        // Phone only: the watch stays 1003 / 1.7.0 and is not uploaded. The full description changes (new features).
        // 17 / 1.9.0 (set 1 Jan 2027): near Makkah only a GPS reading can point (QiblaRules.notGps). Phone and watch (1004).
        // Submit only after 1.8.3 is live (do not replace it in review).
        versionCode = 17
        versionName = "1.9.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    // Instrumented tests run against debug by default. `-PtestBuildType=sideload` runs them on
    // the owner's phone beside the Play copy instead (see LanguageAndDndDeviceTest), because a
    // debug-signed com.sajdatime.app cannot install there.
    testBuildType = providers.gradleProperty("testBuildType").getOrElse("debug")

    signingConfigs {
        signingValue("storeFile")?.let { storeFilePath ->
            create("release") {
                storeFile = file(storeFilePath)
                storePassword = signingValue("storePassword")
                keyAlias = signingValue("keyAlias")
                keyPassword = signingValue("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }

        // `./gradlew :app:installRtl` (never bare: lesson 149) — a debug build that runs entirely right-to-left, for
        // previewing what a translation into Arabic or Urdu will actually look like before
        // one exists. See core/AppLocale.kt; docs/HANDOVER.md §10 has what it has caught.
        create("rtl") {
            initWith(getByName("debug"))
            // :core has no rtl build type of its own and does not need one.
            matchingFallbacks += "debug"
            // src/rtl/res/values/strings.xml overrides core's app_language_tag, and also
            // app_name so this is tellable apart on the launcher. Read that file first.
            //
            // The suffix is here for the same reason `sideload` has one, and it was added
            // the first time anyone tried to run this on a real phone: a debug-signed
            // `com.sajdatime.app` cannot install alongside the Play build, so without a
            // suffix the only way to preview RTL on a phone that has SajdaTime from Play
            // is to uninstall it — which `docs/RELEASING.md` records as the thing that
            // resets a closed tester and costs the fortnight. Every tester's phone, and
            // the owner's two, are exactly that phone. Before this, `./gradlew installRtl`
            // was runnable only on an emulator, which is why RTL had never once been seen
            // on real hardware.
            applicationIdSuffix = ".rtl"
            versionNameSuffix = "-rtl"
        }

        // `./gradlew installSideload` — for putting a test build on a phone that already
        // has the Play version installed, which is the owner's phone and every tester's.
        //
        // It exists because the two cannot coexist without it. Same applicationId and a
        // different signature means Android refuses the install, and the only way through
        // is uninstalling the Play copy — which `docs/RELEASING.md` records as the thing
        // that actually costs the fortnight: Google's own rejection wording is "testers
        // opted in, tested for less than 14 days, and then opted out", and an early
        // uninstall resets that tester rather than merely failing to count.
        //
        // The suffix is the whole mechanism, so this lands as a separate app with its own
        // icon, its own settings and its own notifications, touching nothing.
        //
        // Known limitation, and the reason `debug` was left alone: a suffixed package
        // cannot talk to the watch. The Wear Data Layer matches on package name, so
        // phone-to-watch sync is dead in this build type. Use plain `installDebug` on the
        // emulators for anything involving the watch — that pairing is exactly where this
        // project's worst bug once lived, so do not test it here.
        create("sideload") {
            initWith(getByName("debug"))
            matchingFallbacks += "debug"
            applicationIdSuffix = ".sideload"
            versionNameSuffix = "-sideload"
        }
    }

    compileOptions {
        // Desugaring gives us java.time (incl. HijrahDate) all the way down to API 24.
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    // Every language ships inside the app itself. Do not turn this back on.
    //
    // By default an App Bundle splits each language into its own small APK, and Google Play
    // installs only the languages the PHONE is set to. The in-app picker (Settings, Language)
    // changes the APP's language independently of the phone, so on an English phone the Urdu,
    // Turkish and Indonesian words were simply never installed. The picker then found no
    // Urdu strings, greyed the row out and showed "awaiting review", and choosing a language
    // could not work. Found on the owner's Samsung on 10 Oct 2026, running 1.3.1 from Play.
    // Every emulator and sideload test had passed, because a locally built APK always
    // contains every language: only a Play install drops them.
    //
    // Android's own guidance for an in-app language picker is exactly this, or downloading
    // languages on demand with the Play Core library (developer.android.com/guide/app-bundle/
    // configure-base, "Handling language changes"). On demand was rejected: it adds a Play
    // library, a network download and a failure state to a picker that should just work
    // offline, to save a few hundred kilobytes of text. LanguagePickerTest guards this line.
    bundle {
        language {
            enableSplit = false
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

// NoTranslationsYetTest reads the res folders off disk to enforce "no machine translation"
// (CLAUDE.md). Gradle cannot infer that, so the test task counted as UP-TO-DATE and was
// skipped in exactly the situation the guard exists for: someone has just added a
// values-<lang>/ folder and changed nothing else. That is not a theory — adding
// values-ar/ and running the tests reported zero failures until --rerun-tasks was passed,
// which is a guard that reports success while not running.
//
// Declaring the folders as inputs makes adding, removing or editing one invalidate the
// task. Directory *names* are what matter here, hence the broad include and the relative
// path sensitivity: a new empty values-ar/ has no file contents to notice, but its
// strings.xml does, and a translation folder with no strings in it is not the failure mode.
tasks.withType<Test>().configureEach {
    inputs.files(
        rootProject.fileTree(rootProject.projectDir) {
            include("app/src/**/values-*/**", "wear/src/**/values-*/**", "core/src/**/values-*/**")
        },
    ).withPropertyName("localeResourceFolders").withPathSensitivity(PathSensitivity.RELATIVE)

    // Same trap, second guard. DisclaimerContentTest reads every copy of the disclaimer off
    // disk — including this module's own strings.xml — to catch the copies drifting apart
    // (docs/HANDOVER.md §5.15). None of them is on :app's compile or resource path, so without
    // this the task stays UP-TO-DATE after exactly the edit the guard exists to catch.
    //
    // ⚠️ The first entry is the one that was missing, and it is the canonical copy — the words
    // the user actually reads. It was assumed covered by the `values-*` glob above. It is not:
    // Ant's `values-*` requires the literal hyphen, so it matches `values-night/` and never
    // `values/`. Nor does anything else invalidate the task, because `unitTests.isReturnDefaultValues`
    // means merged resources are off the unit-test classpath and changing a string's *value*
    // does not change R.jar.
    //
    // Measured on 2 Aug 2026, after the guard had been reported as working: deleting
    // "no warranty" from disclaimer_body and running `./gradlew :app:testDebugUnitTest` printed
    // UP-TO-DATE and BUILD SUCCESSFUL. `./gradlew clean :app:testDebugUnitTest` printed
    // FROM-CACHE and BUILD SUCCESSFUL — the build cache keys off these same declared inputs, so
    // `clean` does not rescue it either, and neither did CLAUDE.md's own release-gate command.
    // Only `--rerun-tasks` went red. The original "proven to fail" demonstration softened
    // docs/privacy.html, which *was* declared, so it never exercised this copy.
    //
    // That is three instances of this one bug class in this project (docs/HANDOVER.md §15
    // lesson 84 and its own footnote). If you add a guard that reads a file off disk, declare
    // that exact file here, and prove it by breaking the file the guard is really about.
    inputs.files(
        rootProject.fileTree(rootProject.projectDir) {
            include(
                "app/src/main/res/values/strings.xml",
                "app/src/sideload/**", // GpsRecorderTest
                // EidWordingTest and the widget tests read every language file and the colour
                // files off disk, so each is declared here or a green result is replayed from the
                // build cache after they change.
                "app/src/main/res/values*/strings.xml",
                "app/src/main/res/values*/colors.xml",
                "app/src/main/res/layout/widget_*.xml",
                "app/src/main/res/drawable/widget_*.xml",
                "app/src/main/res/xml/widget_*.xml",
                "app/src/main/res/drawable-nodpi/widget_preview_*.png",
                "wear/src/main/res/values/strings.xml",
                // TranslationIntegrityTest compares every translation with all three English sources.
                "core/src/main/res/values/strings.xml",
                "docs/privacy.html",
                "docs/index.html",
                "docs/store/LISTING.md",
                "README.md",
                // UsageCountsTest reads these off disk too (docs/ANALYTICS_PLAN.md section 8).
                "app/src/main/AndroidManifest.xml",
                "app/src/main/res/xml/locales_config.xml",
                // LanguagePickerTest reads the language split switch out of this very file.
                "app/build.gradle.kts",
                "app/src/**/res/values/bools.xml",
                "app/src/**/res/values/firebase_config.xml",
                // TrackerPrivacyTest: the backup exclusion the prayer record relies on, and the usage counts.
                "app/src/main/res/xml/data_extraction_rules.xml",
                "app/src/main/java/com/sajdatime/app/data/UsageCounts.kt",
                // DesignTokensTest holds the design system's token files and pages to the code, and
                // reads Color.kt, Theme.kt, Spacing.kt, Motion.kt, Type.kt and CtaButton.kt as text.
                "docs/design-system/**",
                "app/src/main/java/com/sajdatime/app/ui/theme/*.kt",
                "app/src/main/java/com/sajdatime/app/ui/components/CtaButton.kt",
                "wear/src/main/java/com/sajdatime/wear/WearTheme.kt",
                "wear/src/main/java/com/sajdatime/wear/NextPrayerTileService.kt",
                // Its asset colour check reads these icon files too (color.json assets).
                "app/src/main/res/drawable/ic_launcher_background.xml",
                "app/src/main/res/drawable/ic_launcher_foreground.xml",
                "app/src/main/res/mipmap/ic_launcher.xml",
                "app/src/main/res/mipmap/ic_launcher_round.xml",
                "wear/src/main/res/mipmap/ic_launcher.xml",
            )
        },
    ).withPropertyName("disclaimerCopies").withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies {
    // Security floor (HANDOVER §5.24). Guava arrives transitively at 31.x (Firebase on the phone,
    // coroutines-guava on the watch), which carries CVE-2023-2976 (temp file permissions) and
    // CVE-2020-8908 (Files.createTempDir), both fixed in 32.0.0. A constraint raises it without
    // making Guava a direct dependency: Gradle picks the highest version asked for, so nothing in the
    // graph can bring it back below this floor. A newer one from a library update is still allowed.
    constraints {
        implementation(libs.guava) {
            because("CVE-2023-2976 and CVE-2020-8908, fixed in Guava 32.0.0")
        }
    }
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(project(":core"))
    // Publishes settings to a paired Wear OS watch. Local device-to-device only.
    implementation(libs.play.services.wearable)
    implementation(libs.androidx.fragment)

    // Optional, opt-in usage counts (docs/ANALYTICS_PLAN.md). Collection is switched off in the
    // manifest and only ever enabled by the user's own choice. No google-services plugin: the
    // app identifiers are plain string resources (res/values/firebase_config.xml).
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.play.review.ktx)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(libs.junit)
    // The android.jar used by unit tests stubs org.json and every call throws. This puts
    // a real implementation on the test classpath so JSON parsing can be tested locally.
    testImplementation(libs.json)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)
    // The same empty activity for the sideload build, but only while the device tests are being run on
    // the owner's phone (`-PtestBuildType=sideload`): a plain `installSideload` stays what ships, plus the
    // suffix. Without it every test that draws its own screen fails there with "Unable to resolve
    // activity" (12 Nov 2026). The release script's phone step passes the property too, so the copy it
    // installs carries this one extra empty activity; nothing else differs.
    if (providers.gradleProperty("testBuildType").orNull == "sideload") {
        "sideloadImplementation"(libs.androidx.ui.test.manifest)
    }
}
