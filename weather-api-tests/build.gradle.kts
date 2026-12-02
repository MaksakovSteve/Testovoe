plugins {
    java
    id("io.qameta.allure") version "2.12.0"
}

val junitVersion: String by rootProject.extra
val assertjVersion: String by rootProject.extra
val restAssuredVersion: String by rootProject.extra
val jackson2Version: String by rootProject.extra
val jsonPathVersion: String by rootProject.extra
val jsonUnitVersion: String by rootProject.extra
val allureVersion: String by rootProject.extra
val slf4jVersion: String by rootProject.extra
val aspectjVersion: String by rootProject.extra
val awaitilityVersion: String by rootProject.extra
val cucumberVersion: String by rootProject.extra
val wiremockVersion: String by rootProject.extra

configurations {
    create("agent")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:$junitVersion"))
    testImplementation(platform("io.qameta.allure:allure-bom:$allureVersion"))
    testImplementation(platform("com.fasterxml.jackson:jackson-bom:$jackson2Version"))

    testImplementation("io.cucumber:cucumber-java:$cucumberVersion")
    testImplementation("io.cucumber:cucumber-junit-platform-engine:$cucumberVersion")
    testImplementation("org.junit.platform:junit-platform-suite")
    testImplementation("org.junit.jupiter:junit-jupiter")

    testImplementation("org.wiremock:wiremock:$wiremockVersion")
    testImplementation("io.rest-assured:rest-assured:$restAssuredVersion")
    testImplementation("com.fasterxml.jackson.core:jackson-databind")
    testImplementation("com.jayway.jsonpath:json-path:$jsonPathVersion")
    testImplementation("net.javacrumbs.json-unit:json-unit-assertj:$jsonUnitVersion")
    testImplementation("org.assertj:assertj-core:$assertjVersion")
    testImplementation("org.awaitility:awaitility:$awaitilityVersion")

    testImplementation("io.qameta.allure:allure-cucumber7-jvm")
    testImplementation("io.qameta.allure:allure-rest-assured")

    testRuntimeOnly("org.slf4j:slf4j-simple:$slf4jVersion")

    add("agent", "org.aspectj:aspectjweaver:$aspectjVersion")
}

allure {
    version.set(allureVersion)
    adapter {
        autoconfigure.set(false)
        aspectjWeaver.set(false)
    }
}

tasks.test {
    jvmArgumentProviders.add(CommandLineArgumentProvider {
        listOf("-javaagent:${configurations["agent"].singleFile.absolutePath}")
    })
    systemProperty("cucumber.junit-platform.naming-strategy", "long")
}
