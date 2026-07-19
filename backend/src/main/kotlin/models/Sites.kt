package com.sneisen_tech.models

import org.jetbrains.exposed.v1.core.Table
import kotlinx.serialization.Serializable

object Sites : Table("sites") {
    val id = text("id")
    val domain = text("domain")
    val displayName = text("display_name")
    val createdAt = long("created_at")

    override val primaryKey = PrimaryKey(id)
}

@Serializable
data class SiteRequest(val domain: String, val displayName: String)

@Serializable
data class SitesResponse(
    val id: String,
    val domain: String,
    val displayName: String,
    val createdAt: Long,
    val siteVisits: List<Long>? = null
)