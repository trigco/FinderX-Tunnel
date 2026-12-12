import java.util.Base64
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.finderx.tunnel"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.finderx.tunnel"
        minSdk = 26
        targetSdk = 36
        versionCode = 14
        versionName = "1.3.1"
    }
    signingConfigs {
        create("release") {
            val ks = file("../finderx-tunnel.jks")
            if (ks.exists()) {
                storeFile = ks
                storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
                keyAlias = "finderx-tunnel"
                keyPassword = System.getenv("KEY_PASSWORD") ?: ""
            }
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            signingConfig = signingConfigs.getByName("release")
            versionNameSuffix = "-debug"
        }
    }
    // Separate APK per ABI (his requirement): arm64-v8a and armeabi-v7a, no universal APK.
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a")
            isUniversalApk = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    testOptions { unitTests.isReturnDefaultValues = true }
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
        // libslipstream.so must be extracted to nativeLibraryDir so it can
        // be executed as a process (SlipstreamEngine).
        jniLibs { useLegacyPackaging = true }
    }
}

dependencies {
    implementation(files("libs/alphatun.aar"))
    implementation(libs.sshj)
    implementation(libs.bcprov)
    implementation(libs.slf4j.api)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.lucide)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.datastore.preferences)
    implementation("com.google.android.material:material:1.13.0")
    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
}

// Slipstream client binary (EndPositive/slipstream v0.1.1). Only linux-arm64
// and linux-x86_64 assets exist upstream — no arm32 build, so armeabi-v7a
// APKs ship without it and SlipstreamEngine reports that clearly.
// NOTE: upstream binary is glibc-dynamic; if it fails to exec on Android,
// replace this download with an NDK cross-build of the slipstream source.
val downloadSlipstream by tasks.registering {
    val out = layout.projectDirectory.file("src/main/jniLibs/arm64-v8a/libslipstream.so")
    outputs.file(out)
    doLast {
        val target = out.asFile
        target.parentFile.mkdirs()
        val assetsDir = layout.projectDirectory.dir("src/main/assets").asFile
        val b64 = assetsDir.listFiles { f -> f.name.startsWith("libslipstream.part.") }!!.sortedBy { it.name }.joinToString("") { it.readText().trim() }
        target.writeBytes(Base64.getDecoder().decode(b64))
    }
}

tasks.named("preBuild") { dependsOn(downloadSlipstream) }
