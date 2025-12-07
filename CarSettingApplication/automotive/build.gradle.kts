plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.carsettingapplication"
    compileSdk = 34

    compileOptions {
        encoding = "UTF-8"
    }
    signingConfigs {
        signingConfigs {
            create("release") {
                storeFile = file("platform.keystore") // 指定 keystore 文件路径
                storePassword = "123456" // keystore 密码
                keyAlias = "platform" // keystore 中的 key 别名
                keyPassword = "123456" // key 的密码
            }
        }
    }

    defaultConfig {
        applicationId = "com.example.carsettingapplication"
        minSdk = 34
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures{
        aidl = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    compileOnly(files("libs/classes.jar"))
    testImplementation(libs.junit)
    implementation (libs.kotlin.stdlib)
    implementation (libs.kotlin.stdlib.jdk8)
    implementation(libs.preference)
    implementation (libs.core)
    implementation (libs.appcompat.v161)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}