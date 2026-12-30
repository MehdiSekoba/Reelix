# Reelix

<p align="center">
  <img src="art/banner.jpeg" alt="Reelix — Compose-first video playback library for Android" width="100%" />
</p>

<p align="center">
  <strong>A Compose-first video playback library for Android.</strong>
</p>

<p align="center">
  <a href="https://mehdisekoba.github.io/reelix/">Documentation</a> ·
  <a href="https://central.sonatype.com/artifact/io.github.mehdisekoba/reelix">Maven Central</a> ·
  <a href="https://reymit.ir/donationmehdi">❤️ Support Reelix</a>
</p>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.github.mehdisekoba/reelix">
    <img src="https://img.shields.io/maven-central/v/io.github.mehdisekoba/reelix?label=Maven%20Central" alt="Maven Central version" />
  </a>
  <a href="https://img.shields.io/badge/Android-minSdk%2026-brightgreen">
    <img src="https://img.shields.io/badge/Android-minSdk%2026-brightgreen" alt="Minimum Android SDK 26" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-Apache%202.0-blue.svg" alt="Apache License 2.0" />
  </a>
  <a href="https://github.com/MehdiSekoba/Reelix/stargazers">
    <img src="https://img.shields.io/github/stars/MehdiSekoba/Reelix?style=social" alt="GitHub stars" />
  </a>
</p>

---

## Overview

Reelix is a modern Android video playback library built with **Jetpack Compose** and **AndroidX Media3**.

Designed for video feeds and scrolling interfaces, Reelix provides a reusable playback runtime that simplifies player management, automatic playback selection, and advanced video experiences.

Whether you're building a short-video feed, a media-rich application, or a custom video interface, Reelix gives you the tools to manage playback through a Compose-first API.

## Features

### Smart Autoplay

Automatically selects videos for playback based on visibility, making it easier to build seamless scrolling video feeds.

![Reelix Smart Autoplay](art/autoplay.png)

### Playback Architecture & Advanced Features

![Reelix Playback Architecture](art/featuresa.png)

![Reelix Advanced Features](art/featuresb.png)

Reelix includes:

- **Visibility-based Autoplay** — Automatically selects the most suitable video for playback.
- **Player Pooling** — Reuses Media3 players to optimize player lifecycle and resource management.
- **Nested Playback Buckets** — Organizes playback across hierarchical scrolling containers.
- **Picture-in-Picture (PiP)** — Supports continued playback in floating video windows.
- **Fullscreen Playback** — Integrates fullscreen video playback into your app.
- **Custom Playback Controls** — Lets you build and customize playback UI.
- **Flexible Video Feeds** — Supports different scrolling and feed layouts.
- **External Player Integration** — Supports integration with externally managed players.
- **Google IMA Ads** — Provides integration with Google Interactive Media Ads.
- **Playback State Management** — Supports managing and restoring playback state.

## Requirements

- **Android:** Minimum SDK 26 (Android 8.0).
- **UI:** Jetpack Compose.
- **Playback:** AndroidX Media3.
- **Java compatibility:** Java 17.

Reelix is built for Compose-based Android applications. Make sure your project is configured for Jetpack Compose and uses a compatible Android Gradle Plugin and Kotlin toolchain.

## Installation

Reelix is published on **Maven Central**.

### 1. Add Maven Central

In your project-level `settings.gradle.kts`, make sure Maven Central is included in `dependencyResolutionManagement`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

If you already have a `dependencyResolutionManagement` block, simply add `mavenCentral()` to its existing `repositories` block. Do not create a second block.

### 2. Add the dependency

Choose one of the following approaches.

#### Using a Version Catalog (`libs.versions.toml`)

Add the Reelix version under `[versions]`:

```toml
[versions]
reelix = "1.0.0"
```

Add the library under `[libraries]`:

```toml
[libraries]
reelix = { module = "io.github.mehdisekoba:reelix", version.ref = "reelix" }
```

Then add it to your app-level `build.gradle.kts`:

```kotlin
dependencies {
    implementation(libs.reelix)
}
```

#### Without a Version Catalog

Add the dependency directly to your app-level `build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.mehdisekoba:reelix:1.0.0")
}
```

## Documentation

The documentation includes setup instructions, API references, and implementation examples.

**[Explore Reelix Documentation →](https://mehdisekoba.github.io/reelix/)**

## Support Reelix

Reelix is an independently developed open-source project. Designing, implementing, testing, and maintaining a video playback library takes time and effort.

If Reelix helps you build better Android applications, please consider supporting its development.

Your contribution helps with:

- Maintaining compatibility with new Android and Media3 releases.
- Improving playback performance and stability.
- Developing new features and integrations.
- Keeping the project actively maintained.

**[❤️ Support Reelix on Reymit](https://reymit.ir/donationmehdi)**

You can also support the project by starring the repository, reporting bugs, suggesting improvements, or contributing code.

## Contributing

Contributions are welcome! You can help improve Reelix by:

- Reporting bugs and unexpected behavior.
- Suggesting new features and improvements.
- Improving documentation and code examples.
- Submitting pull requests with bug fixes or new features.

For significant changes, please open an issue first to discuss the proposed approach.

## License

Reelix is licensed under the **Apache License 2.0**.

You are free to use, modify, and distribute Reelix, including in commercial projects, subject to the terms of the license.

See the [LICENSE](LICENSE) file for the full license text.
