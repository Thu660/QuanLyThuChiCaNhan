plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.quanlythuchicanhan"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.quanlythuchicanhan"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}


dependencies {
    // Thư viện giao diện và Activity
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)

    // Room: quản lý cơ sở dữ liệu SQLite
    implementation("androidx.room:room-runtime:2.6.1")

    // Room Compiler: tạo mã hỗ trợ Room cho Java
    annotationProcessor("androidx.room:room-compiler:2.6.1")

    // Kiểm thử
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
