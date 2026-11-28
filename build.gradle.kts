import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    kotlin("jvm") version "2.0.21"
    application
    jacoco
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
    id("com.gradleup.shadow") version "8.3.5"
}

group = "com.expenseledger"
version = "1.0.1"

repositories {
    mavenCentral()
}

dependencyLocking {
    lockAllConfigurations()
}

dependencies {
    implementation("org.xerial:sqlite-jdbc:3.47.2.0")
    implementation("org.slf4j:slf4j-nop:2.0.16")

    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

application {
    mainClass.set("com.expenseledger.MainKt")
}

val hasNonAsciiProjectPath = projectDir.absolutePath.any { it.code > 127 }
val portableTestRoot = File(System.getProperty("java.io.tmpdir"), "expense-ledger-test-classes")
val portableMainClasses = tasks.register<Jar>("portableMainClasses") {
    from(sourceSets.main.get().output)
    archiveFileName.set("main.jar")
    destinationDirectory.set(File(portableTestRoot, "main"))
}
val portableTestClasses = tasks.register<Jar>("portableTestClasses") {
    from(sourceSets.test.get().output)
    archiveFileName.set("test.jar")
    destinationDirectory.set(File(portableTestRoot, "test"))
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
    if (hasNonAsciiProjectPath) {
        dependsOn(portableMainClasses, portableTestClasses)
        classpath = files(
            portableMainClasses.flatMap { it.archiveFile },
            portableTestClasses.flatMap { it.archiveFile },
        ) + configurations.testRuntimeClasspath.get()
    }
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = TestExceptionFormat.FULL
    }
}

jacoco {
    toolVersion = "0.8.12"
}

tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }
}

tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    dependsOn(tasks.test)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(files("$projectDir/config/detekt/detekt.yml"))
    parallel = true
}

tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
    reports {
        html.required.set(true)
        xml.required.set(true)
        txt.required.set(true)
        sarif.required.set(false)
    }
}

tasks.named<ShadowJar>("shadowJar") {
    archiveBaseName.set("expense-ledger")
    archiveClassifier.set("all")
    mergeServiceFiles()
    manifest {
        attributes["Main-Class"] = "com.expenseledger.MainKt"
    }
}

tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.check {
    dependsOn(tasks.named("jacocoTestCoverageVerification"))
    dependsOn(tasks.detekt)
}
