# CutePullToRefresh

A playful, cloth-inspired pull-to-refresh component for Android built with Jetpack Compose.

CutePullToRefresh creates an interactive hand-and-cloth refresh experience. When the user pulls down, the content follows the gesture while an animated hand appears, moves between different poses, grabs the cloth, and pulls it upward.

The cloth effect adapts to the Android version, combining an AGSL RuntimeShader on Android 13 and above with a lightweight crease-overlay fallback on earlier supported versions.

## Preview

<p align="center">
  <img src="art/ui.gif" width="720" alt="CutePullToRefresh animation preview" />
</p>

## Features

- `CutePullToRefreshBox` Compose container.
- Vertical pull gestures handled through nested scrolling.
- Content movement synchronized with the pull distance.
- Animated hand poses: center, left, right, and fist.
- Animated cloth pinching and crease effects.
- Configurable cloth color, shadow color, highlight color, and shading intensities.
- Configurable trigger threshold, maximum pull distance, drag multiplier, and hand size.
- Adaptive cloth rendering:
  - **Android 13 (API 33) and above:** AGSL `RuntimeShader` with `RenderEffect`.
  - **Android 8–12 (API 26–32):** Canvas-based crease-overlay fallback.
- Hand image assets are bundled with the library.

## Requirements

- Android 8.0 (API 26) or later.
- Jetpack Compose.
- Java 17 toolchain for building the library.

Library configuration:

| Setting | Value |
|---|---|
| Minimum SDK | API 26 |
| Compile SDK | API 37 |
| Java source compatibility | Java 17 |
| Java target compatibility | Java 17 |

## Installation

Add Maven Central to the repositories in your project-level `settings.gradle.kts` file.

If your project already has a `dependencyResolutionManagement` block, add `mavenCentral()` to its existing repositories:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

Add the library dependency to your app-level `build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.mehdisekoba:CutePullToRefresh:1.0.0")
}
```

> **Publication status:** These coordinates are configured for the planned `1.0.0` Maven Central release. The dependency can be resolved from Maven Central after the release has been successfully published and synchronized.

## Usage

Place your scrollable content inside `CutePullToRefreshBox`.

The caller controls the refresh operation through `isRefreshing` and `onRefresh`. Keep `isRefreshing` true while your data-loading operation is active, then set it back to false when the operation finishes.

```kotlin
@Composable
fun FeedScreen(
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    val refreshState = rememberCutePullToRefreshState()

    CutePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = refreshState,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(count = 20) { index ->
                BasicText(
                    text = "Item ${index + 1}",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
```

### Imports

```kotlin
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import ir.mehdisekoba.cutepulltorefresh.api.CutePullToRefreshBox
import ir.mehdisekoba.cutepulltorefresh.api.rememberCutePullToRefreshState
```

The example uses `isRefreshing` and `onRefresh` as parameters so that refresh state and data loading remain under the control of the host application.

## Customization

Customize the pull interaction through `CutePullToRefreshConfig` and the cloth appearance through `CuteClothStyle`.

```kotlin
val refreshConfig = remember {
    CutePullToRefreshDefaults.config(
        triggerThreshold = 155.dp,
        maxPullDistance = 220.dp,
        dragMultiplier = 0.55f,
        handSize = 36.dp,
        clothStyle = CutePullToRefreshDefaults.clothStyle(
            clothColor = Color(0xFFFAFAFA),
            shadowColor = Color(0xFF9E9E9E),
            highlightColor = Color(0xFFEEEEEE),
            shadowIntensity = 0.32f,
            highlightIntensity = 0.22f
        )
    )
}

val refreshState = rememberCutePullToRefreshState(refreshConfig)

CutePullToRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = onRefresh,
    config = refreshConfig,
    state = refreshState
) {
    // Place your scrollable Compose content here.
}
```

### CutePullToRefreshConfig

| Parameter | Default | Description |
|---|---:|---|
| `triggerThreshold` | `155.dp` | Pull distance required to trigger the refresh sequence. |
| `maxPullDistance` | `220.dp` | Maximum allowed pull distance. |
| `dragMultiplier` | `0.55f` | Multiplier applied to the vertical drag delta. |
| `handSize` | `36.dp` | Wrist width used to scale the hand poses. |
| `clothStyle` | `CuteClothStyle()` | Configuration for cloth colors and shading. |

### CuteClothStyle

| Parameter | Default | Description |
|---|---|---|
| `clothColor` | `Color(0xFFF6F6F6)` | Base cloth color. |
| `shadowColor` | `Color(0xFF000000)` | Color used for crease shadows. |
| `highlightColor` | `Color(0xFFFFFFFF)` | Color used for crease highlights. |
| `shadowIntensity` | `0.18f` | Shadow intensity. Valid range: `0f..1f`. |
| `highlightIntensity` | `0.08f` | Highlight intensity. Valid range: `0f..1f`. |

### Configuration Constraints

- `triggerThreshold` must be greater than zero.
- `maxPullDistance` must be greater than or equal to `triggerThreshold`.
- `dragMultiplier` must be within `0.1f..1f`.
- `handSize` must be greater than zero.
- `shadowIntensity` and `highlightIntensity` must be within `0f..1f`.

Invalid configuration values are rejected through Kotlin `require` checks.

## Refresh State

`CutePullToRefreshState` exposes the current animation phase and pull progress.

The `phase` property uses the `RefreshPhase` enum.

| Phase | Description |
|---|---|
| `IDLE` | No pull gesture or refresh animation is active. |
| `PULLING` | The user is pulling the content downward. |
| `SEARCHING` | The hand moves between its left, center, and right poses. |
| `GRABBING` | The hand closes into a fist and grabs the cloth. |
| `PULLING_UP` | The hand pulls upward while the content returns to its original position. |

The state also exposes:

- `phase`: Current refresh animation phase.
- `pullProgress`: Pull progress normalized to the range `0f..1.5f`.

Example:

```kotlin
val currentPhase = refreshState.phase
val currentProgress = refreshState.pullProgress
```

Import the phase enum when you need to compare individual phases:

```kotlin
import ir.mehdisekoba.cutepulltorefresh.model.RefreshPhase
```

## Rendering Behavior

CutePullToRefresh selects its cloth rendering implementation according to the Android version.

### Android 13 and Above (API 33+)

Uses Android's AGSL `RuntimeShader` through `RenderEffect`.

The shader draws crease shading and highlights around the grab point and applies a subtle gathering effect to the sampled content.

### Android 8–12 (API 26–32)

Uses a Canvas-based crease-overlay fallback.

The fallback draws crease shadows and highlights over the live content. It does not capture the content into a bitmap or apply the shader-based content gathering effect.

This fallback provides a visual crease effect rather than the same shader rendering available on Android 13 and above.
## ❤️ Support This Project

**[Library Name]** is an independently developed open-source project. Every improvement takes time and effort, from design and implementation to testing, documentation, and maintenance.

If you find this library useful in your projects, please consider supporting its continued development.

Your sponsorship helps me dedicate more time to:

- Developing new features and improvements.
- Maintaining compatibility with the latest Android and Kotlin releases.
- Fixing bugs and improving stability.
- Maintaining compatibility with related frameworks and dependencies.
- Improving documentation and developer experience.

Every contribution, no matter the size, is genuinely appreciated and makes a difference in keeping this project active and growing.

If you would like to support my work, you can do so here:

**[☕ Support Development](https://reymit.ir/donationmehdi)**

Thank you for using this library and supporting independent open-source development!

**Mehdi Sekoba**
## License

The project license and the corresponding `LICENSE` file will be included with the release.
