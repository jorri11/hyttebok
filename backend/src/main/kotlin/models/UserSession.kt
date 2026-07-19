package com.sneisen_tech.models

import kotlinx.serialization.Serializable

@Serializable
data class UserSession(val loggedInAt: Long)

@Serializable
data class LoginRequest(val password: String)