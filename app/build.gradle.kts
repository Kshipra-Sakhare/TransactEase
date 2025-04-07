plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinAndroid)
}

android {
    namespace = "com.example.transact_ease"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.transact_ease"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        viewBinding = true
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/io.netty.versions.properties",
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/LICENSE.md",
                "META-INF/license.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/NOTICE.md",
                "META-INF/notice.txt",
                "META-INF/ASL2.0",
                "META-INF/*.kotlin_module",
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
                "META-INF/*"
            )
        }
    }

    sourceSets {
        getByName("main") {
            assets.srcDirs("src/main/assets")
        }
    }

    aaptOptions {
        noCompress.add("json")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.core)
    implementation(libs.androidx.ui.graphics.android)
    implementation(libs.firebase.firestore.ktx)
    implementation(libs.androidx.core.i18n)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)

    implementation(libs.core)
    implementation (libs.zxing.android.embedded)
    implementation (libs.play.services.auth)
    implementation (libs.material.v170)

    implementation(libs.stripe.android)
    implementation(libs.github.mpandroidchart)

    implementation(libs.android.mail)

    implementation(libs.android.activation)

    implementation ("com.github.PhilJay:MPAndroidChart:v3.1.0")
    implementation ("androidx.cardview:cardview:1.0.0")
    implementation ("com.google.mlkit:translate:17.0.2")

    implementation ("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")
    implementation ("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")


    // implementation("com.google.android.gms:play-services-nfc:18.0.0") // Uncomment if needed

//    implementation("io.ktor:ktor-server-core:2.0.0")
//    implementation("io.ktor:ktor-server-netty:2.0.0")
//    implementation("io.ktor:ktor-server-auth:2.0.0")
//    implementation("io.ktor:ktor-server-auth-jwt:2.0.0")
//    implementation("org.jetbrains.exposed:exposed-core:0.37.3")
//    implementation("org.jetbrains.exposed:exposed-dao:0.37.3")
//    implementation("org.jetbrains.exposed:exposed-jdbc:0.37.3")
//    implementation("org.postgresql:postgresql:42.2.5")
//    implementation("org.mindrot:jbcrypt:0.4")
}
