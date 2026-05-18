
plugins {
    kotlin("jvm") version "1.9.23"
    application
    kotlin("plugin.serialization") version "1.9.23"
}

group = "com.glistenglow"
version = "1.0.0-SNAPSHOT"

application {
    mainClass.set("com.glistenglow.MainKt")
}

kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
}

val ktor_version = "2.3.11"
val logback_version = "1.4.14"

dependencies {
    implementation("io.ktor:ktor-server-core-jvm:${ktor_version}")
    implementation("io.ktor:ktor-server-netty-jvm:${ktor_version}")

    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:${ktor_version}")
    implementation("io.ktor:ktor-server-content-negotiation-jvm:${ktor_version}")

    implementation("io.ktor:ktor-server-status-pages-jvm:${ktor_version}")

    implementation("ch.qos.logback:logback-classic:${logback_version}")

    testImplementation("io.ktor:ktor-server-tests-jvm:${ktor_version}")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit")
}
