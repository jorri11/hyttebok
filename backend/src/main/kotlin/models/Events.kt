package com.sneisen_tech.models

import org.jetbrains.exposed.v1.core.Table
import kotlinx.serialization.Serializable

object Events: Table("events") {
	val id = integer("id").autoIncrement()
	val siteId = text("site_id")
	val path = text("path")
	val referrer = text("referrer").nullable()
	val visitorHash = text("visitor_hash")
	val timestamp = long("ts")
}

@Serializable
data class EventRequest(val siteId: String, val path: String, val referrer: String?)