
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.dokka)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ir.mehdisekoba.cutepulltorefresh"
    compileSdk = 37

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
    implementation(platform(libs.androidx.compose.bom))

    // These dependencies are exposed by the public Compose API.
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
}

mavenPublishing {
    coordinates(
        groupId = "io.github.mehdisekoba",
        artifactId = "CutePullToRefresh",
        version = "1.0.0"
    )

    pom {
        name.set("CutePullToRefresh")

        description.set(
            "A cloth-inspired pull-to-refresh component for Android built with Jetpack Compose. It provides an animated hand interaction, synchronized content movement, and configurable cloth crease effects. Android 13 and above use an AGSL RuntimeShader with RenderEffect for shader-based cloth gathering and shading, while Android 8 through Android 12 use a Canvas-based crease overlay on live content."
        )

        url.set("https://github.com/mehdisekoba/CutePullToRefresh")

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
            url.set("https://github.com/mehdisekoba/CutePullToRefresh")
            connection.set(
                "scm:git:git://github.com/mehdisekoba/CutePullToRefresh.git"
            )
            developerConnection.set(
                "scm:git:ssh://git@github.com/mehdisekoba/CutePullToRefresh.git"
            )
        }
    }

    publishToMavenCentral()
    signAllPublications()
}
