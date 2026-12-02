plugins {
    java
    jacoco
}

val junitVersion: String by rootProject.extra
val assertjVersion: String by rootProject.extra
val allureVersion: String by rootProject.extra
val stebzVersion: String by rootProject.extra
val lombokVersion: String by rootProject.extra
val slf4jVersion: String by rootProject.extra
val aspectjVersion: String by rootProject.extra
val datafakerVersion: String by rootProject.extra

configurations {
    create("agent")
}

dependencies {
    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")

    testImplementation(platform("org.junit:junit-bom:$junitVersion"))
    testImplementation(platform("io.qameta.allure:allure-bom:$allureVersion"))
    testImplementation(platform("org.stebz:stebz-bom:$stebzVersion"))

    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core:$assertjVersion")
    testImplementation("org.stebz:stebz-aaa")
    testImplementation("org.stebz:stebz-allure")
    testImplementation("io.qameta.allure:allure-junit5")
    testImplementation("net.datafaker:datafaker:$datafakerVersion")
    testRuntimeOnly("org.slf4j:slf4j-simple:$slf4jVersion")

    add("agent", "org.aspectj:aspectjweaver:$aspectjVersion")
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport)
    jvmArgumentProviders.add(CommandLineArgumentProvider {
        listOf("-javaagent:${configurations["agent"].singleFile.absolutePath}")
    })
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(true)
    }
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.jacocoTestReport)
    violationRules {
        rule {
            limit {
                counter = "INSTRUCTION"
                minimum = "1.0".toBigDecimal()
            }
            limit {
                counter = "BRANCH"
                minimum = "1.0".toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}
