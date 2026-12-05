plugins {
    alias(libs.plugins.kotlin.multiplatform)
    `maven-publish`
}

group = "io.github.prayer-timetable"
version = "2.0.2"

kotlin {
    // Android unit tests and the JVM target run on 17 (same as the Farend CMP apps).
    jvmToolchain(17)

    jvm()

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    macosArm64()

    linuxX64()
    linuxArm64()

    mingwX64()

    js {
        nodejs()
    }

    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        nodejs()
    }

    compilerOptions {
        // kotlin.time.Instant is still an opt-in API on some compiler versions.
        optIn.add("kotlin.time.ExperimentalTime")
    }

    sourceSets {
        commonMain.dependencies {
            // The only runtime dependency: pure multiplatform date/time types.
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("Adhan Kotlin")
            description.set(
                "A Kotlin Multiplatform port of adhan_dart (itself a port of adhan-js): " +
                    "high precision Islamic prayer times built on Jean Meeus' Astronomical Algorithms."
            )
            url.set("https://github.com/prayer-timetable/adhan_kotlin")
            licenses {
                license {
                    name.set("MIT")
                    url.set("https://opensource.org/licenses/MIT")
                }
            }
            scm {
                url.set("https://github.com/prayer-timetable/adhan_kotlin")
            }
        }
    }

    // Publish to GitHub Packages only when credentials are present (CI / release).
    val ghActor = System.getenv("GITHUB_ACTOR")
    val ghToken = System.getenv("GITHUB_TOKEN")
    if (!ghActor.isNullOrBlank() && !ghToken.isNullOrBlank()) {
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/prayer-timetable/adhan_kotlin")
                credentials {
                    username = ghActor
                    password = ghToken
                }
            }
        }
    }
}
