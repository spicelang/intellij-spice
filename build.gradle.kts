/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

import org.jetbrains.changelog.Changelog
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

fun properties(key: String) = project.findProperty(key).toString()

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        when (val platformType = properties("platformType")) {
            "IU", "IC" -> {
                create(platformType, properties("ideaVersion"))
                bundledPlugin("com.intellij.java")
                // Native debugger is not bundled in IDEA; pull it from the Marketplace so the
                // GDB debugging feature compiles and is available when running there.
                plugin("com.intellij.nativeDebug", properties("nativeDebugVersion"))
            }
            "CL" -> {
                create(platformType, properties("clionVersion"))
                // The native (GDB/LLDB) debugger is bundled with CLion.
                bundledPlugin("com.intellij.nativeDebug")
            }
            else -> throw IllegalArgumentException("Unknown IDE type: $platformType, supported types: IU, IC, CL")
        }
        testFramework(TestFrameworkType.Platform)
    }

    testImplementation("junit:junit:4.13.2")
}

plugins {
    id("java")
    kotlin("jvm") version "2.5.0"
    id("org.jetbrains.intellij.platform") version "2.20.1"
    id("org.jetbrains.changelog") version "2.5.0"
}

group = properties("pluginGroup")
version = properties("pluginVersion")

sourceSets["main"].java.srcDirs("src/main/antlr")
sourceSets["main"].java.srcDirs("src/main/gen")

// Configure project's dependencies
repositories {
    mavenCentral()
}

// Configure Gradle IntelliJ Plugin - read more: https://github.com/JetBrains/gradle-intellij-plugin
intellijPlatform {
    val platformType = properties("platformType")

    // Skip the searchable options index. Switching it off here, instead of on the task, also skips the tasks, that pack the
    // index into the jar. They would fail on the missing index, as soon as plugin.xml declares a settings page.
    buildSearchableOptions = false

    // Both are only needed to release. The release workflow takes the values from the secrets of the repository
    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
    }

    pluginConfiguration {
        val platformVersion = when (platformType) {
            "IU", "IC" -> properties("ideaVersion")
            "CL"       -> properties("clionVersion")
            else       -> throw IllegalArgumentException("Unknown IDE type: $platformType, supported types: IU, IC, CL")
        }

        name.set(properties("pluginName"))
        version = platformVersion
    }
}

// Configure Gradle Changelog Plugin - read more: https://github.com/JetBrains/gradle-changelog-plugin
changelog {
    version.set(properties("pluginVersion"))
    groups.set(emptyList())
}

tasks {
    // Set the JVM compatibility versions
    properties("javaVersion").let {
        withType<JavaCompile> {
            sourceCompatibility = it
            targetCompatibility = it
        }
        withType<KotlinCompile> {
            compilerOptions.jvmTarget.set(JvmTarget.fromTarget(it))
        }
    }

    runIde {
        maxHeapSize = "2g"
    }

    wrapper {
        gradleVersion = properties("gradleVersion")
    }

    // The parsing test reads the standard library of the compiler, so changes there have to run the tests again
    test {
        inputs.files(fileTree(System.getenv("SPICE_STD_DIR") ?: "../spice/std") { include("**/*.spice") })
            .withPropertyName("spiceStd")
            .withPathSensitivity(PathSensitivity.RELATIVE)
    }

    patchPluginXml {
        version = properties("pluginVersion")
        sinceBuild.set(properties("pluginSinceBuild"))
        untilBuild.set(properties("pluginUntilBuild"))

        // Get the latest available change notes from the changelog file
        changeNotes.set(provider {
            changelog.renderItem(changelog.run {
                getOrNull(properties("pluginVersion")) ?: getLatest()
            }, Changelog.OutputType.HTML)
        })
    }
}

dependencies {
    implementation(kotlin("stdlib-jdk8"))
}