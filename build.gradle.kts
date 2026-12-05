plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.vanniktech.maven.publish)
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

mavenPublishing {
    // Maven Central (Sonatype Central Portal). Consumers need no credentials.
    publishToMavenCentral(automaticRelease = true)
    coordinates("io.github.prayer-timetable", "adhan-kotlin", version.toString())

    pom {
        name.set("Adhan Kotlin")
        description.set(
            "A Kotlin Multiplatform port of adhan_dart (itself a port of adhan-js): " +
                "high precision Islamic prayer times built on Jean Meeus' Astronomical Algorithms.",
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
            connection.set("scm:git:git://github.com/prayer-timetable/adhan_kotlin.git")
            developerConnection.set("scm:git:ssh://git@github.com/prayer-timetable/adhan_kotlin.git")
        }
        developers {
            developer {
                id.set("prayer-timetable")
                name.set("Prayer Timetable")
                url.set("https://github.com/prayer-timetable")
            }
        }
    }
}

// Sign only when a key is available, so `publishToMavenLocal` works for everyone.
val signingKey: String? = System.getenv("SIGNING_KEY")
    ?: providers.gradleProperty("signingInMemoryKey").orNull
if (!signingKey.isNullOrBlank()) {
    mavenPublishing {
        signAllPublications()
    }
}

publishing {
    // Mirrors every publication to GitHub Packages as well.
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/prayer-timetable/adhan_kotlin")
            credentials {
                username = System.getenv("GITHUB_ACTOR") ?: System.getenv("GITHUB_USER")
                password = System.getenv("GITHUB_TOKEN") ?: System.getenv("GITHUB_PAT")
            }
        }
    }
}
