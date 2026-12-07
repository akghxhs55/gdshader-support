import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.4.10"
    id("org.jetbrains.intellij.platform") version "2.18.1"
    id("org.jlleitschuh.gradle.ktlint") version "14.2.0"
}

group = "kr.jaehoyi"
version = "1.3.1"

val pluginVerifierIdeVersions =
    providers
        .gradleProperty("pluginVerifierIdeVersion")
        .map { listOf(it) }
        .getOrElse(listOf("2024.2", "latest.release"))

sourceSets {
    main {
        java.srcDirs("src/main/gen")
        kotlin.srcDirs("src/main/gen")
    }
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdeaCommunity("2024.2")
        plugin("PsiViewer", "242.4697")

        testFramework(TestFrameworkType.Platform)
    }

    intellijPlatformTesting {
        runIde {
            register("runIdeSpecific") {
                type = IntelliJPlatformType.Rider
                version = "2026.3"
                useInstaller = false
            }
        }
    }

    testImplementation("junit:junit:4.13.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.13.4")
}

intellijPlatform {
    pluginVerification {
        ides {
            pluginVerifierIdeVersions.forEach { version ->
                create(IntelliJPlatformType.Rider, version) {
                    useInstaller = false
                }
            }
        }
    }

    pluginConfiguration {
        ideaVersion {
            sinceBuild = "242"
        }

        changeNotes =
            """
            <ul>
              <li>Aligned while condition type check with Godot</li>
              <li>Added preprocessor signature validation</li>
              <li>Added missing return check</li>
              <li>Added sampler return type check</li>
              <li>Added uniform and varying type check</li>
              <li>Added switch-case validation</li>
              <li>Added `instance_index` check</li>
              <li>Added macro definition tooltip</li>
              <li>Fixed trailing comma validation</li>
              <li>Added macro supports in uniform hints (#24)</li>
              <li>Added suppression comments for all inspections (#24)</li>
              <li>Added suppression comments for syntax errors and whole files (#24)</li>
            </ul>
            """.trimIndent()
    }
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }

    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_21)
    }

    withType<Test> {
        useJUnitPlatform()
    }
}
