import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    sourceSets.all {
        languageSettings.optIn("androidx.compose.material3.ExperimentalMaterial3Api")
        languageSettings.optIn("kotlin.io.encoding.ExperimentalEncodingApi")
    }

    androidTarget {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.mlkit.document.scanner)
            implementation(libs.mlkit.barcode.scanning)
            implementation(libs.androidx.biometric)
            implementation(libs.androidx.fragment)
            implementation(libs.androidx.credentials)
            implementation(libs.androidx.credentials.play)
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.messaging)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }
}

android {
    namespace = "cz.multio.doklady"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "cz.multio.doklady"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 13
        versionName = "2.3.0"
    }
    buildFeatures { buildConfig = true }
    // 2.2: dvě aplikace z jednoho kódu – Doklady (stálí klienti) a Daňové přiznání (samostatný produkt, vlastní server)
    flavorDimensions += "product"
    productFlavors {
        create("doklady") {
            dimension = "product"
            applicationId = "cz.multio.doklady"
            buildConfigField("String", "SERVER_URL", "\"https://doklady.ucetnictvitabor.cz\"")
            buildConfigField("boolean", "TAX_PRODUCT", "false")
            buildConfigField("String", "APP_TITLE", "\"Doklady\"")
            buildConfigField("String", "APP_SCHEME", "\"multiodoklady\"")
            resValue("string", "app_name", "Doklady")
            manifestPlaceholders["appScheme"] = "multiodoklady"
        }
        create("priznani") {
            dimension = "product"
            applicationId = "cz.multio.priznani"
            val server = System.getenv("PRIZNANI_SERVER_URL")?.takeIf { it.isNotBlank() } ?: "https://priznani.multio.cz"
            buildConfigField("String", "SERVER_URL", "\"$server\"")
            buildConfigField("boolean", "TAX_PRODUCT", "true")
            buildConfigField("String", "APP_TITLE", "\"Daňové přiznání\"")
            buildConfigField("String", "APP_SCHEME", "\"multiopriznani\"")
            resValue("string", "app_name", "Daňové přiznání")
            manifestPlaceholders["appScheme"] = "multiopriznani"
        }
    }
    // 2.0: podpis pro Google Play – klíč jen v tajných proměnných GitHubu (KEYSTORE_*), nikdy v repozitáři
    signingConfigs {
        create("release") {
            System.getenv("KEYSTORE_FILE")?.let { path ->
                storeFile = file(path)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
    buildTypes {
        getByName("debug") {
            // ve vývoji povolit http://IP:8000 (testovací server v místní síti)
            manifestPlaceholders["cleartext"] = "true"
        }
        getByName("release") {
            manifestPlaceholders["cleartext"] = "false"
            if (System.getenv("KEYSTORE_FILE") != null) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

// 2.0: upozornění přes Firebase – jen když je v repozitáři (nebo v tajných proměnných GitHubu) google-services.json
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}
