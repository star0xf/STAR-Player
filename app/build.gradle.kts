plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.star.player"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.star.player"
        minSdk = 26
        targetSdk = 34
        versionCode = 13
        versionName = "1.6.5"

        ndk {
            // من غير x86/x86_64 بتوع المحاكيات: مكتبة FFmpeg موجودة لكل
            // معمارية، وشيلهم بيصغّر الـ APK كذا ميجا من غير ما يأثر على
            // أي موبايل حقيقي (arm64 للحديث وarmeabi-v7a للقديم).
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }

        // رابط ملف update.json على HTTPS. يتظبط من gradle.properties قبل بناء النسخة اللي هتوصل للمستخدمين.
        val updateManifestUrl = (project.findProperty("starPlayerUpdateManifestUrl") as String?)
            .orEmpty()
            .trim()
        buildConfigField(
            "String",
            "UPDATE_MANIFEST_URL",
            "\"${updateManifestUrl.replace("\\", "\\\\").replace("\"", "\\\"")}\""
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Signed with the debug key so the APK installs directly (sideload).
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
        jniLibs {
            // المكتبات دي جاية جاهزة من غير رموز تصحيح أصلاً، فبنقول لأداة
            // البناء ما تحاولش تجرّدها عشان رسالة Unable to strip تختفي.
            keepDebugSymbols += setOf(
                "**/libffmpegJNI.so",
                "**/libandroidx.graphics.path.so"
            )
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation(platform("androidx.compose:compose-bom:2024.09.02"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")

    val media3 = "1.5.0"
    implementation("androidx.media3:media3-exoplayer:$media3")
    implementation("androidx.media3:media3-exoplayer-hls:$media3")
    implementation("androidx.media3:media3-exoplayer-dash:$media3")
    implementation("androidx.media3:media3-ui:$media3")
    implementation("androidx.media3:media3-session:$media3")

    // مفككات صوت FFmpeg (AC3 وE-AC3 وDTS وTrueHD) لملفات MKV اللي صوتها
    // مش بيشتغل بمفككات الموبايل. جوجل ما بتنشرش إضافة FFmpeg جاهزة،
    // فبنستخدم نسخة Jellyfin المبنية منها (رخصة GPL-3.0)، ولازم رقم
    // نسختها يطابق نسخة media3 اللي فوق بالظبط.
    implementation("org.jellyfin.media3:media3-ffmpeg-decoder:1.5.0+1")

    testImplementation("junit:junit:4.13.2")
}
