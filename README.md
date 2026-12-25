# Reelix

<p align="center">
  <strong>A Compose-first video playback library for Android.</strong>
</p>

<p align="center">
  <a href="https://mehdisekoba.github.io/reelix/">Documentation</a>
  Ã‚Â·
  <a href="https://github.com/MehdiSekoba/Reelix">GitHub</a>
  Ã‚Â·
  <a href="https://reymit.ir/donationmehdi">Ã¢ÂÂ¤Ã¯Â¸Â Support Reelix</a>
</p>

## Support Reelix

Reelix is an independently developed project, and every improvement takes time for design, implementation, testing, and maintenance. If you find the library useful in your app or it helps you build a better video experience, please consider supporting its development.

Your support helps me dedicate more time to improving Reelix, maintaining compatibility with new Android and Media3 releases, fixing issues, and building new features. Every contribution is appreciated and makes a real difference in keeping this project active and growing.

**[Ã¢ÂÂ¤Ã¯Â¸Â Support Reelix on Reymit](https://reymit.ir/donationmehdi)**

You can also support the project by starring the repository, reporting bugs, suggesting improvements, or contributing code.

## Overview

Reelix is an Android video playback library built with Jetpack Compose and Media3. It provides a reusable playback runtime for video feeds and other scrolling interfaces, with playback selection, player pooling, nested playback buckets, external-player integration, Picture-in-Picture support, and advertising integration.

For API details, setup guides, and usage examples, visit the [official documentation](https://mehdisekoba.github.io/reelix/).

## Features

The following screenshots highlight the main capabilities of Reelix. Add your images to the `art/` directory using the filenames below.

<table>
  <tr>
    <td align="center" width="33%">
      <strong>Smart Autoplay</strong><br/>
      <img src="art/autoplay.png" alt="Reelix visibility-based autoplay" width="100%"/>
    </td>
    <td align="center" width="33%">
      <strong>Player Pooling</strong><br/>
      <img src="art/player-pooling.png" alt="Reelix reusable Media3 player pooling" width="100%"/>
    </td>
    <td align="center" width="33%">
      <strong>Nested Buckets</strong><br/>
      <img src="art/nested-buckets.png" alt="Reelix hierarchical nested playback buckets" width="100%"/>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <strong>Picture-in-Picture</strong><br/>
      <img src="art/picture-in-picture.png" alt="Reelix Picture-in-Picture integration" width="100%"/>
    </td>
    <td align="center" width="33%">
      <strong>Fullscreen Playback</strong><br/>
      <img src="art/fullscreen.png" alt="Reelix fullscreen playback" width="100%"/>
    </td>
    <td align="center" width="33%">
      <strong>Playback Controls</strong><br/>
      <img src="art/controls.png" alt="Reelix playback controls and customization" width="100%"/>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <strong>Flexible Feeds</strong><br/>
      <img src="art/flexible-feeds.png" alt="Reelix flexible video feed layouts" width="100%"/>
    </td>
    <td align="center" width="33%">
      <strong>External Player & IMA Ads</strong><br/>
      <img src="art/integrations.png" alt="Reelix external player and Google IMA integrations" width="100%"/>
    </td>
    <td align="center" width="33%">
      <strong>Playback State</strong><br/>
      <img src="art/playback-state.png" alt="Reelix playback state management and restoration" width="100%"/>
    </td>
  </tr>
</table>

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

Full documentation, API references, and sample usage are available at:

**[https://mehdisekoba.github.io/reelix/](https://mehdisekoba.github.io/reelix/)**

## Contributing

Bug reports, feature requests, and pull requests are welcome. Before opening an issue, please check the existing issues and provide enough information to reproduce the problem.

## License

See the repository's `LICENSE` file for license details.
