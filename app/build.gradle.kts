plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinAndroid)
    alias(libs.plugins.googleGmsGoogleServices)
}

android {
    namespace = "com.example.transact_ease"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.transact_ease"
        minSdk = 26
        targetSdk = 34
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

    // Packaging options for excluding files
    packaging {
        exclude("META-INF/io.netty.versions.properties")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.firebase.database)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.0")

    implementation("com.google.zxing:core:3.4.1")
    implementation ("com.journeyapps:zxing-android-embedded:4.3.0")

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
