# Reelix

![Reelix Banner](art/banner.jpeg)

**A Compose-first video playback library for Android.**

[Documentation](https://mehdisekoba.github.io/reelix/) · [GitHub](https://github.com/MehdiSekoba/Reelix) · [❤️ Support Reelix](https://reymit.ir/donationmehdi)

---

## Overview

Reelix is a modern Android video playback library built with Jetpack Compose and Media3.

Designed for video feeds and scrolling interfaces, Reelix provides a reusable playback runtime that simplifies player management, automatic playback selection, and advanced video experiences.

Whether you're building a short-video feed, a media-rich application, or a custom video interface, Reelix gives you the tools to manage playback with a Compose-first API.

## Features

### Smart Autoplay

Automatically selects videos for playback based on visibility, making it easy to build seamless scrolling video feeds.

![Reelix Smart Autoplay](art/autoplay.png)

### Playback Architecture & Advanced Features

![Reelix Playback Architecture](art/featuresa.png)

![Reelix Advanced Features](art/featuresb.png)

Reelix provides capabilities including:

- **Visibility-based Autoplay** — Automatically selects the most suitable video to play.
- **Player Pooling** — Reuses Media3 players to optimize resource management.
- **Nested Playback Buckets** — Organizes playback across hierarchical scrolling containers.
- **Picture-in-Picture (PiP)** — Supports continued playback in floating video windows.
- **Fullscreen Playback** — Provides fullscreen video playback integration.
- **Custom Playback Controls** — Enables flexible playback UI customization.
- **Flexible Video Feeds** — Supports different scrolling and feed layouts.
- **External Player Integration** — Allows integration with externally managed players.
- **Google IMA Ads** — Supports advertising integration.
- **Playback State Management** — Helps manage and restore playback state.

## Installation

Reelix is available from **Maven Central**.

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

Explore the official documentation for setup instructions, API references, and implementation examples.

[Read Reelix Documentation →](https://mehdisekoba.github.io/reelix/)

## Support Reelix

Reelix is an independently developed open-source project. Designing, implementing, testing, and maintaining a video playback library takes time and effort.

If Reelix helps you build better Android applications, please consider supporting its development.

Your contribution helps with:

- Maintaining compatibility with new Android and Media3 releases.
- Improving playback performance and stability.
- Developing new features and integrations.
- Keeping the project actively maintained.

[❤️ Support Reelix on Reymit](https://reymit.ir/donationmehdi)

You can also support the project by starring the repository, reporting bugs, suggesting improvements, or contributing code.

## Contributing

Contributions are welcome! Reelix is an open-source project, and we appreciate the community's help in improving it.

You can contribute by:

- Reporting bugs and unexpected behavior.
- Suggesting new features and improvements.
- Improving documentation and code examples.
- Submitting pull requests with bug fixes or new features.

Before submitting a pull request, please open an issue to discuss significant changes.

## License

Reelix is licensed under the **Apache License 2.0**.

You are free to use, modify, distribute, and contribute to Reelix, including in commercial projects, subject to the terms of the license.

See the [LICENSE](LICENSE) file for the full license text.
