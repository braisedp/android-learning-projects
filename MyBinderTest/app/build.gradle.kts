plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.mybindertest"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.mybindertest"
        minSdk = 34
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

    buildFeatures{
        aidl = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    configurations.all{
        exclude("androidx.profileinstaller")
    }

//    sourceSets{
//        getByName("main"){
//            aidl.srcDirs("src/main/aidl")
//        }
//    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}