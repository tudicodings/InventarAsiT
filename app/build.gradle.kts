import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val versionPropsFile = file("version.properties")
val versionProps = Properties()

val autoBuildNumber: Int = if (versionPropsFile.exists()) {
    versionProps.load(FileInputStream(versionPropsFile))
    val buildNum = (versionProps.getProperty("BUILD_NUMBER", "1").toIntOrNull() ?: 1) + 1
    versionProps.setProperty("BUILD_NUMBER", buildNum.toString())
    versionProps.store(FileOutputStream(versionPropsFile), null)
    buildNum
} else {
    versionProps.setProperty("BUILD_NUMBER", "1")
    versionProps.store(FileOutputStream(versionPropsFile), null)
    1
}

val formattedVersionName = String.format("%02d", autoBuildNumber)

android {
    namespace = "com.example.inventarasit"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.inventarasit"
        minSdk = 23
        //noinspection ExpiredTargetSdkVersion
        targetSdk = 26
        versionCode = autoBuildNumber
        versionName = formattedVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    applicationVariants.all {
        outputs.all {
            val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
            val apkName = "InventarAsiT.${dateStr}.${versionName}.apk"
            (this as com.android.build.gradle.internal.api.BaseVariantOutputImpl).outputFileName = apkName
        }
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
        @Suppress("DEPRECATION")
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    sourceSets {
        getByName("main") {
            assets {
                srcDirs("src/main/assets")
            }
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.appcompat)
    //implementation("org.postgresql:postgresql:42.7.3")
    //noinspection UseTomlInstead
    implementation("com.google.code.gson:gson:2.15.0")
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.recyclerview.v131)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)


}
