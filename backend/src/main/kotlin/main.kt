package com.sneisen_tech

import io.ktor.server.engine.*
import io.ktor.server.application.*
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args);
}

fun Application.configureDatabase() {
	val flyway = Flyway.configure()
    .dataSource("jdbc:sqlite:./data/hyttebok.db", null, null)
    .load();
	println("Pending migrations: ${flyway.info().pending().size}");
    val result = flyway.migrate();
    println("Migrations executed: ${result.migrationsExecuted}");

	Database.connect("jdbc:sqlite:./data/hyttebok.db?journal_mode=wal&busy_timeout=5000", driver = "org.sqlite.JDBC")
}

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json()
    }
}