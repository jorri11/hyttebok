package com.sneisen_tech.utils

fun generateIdString(length: Int): String {
	val allowedChars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
    return CharArray(length) { allowedChars.random() }.concatToString()
}