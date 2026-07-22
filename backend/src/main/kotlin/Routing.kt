package com.sneisen_tech

import com.sneisen_tech.models.*
import com.sneisen_tech.utils.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import org.jetbrains.exposed.v1.jdbc.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import io.ktor.server.request.receive
import kotlinx.serialization.SerializationException
import org.jetbrains.exposed.v1.core.*
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import java.io.File
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.http.HttpMethod
import io.ktor.http.HttpHeaders
import io.ktor.server.sessions.*
import io.ktor.server.auth.*
import at.favre.lib.crypto.bcrypt.BCrypt
import kotlinx.datetime.*
import java.security.MessageDigest

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello, World!")
        }
        get("/js/script.js") {
            call.response.header(HttpHeaders.CacheControl, "no-cache")
            call.response.header(HttpHeaders.ContentType, ContentType.Application.JavaScript.toString())
            call.respondFile(File("src/main/resources/static/script.js"))
        }

        route("/app") {
            install(CORS) {
                allowHost("localhost:5173", schemes = listOf("http"))
                allowHost("hyttebok.sneisen.tech", schemes = listOf("https"))
                // add your production frontend origin too, e.g.:
                // allowHost("yourdomain.com", schemes = listOf("https"))
                allowMethod(HttpMethod.Post)
                allowMethod(HttpMethod.Get)
                allowHeader(HttpHeaders.ContentType)
                allowCredentials = true // needed for session cookies
            }
            post("/login") {
                println("Logging in")
                val body = call.receive<LoginRequest>()
                val hash = System.getenv("ADMIN_PASSWORD_HASH") ?: error("ADMIN_PASSWORD_HASH not set")
                if (BCrypt.verifyer().verify(body.password.toCharArray(), hash).verified) {
                    call.sessions.set(UserSession(loggedInAt = Clock.System.now().epochSeconds))
                    call.respond(HttpStatusCode.OK)
                } else {
                    println("Password incorrect")
                    call.respond(HttpStatusCode.Unauthorized)
                }
            }
            authenticate("auth-session") {
                get("/is-logged-in") {
                    call.respond(HttpStatusCode.OK)
                }
                post("/logout") {
                    call.sessions.clear<UserSession>()
                    call.respond(HttpStatusCode.OK)
                }
                route("/site") {
                    get {
                        val sites = transaction {
                            Sites.selectAll().map { row ->
                                SitesResponse(
                                    id = row[Sites.id],
                                    domain = row[Sites.domain],
                                    displayName = row[Sites.displayName],
                                    createdAt = row[Sites.createdAt]
                                )
                            }
                        }
                        call.respond(sites)
                    }
                    post {
                        val body = call.receive<SiteRequest>()
                        var numberOfSameDomains: Int = 0
                        transaction {
                            //check that no site with same domain exists
                            numberOfSameDomains = Sites.selectAll()
                                .where { Sites.domain eq body.domain }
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
                            SitesResponse(
                                id = row[Sites.id],
                                domain = row[Sites.domain],
                                displayName = row[Sites.displayName],
                                createdAt = row[Sites.createdAt]
                            )
                        }
                        call.respond(HttpStatusCode.Created, response)
                    }
                    route("/{id}") {
                        get {
                            val id = call.parameters["id"] ?: run {
                                call.respond(HttpStatusCode.BadRequest, "Missing site id")
                                return@get
                            }

                            val site = transaction {
                                Sites.selectAll().where { Sites.id eq id }.singleOrNull()
                            }
                            if (site == null) {
                                call.respond(HttpStatusCode.NotFound, "Site not found")
                                return@get
                            }

                            val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
                            val last7Days = (0..6).map { today.minus(it, DateTimeUnit.DAY) }.reversed()

                            val sevenDaysAgo = Clock.System.now().epochSeconds - (7 * 24 * 60 * 60)
                            val dayExpr =
                                CustomFunction<String>(
                                    "date",
                                    TextColumnType(),
                                    Events.timestamp,
                                    stringLiteral("unixepoch")
                                )

                            val resultsByDay = transaction {
                                Events
                                    .select(dayExpr, Events.id.count())
                                    .where { (Events.siteId eq id) and (Events.timestamp greater sevenDaysAgo) }
                                    .groupBy(dayExpr)
                                    .associate { row -> row[dayExpr] to row[Events.id.count()] }
                            }

                            val visits: List<Long> = last7Days.map { date -> resultsByDay[date.toString()] ?: 0 }
                            call.respond(
                                SitesResponse(
                                    id = site[Sites.id],
                                    domain = site[Sites.domain],
                                    displayName = site[Sites.displayName],
                                    createdAt = site[Sites.createdAt],
                                    siteVisits = visits
                                )
                            )
                        }
                    }

                }
            }
        }
        route("/event") {
            install(CORS) {
                anyHost()
                allowMethod(HttpMethod.Post)
                allowHeader(HttpHeaders.ContentType)
            }
            post {
                val body = call.receive<EventRequest>()

                val site = transaction {
                    Sites.selectAll()
                        .where { Sites.id eq body.siteId }
                        .singleOrNull()
                }
                if (site == null) {
                    call.respond(HttpStatusCode.NotFound, "Site not found")
                    return@post
                }
                //what i need from request
                val ip = call.request.local.remoteAddress
                val userAgent = call.request.headers[HttpHeaders.UserAgent] ?: "Unknown User-Agent"
                val today = Clock.System.todayIn(TimeZone.UTC).toString()
                val salt = "a-string-from-a-env-var"

                val visitor = hashVisitor(ip, userAgent, body.siteId, salt, today)

                transaction {
                    Events.insert {
                        it[siteId] = body.siteId
                        it[path] = body.path
                        it[referrer] = body.referrer
                        it[visitorHash] = visitor
                        it[timestamp] = Clock.System.now().epochSeconds
                    }
                }
                call.respond(HttpStatusCode.OK)
            }
        }
    }
}