plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// The same time zone on every computer: some tests use the default one, and since 1.9.0 the zone decides which day's sun a date
// means. Ali's Mac is in London. Any other: -PtestZone=Pacific/Auckland (run in two far ones on 1 Jan 2027, HANDOVER section 11).
subprojects {
    tasks.withType<Test>().configureEach {
        systemProperty("user.timezone", providers.gradleProperty("testZone").getOrElse("Europe/London"))
    }
}
