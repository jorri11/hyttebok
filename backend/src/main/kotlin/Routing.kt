package com.sneisen_tech

import com.sneisen_tech.models.Sites
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlinx.datetime.Clock

fun Application.configureRouting() {
    routing {
        get("/") {
        	transaction {	
			Sites.insert {
				it[id] = "frikkaflow"
				it[domain] = "sendertilsvalbard.no"
				it[displayName] = "Sender til Svalbard"
				it[createdAt] = Clock.System.now().epochSeconds
			}
        	}

            call.respondText("Hello, World!")
        }
    }
}