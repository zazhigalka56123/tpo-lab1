plugins {
    kotlin("jvm") version "1.9.22"
    jacoco
    application
}

group = "com.tpo"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.junit.jupiter:junit-jupiter-params")

    implementation("org.jetbrains.lets-plot:lets-plot-kotlin-jvm:4.7.3")
    implementation("org.jetbrains.lets-plot:lets-plot-image-export:4.2.0")
    implementation("org.slf4j:slf4j-nop:2.0.16")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = true
    }
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("com.tpo.task1.ArctanVisualizationKt")
}

// ==================== JaCoCo Configuration ====================

jacoco {
    toolVersion = "0.8.11"
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }

    classDirectories.setFrom(
        files(classDirectories.files.map {
            fileTree(it) {
                exclude(
                    "**/domain/Scene.class",
                    "**/task1/ArctanVisualizationKt.class",
                )
            }
        })
    )
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.jacocoTestReport)

    violationRules {
        rule {
            limit {
                minimum = "0.80".toBigDecimal()  // Минимум 80% покрытия
            }
        }

        rule {
            element = "CLASS"
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.70".toBigDecimal()  // Минимум 70% покрытия для каждого класса
            }
            excludes = listOf(
                "com.tpo.domain.Scene",
                "com.tpo.task1.ArctanVisualizationKt",
            )
        }
    }
}

// Добавляем задачу для проверки покрытия после тестов
tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}
