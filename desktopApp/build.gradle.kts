import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvm()

    sourceSets {
        val jvmMain by getting {
            dependencies {
                implementation(project(":shared"))
                implementation(compose.desktop.currentOs)
                implementation(libs.koin.core)
                implementation(libs.koin.compose)
                implementation(libs.koin.compose.viewmodel)
            }
        }
    }
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.reader(Charsets.UTF_8).use { load(it) }
    }
}

compose.desktop {
    application {
        mainClass = "br.com.robsonlima.chatgpt.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "KmpChatGptClone"
            packageVersion = "1.0.0"
            description = "ChatGPT Clone built with Kotlin Multiplatform"
            vendor = "Robson Vargas"
            linux { menuGroup = "Development" }
            windows { menuGroup = "Development" }
            macOS { bundleID = "br.com.robsonlima.chatgpt" }
        }
    }
}

tasks.withType<JavaExec>().configureEach {
    val apiKey = localProperties.getProperty("OPENAI_API_KEY")
        ?: System.getenv("OPENAI_API_KEY")
        .orEmpty()
    if (apiKey.isNotEmpty()) {
        environment("OPENAI_API_KEY", apiKey)
    }
}
