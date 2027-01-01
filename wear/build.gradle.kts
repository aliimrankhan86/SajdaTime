import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Same upload key as the phone app, found in the same two places — see app/build.gradle.kts.
val keystoreProperties = rootProject.file("keystore.properties").takeIf { it.exists() }
    ?.let { file -> Properties().apply { file.inputStream().use(::load) } }

fun signingValue(name: String): String? =
    providers.gradleProperty("sajdatime.$name").orNull ?: keystoreProperties?.getProperty(name)

/**
 * Wear OS companion.
 *
 * The watch app is standalone: it calculates prayer times and the Qibla itself using the
 * shared :core module, so it keeps working when the phone is out of range or switched
 * off. Settings arrive from the phone over the Data Layer when the two are connected,
 * and fall back to sensible defaults when they are not.
 */
android {
    namespace = "com.sajdatime.wear"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.sajdatime.app"
        // Wear OS 3 and later. Older watches run a different app model entirely and are
        // not worth the maintenance for a solo project.
        minSdk = 30
        targetSdk = 36
        // Phone and watch share an applicationId, so version codes must be unique across
        // BOTH modules — Play scopes them per app, not per release track. Rather than
        // interleave two sequences and have to dodge each other's numbers forever, the
        // watch gets its own band starting at 1000 while the phone stays in the low range.
        // Google recommends exactly this (an independent scheme per form factor) in
        // https://developer.android.com/training/wearables/packaging. Bump freely; the two
        // sequences can never collide. Version codes can never be reused or decreased.
        versionCode = 1004
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Normally kept in step with the phone's versionName so one release never shows two
        // version numbers to the same user. **Deliberate exception for phone 1.3.0 (3 Oct
        // 2026):** that release adds optional usage counts to the phone app only and changes
        // nothing on the watch, so the watch stays at 1.2.0 / 1001. No second upload and no
        // Wear review. If the owner would rather match the numbers, bump this to "1.3.0" and
        // versionCode 1002 and upload both. See docs/ANALYTICS_PLAN.md section 4.7. The
        // *code* stays in its own 1000+ lane on purpose — see the note by versionCode above.
        // 1002 / 1.5.0 (set 18 Oct 2026): back in step with the phone, because 1.5.0 changes the watch
        // too (Turkey with Diyanet's minutes, from the shared core; Urdu, Turkish, Indonesian and Arabic;
        // the disclaimer no longer under the clock at large text). Upload both bundles in that release.
        // 1003 / 1.7.0 (set 4 Nov 2026): the watch Times list now marks the current prayer like the phone (commit 6041c48), so it ships
        // with phone 1.7.0. Upload both bundles. Permissions unchanged.
        // 1004 / 1.9.0 (set 1 Jan 2027): the watch code on main since 1.8.3 (no arrow near Makkah, WearApp.kt) with the shared core's
        // changes since 1.7.0, the phone's compass smoothing (no needless figure of eight after a turn; the compass stops with the
        // screen) and the right day's times near the date line. Upload both bundles. Permissions unchanged.
        versionName = "1.9.0"
    }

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

        // The phone's rtl build type, for the same reason. The watch has less room to lose,
        // so it is the one more likely to break. See app/build.gradle.kts.
        create("rtl") {
            initWith(getByName("debug"))
            matchingFallbacks += "debug"
        }
    }

    compileOptions {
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

    implementation(project(":core"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.datastore.preferences)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)

    // Wear-specific Compose. The watch uses its own Material library, not the phone's.
    implementation(libs.androidx.wear.compose.material)
    implementation(libs.androidx.wear.compose.foundation)
    implementation(libs.androidx.wear.tooling.preview)

    // Tiles: the swipe-to-see surface next to the watch face.
    implementation(libs.androidx.wear.tiles)
    implementation(libs.androidx.protolayout)
    implementation(libs.androidx.protolayout.expression)
    implementation(libs.androidx.wear.tiles.material)
    // Bridges Kotlin coroutines to the ListenableFuture that TileService requires.
    implementation(libs.kotlinx.coroutines.guava)

    // Data Layer, the only way to move settings between phone and watch.
    implementation(libs.play.services.wearable)
    // play-services-wearable still pulls in a 2019-era androidx.fragment, which trips
    // the Activity Result API. Pinned forward explicitly.
    implementation(libs.androidx.fragment)

    debugImplementation(libs.androidx.ui.tooling)
    testImplementation(libs.junit)
    // One on-watch test of the real settings store (WearSettingsDeviceTest). Run with am instrument.
    androidTestImplementation(libs.androidx.junit)
    // Brings androidx.test.runner, as it does for the phone; ext.junit alone does not.
    androidTestImplementation(libs.androidx.espresso.core)
}
