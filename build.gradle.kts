buildscript {
    val kotlinVersion: String by extra("2.2.20")
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:9.5.3")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion")
        classpath("org.jetbrains.kotlin:compose-compiler-gradle-plugin:$kotlinVersion")
    }
}

plugins {
    id("com.android.application") version "9.5.3" apply false
}

tasks.register<Delete>("clean") {
    description = "Clean building directory"
    delete(rootProject.layout.buildDirectory)
}
