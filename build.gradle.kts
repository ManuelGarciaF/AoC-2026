plugins {
    kotlin("jvm") version "2.4.10"
}

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks.register<JavaExec>("aoc") {
    description = "Run specific day of aoc"
    val day = providers.gradleProperty("day").getOrElse("01")
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("day${day}.MainKt")
}

dependencies {
    implementation("tools.aqua:z3-turnkey:4.14.1")
}