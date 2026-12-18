import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins {
    java
    checkstyle
    id("com.diffplug.spotless") version "8.12.0"
}

group = "com.juiceshop"
version = "1.0.0"
description = "UI test automation for OWASP Juice Shop: Playwright Java, JUnit 6, Allure."

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation(platform("io.qameta.allure:allure-bom:3.2.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.junit.platform:junit-platform-launcher")
    testImplementation("io.qameta.allure:allure-jupiter")
    testImplementation("com.microsoft.playwright:playwright:1.66.0")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events(TestLogEvent.FAILED, TestLogEvent.SKIPPED)
        exceptionFormat = TestExceptionFormat.FULL
    }
}

tasks.withType<Test>().configureEach {
    outputs.doNotCacheIf(
        "Allure results must be regenerated on every test execution"
    ) { true }
}

tasks.register<Test>("businessTests") {
    group = "verification"
    description = "Runs the business quality suite (every scenario except ru-compliance observations)."
    classpath = sourceSets["test"].runtimeClasspath
    testClassesDirs = sourceSets["test"].output.classesDirs
    useJUnitPlatform {
        excludeTags("ru-compliance")
    }
}

tasks.register<Test>("quickTest") {
    group = "verification"
    description = "Runs framework unit tests that need no running application."
    classpath = sourceSets["test"].runtimeClasspath
    testClassesDirs = sourceSets["test"].output.classesDirs
    useJUnitPlatform {
        includeTags("unit")
    }
}

tasks.register<JavaExec>("installBrowsers") {
    group = "setup"
    description = "Downloads the Playwright browser binaries."
    mainClass = "com.microsoft.playwright.CLI"
    classpath = sourceSets["test"].runtimeClasspath
    args("install", "chromium")
}

checkstyle {
    toolVersion = "14.5.0"
}

spotless {
    java {
        googleJavaFormat("1.36.1")
        removeUnusedImports()
    }
}
