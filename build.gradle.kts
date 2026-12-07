buildscript {
    configurations["classpath"].resolutionStrategy.activateDependencyLocking()
}

plugins {
    kotlin("jvm") version "2.0.21"
    application
    jacoco
    id("io.gitlab.arturbosch.detekt") version "1.23.7"
}

group = "cn.nuist.softwaretools"
version = "1.0.0"

kotlin { jvmToolchain(17) }

dependencies {
    detektPlugins("io.gitlab.arturbosch.detekt:detekt-formatting:1.23.7")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.18.2")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.3")
}

application { mainClass.set("cn.nuist.equipment.MainKt") }

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

jacoco { toolVersion = "0.8.12" }
tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports { xml.required.set(true); html.required.set(true) }
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(files("config/detekt/detekt.yml"))
    reports {
        html.required.set(true)
        xml.required.set(true)
        txt.required.set(false)
    }
}

tasks.check { dependsOn(tasks.detekt) }
dependencyLocking { lockAllConfigurations() }
