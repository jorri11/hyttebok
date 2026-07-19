import at.favre.lib.crypto.bcrypt.BCrypt

fun genPassHash() {
            val password = "YourWantedPassWord"
    		val hash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
    		println("your hash: ${hash}")
}