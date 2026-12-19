
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(ktorLibs.plugins.ktor)
	kotlin("plugin.serialization") version "2.4.0"
}

group = "com.sneisen_tech"
version = "1.0.0-SNAPSHOT"

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

kotlin {
    jvmToolchain(21)
}
tasks.shadowJar {
	duplicatesStrategy = DuplicatesStrategy.INCLUDE
	mergeServiceFiles()
}
dependencies {
    implementation(ktorLibs.server.contentNegotiation)
    implementation(ktorLibs.serialization.kotlinx.json)
	implementation("org.jetbrains.exposed:exposed-core:1.0.0")
    implementation("org.jetbrains.exposed:exposed-jdbc:1.0.0")
    implementation("org.jetbrains.exposed:exposed-dao:1.0.0")
    implementation("org.flywaydb:flyway-core:12.10.0")
    implementation("org.flywaydb:flyway-database-nc-sqlite:12.10.0")
    implementation("org.xerial:sqlite-jdbc:3.47.0.0")
    implementation(ktorLibs.server.config.yaml)
    implementation(ktorLibs.server.core)
    implementation(ktorLibs.server.netty)
    implementation(libs.logback.classic)
	implementation("io.ktor:ktor-server-cors:3.5.0")
	implementation("io.ktor:ktor-server-forwarded-header:3.5.0")
	implementation("at.favre.lib:bcrypt:0.10.2")
	implementation(ktorLibs.server.sessions)
	implementation(ktorLibs.server.auth)

    testImplementation(kotlin("test"))
    testImplementation(ktorLibs.server.testHost)
}
