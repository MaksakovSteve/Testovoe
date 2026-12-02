plugins {
    base
}

allprojects {
    group = "ru.qa.testovoe"
    version = "1.0.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

// версии стека adv-361
extra["junitVersion"] = "6.1.0"
extra["assertjVersion"] = "3.27.7"
extra["restAssuredVersion"] = "6.0.0"
extra["jackson2Version"] = "2.22.2"
extra["jsonPathVersion"] = "3.0.0"
extra["jsonUnitVersion"] = "5.1.1"
extra["allureVersion"] = "2.34.0"
extra["stebzVersion"] = "1.13"
extra["lombokVersion"] = "1.18.42"
extra["slf4jVersion"] = "2.0.18"
extra["aspectjVersion"] = "1.9.25.1"
extra["awaitilityVersion"] = "4.3.0"
extra["datafakerVersion"] = "2.4.3"
extra["cucumberVersion"] = "7.22.1"
extra["wiremockVersion"] = "3.10.0"

subprojects {
    apply(plugin = "java")

    the<JavaPluginExtension>().apply {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(17)
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        systemProperty(
            "allure.results.directory",
            layout.buildDirectory.dir("allure-results").get().asFile.absolutePath
        )
    }
}
