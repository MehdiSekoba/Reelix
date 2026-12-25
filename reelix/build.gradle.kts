plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.dokka)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ir.mehdisekoba.reelix"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Public API exposes Compose, Media3 Player and MediaItem types.
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.foundation)

    api(libs.androidx.media3.common)
    api(libs.androidx.media3.exoplayer)
    api(libs.androidx.media3.ui.compose)

    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.media3.exoplayer.ima)
}

mavenPublishing {
    coordinates(
        groupId = "io.github.mehdisekoba",
        artifactId = "reelix",
        version = "1.0.0"
    )

    pom {
        name.set("Reelix")

        description.set(
            "A powerful and flexible video playback library for Android, built with Jetpack Compose and Media3, featuring intelligent player management, autoplay feeds, immersive video experiences, and Picture-in-Picture support."
        )
        url.set("https://github.com/MehdiSekoba/Reelix")

        licenses {
            license {
                name.set("Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }

        developers {
            developer {
                id.set("mehdisekoba")
                name.set("Mehdi Sekoba")
                email.set("sekobamahdi@gmail.com")
                url.set("https://github.com/mehdisekoba")
            }
        }

        scm {
            url.set("https://github.com/MehdiSekoba/Reelix")

            connection.set(
                "scm:git:git://github.com/MehdiSekoba/Reelix.git"
            )

            developerConnection.set(
                "scm:git:ssh://git@github.com/MehdiSekoba/Reelix.git"
            )
        }
    }

    publishToMavenCentral(automaticRelease = true)
    signAllPublications()
}
