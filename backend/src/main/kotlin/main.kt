package com.sneisen_tech

import io.ktor.server.engine.*
import io.ktor.server.application.*
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.forwardedheaders.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.sessions.*
import io.ktor.server.auth.*
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.util.hex
import com.sneisen_tech.models.UserSession
import java.security.SecureRandom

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

// Behind Coolify's reverse proxy every request comes from the proxy's IP.
// The proxy appends the real client IP as the last X-Forwarded-For entry; earlier entries can be spoofed by the client.
fun Application.configureForwardedHeaders() {
    install(XForwardedHeaders) {
        useLastProxy()
    }
}

fun Application.configureSecurity() {
    install(Sessions) {
        cookie<UserSession>("HYTTEBOK_SESSION") {
            cookie.httpOnly = true
            cookie.maxAgeInSeconds = 60 * 60 * 24 * 30
            cookie.secure = true
            val encryptKey = System.getenv("SESSION_ENCRYPT_KEY") ?: error("SESSION_ENCRYPT_KEY env var not set")
			val signKey = System.getenv("SESSION_SIGN_KEY") ?: error("SESSION_SIGN_KEY env var not set")
			transform(
            SessionTransportTransformerEncrypt(
                hex(encryptKey),
                hex(signKey),
                ivGenerator = { SecureRandom().generateSeed(16) }
            )
        )
        }
    }

    install(Authentication) {
        session<UserSession>("auth-session") {
            validate { session -> session }
            challenge { call.respond(HttpStatusCode.Unauthorized) }
        }
    }
}