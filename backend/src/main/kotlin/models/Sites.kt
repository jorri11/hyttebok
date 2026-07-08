package com.sneisen_tech.models

import org.jetbrains.exposed.v1.core.Table

object Sites: Table("sites") {
	val id = text("id")
	val domain = text("domain")
	val displayName = text("display_name")
	val createdAt = long("created_at")

	override val primaryKey = PrimaryKey(id)
}