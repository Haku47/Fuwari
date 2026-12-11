plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "io.github.haku47.fuwari"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.haku47.fuwari"
        minSdk = 26
        targetSdk = 35
        versionCode = 14
        versionName = "1.3.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

val generatedTransparencyDir = layout.buildDirectory.dir("generated/source/fuwariTransparency")

val generateSourceTransparency by tasks.registering {
    val rootDirFile = rootProject.projectDir
    val outDir = generatedTransparencyDir
    outputs.dir(outDir)
    outputs.upToDateWhen { false }
    doLast {
        val skipDirs = setOf(".git", ".gradle", ".kotlin", ".idea", "build", "wrapper", ".vscode")
        val trackedExts = setOf("kt", "kts", "xml", "json", "md", "pro", "properties", "toml", "txt")
        var ktLines = 0L
        var ktFiles = 0
        var totalLines = 0L
        var totalFiles = 0

        fun scan(dir: File) {
            val children = dir.listFiles() ?: return
            for (child in children) {
                if (child.isDirectory) {
                    if (child.name !in skipDirs) scan(child)
                } else {
                    val ext = child.extension.lowercase()
                    if (ext in trackedExts) {
                        val lines = child.useLines { it.count().toLong() }
                        totalFiles++
                        totalLines += lines
                        if (ext == "kt") {
                            ktFiles++
                            ktLines += lines
                        }
                    }
                }
            }
        }
        scan(rootDirFile)

        val pkgDir = outDir.get().asFile.resolve("io/github/haku47/fuwari/generated")
        pkgDir.mkdirs()
        fun fmt(n: Long): String = n.toString().reversed().chunked(3).joinToString(",").reversed()
        pkgDir.resolve("SourceTransparencyStats.kt").writeText(
            """
            package io.github.haku47.fuwari.generated

            internal object SourceTransparencyStats {
                const val KOTLIN_LINES = "${fmt(ktLines)}"
                const val KOTLIN_FILES = $ktFiles
                const val TOTAL_LINES = "${fmt(totalLines)}"
                const val TOTAL_FILES = $totalFiles
            }
            """.trimIndent() + "\n"
        )
    }
}

android.sourceSets.named("main") {
    java.srcDir(generatedTransparencyDir)
}

tasks.named("preBuild") {
    dependsOn(generateSourceTransparency)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.collections.immutable)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.profileinstaller)
    testImplementation(kotlin("test-junit"))
}
