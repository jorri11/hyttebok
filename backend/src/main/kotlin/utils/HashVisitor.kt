package com.sneisen_tech.utils

import java.security.MessageDigest

fun hashVisitor(ip: String, userAgent: String, siteId: String, salt: String, date: String): String {
    val input = "$ip|$userAgent|$siteId|$salt|$date"
    val digest = MessageDigest.getInstance("SHA-256")
    val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
    return hashBytes.joinToString("") { "%02x".format(it) }  // hex string
}