plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "es.ugr.dss.dssshop"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "es.ugr.dss.dssshop"
        minSdk = 35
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
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.google.android.gms:play-services-maps:19.0.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")

}

// ---------------------------------------------------------------------------
// Ejecuta "adb reverse tcp:8080 tcp:8080" automaticamente en cada compilacion,
// para que el móvil físico llegue al servidor Spring Boot por el cable USB
// en mi caso por temas de imcopatividad de tarjeta grafica es necesario.
// ---------------------------------------------------------------------------
val adbPath = androidComponents.sdkComponents.adb.map { it.asFile.absolutePath }

tasks.register("adbReverse") {
    group = "dssshop"
    description = "adb reverse tcp:8080 tcp:8080 en todos los dispositivos conectados"
    val adb = adbPath

    doLast {
        try {
            val exe = adb.get()
            val devices = ProcessBuilder(exe, "devices")
                .redirectErrorStream(true).start()
                .inputStream.bufferedReader().readLines()
                .drop(1)
                .map { it.trim() }
                .filter { it.endsWith("device") }
                .map { it.split(Regex("\\s+"))[0] }

            if (devices.isEmpty()) {
                logger.lifecycle("adbReverse: no hay dispositivos conectados")
                return@doLast
            }
            for (serial in devices) {
                val p = ProcessBuilder(exe, "-s", serial, "reverse", "tcp:8080", "tcp:8080")
                    .redirectErrorStream(true).start()
                val out = p.inputStream.bufferedReader().readText().trim()
                p.waitFor()
                logger.lifecycle("adbReverse [$serial]: " + if (p.exitValue() == 0) "OK" else out)
            }
        } catch (e: Exception) {
            logger.warn("adbReverse: no se pudo ejecutar adb (${e.message})")
        }
    }
}

//Se ejecuta antes de cada compilacion
tasks.named("preBuild") { dependsOn("adbReverse") }