package com.sneisen_tech

import com.sneisen_tech.models.*
import com.sneisen_tech.utils.generateIdString
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import org.jetbrains.exposed.v1.jdbc.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlinx.datetime.Clock
import io.ktor.server.request.receive
import kotlinx.serialization.SerializationException
import org.jetbrains.exposed.v1.core.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello, World!")
        }
        route("/site") {
         post {
         	val body = call.receive<SiteRequest>()
         	var numberOfSameDomains: Int = 0
         	transaction {	
        	//check that no site with same domain exists
        	numberOfSameDomains = Sites.selectAll()
        		.where { Sites.domain eq body.domain}
        		.count().toInt()
         	}
         	
         	if (numberOfSameDomains > 0) {
         		call.respond(HttpStatusCode.Conflict, "A site with this domain already exists")
         		return@post
         	}
        
         	val response = transaction {
         		val row = Sites.insertReturning {
         			it[id] = generateIdString(8)
         			it[domain] = body.domain
         			it[displayName] = body.displayName
         			it[createdAt] = Clock.System.now().epochSeconds
         		}.single();
         		SiteResponse(
         			id = row[Sites.id],
                    domain = row[Sites.domain],
                    displayName = row[Sites.displayName],
                    createdAt = row[Sites.createdAt]
         		)
         	}
         		call.respond(HttpStatusCode.Created, response)
        	}   
        }
    }
}