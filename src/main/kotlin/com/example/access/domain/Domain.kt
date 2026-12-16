package com.example.access.domain

object Code {
    const val OK = 0
    const val HELP = 1
    const val WRONG_PASSWORD = 2
    const val WRONG_LOGIN = 3
    const val UNKNOWN_ACTION = 4
    const val NO_ACCESS = 5
    const val NO_RESOURCE = 6
    const val BAD_FORMAT = 7
    const val VOLUME_EXCEEDED = 8
    const val DATABASE_CONNECTION_ERROR = 9
    const val DATABASE_QUERY_ERROR = 10
}

enum class Action(val flag: String) {
    READ("read"), WRITE("write"), EXECUTE("execute");

    companion object {
        fun parse(value: String): Action? = entries.firstOrNull { it.flag == value }
    }
}

data class User(val salt: String, val hash: String)

val RESOURCE_REGEX = Regex("^[A-Za-z0-9_]{1,20}(\\.[A-Za-z0-9_]{1,20})*$")

interface AccessRepository {
    fun findUser(login: String): User?
    fun findResourceMaxVolume(resourcePath: String): Int?
    fun hasPermission(login: String, resourcePath: String, action: Action): Boolean
}

class DatabaseConnectionException(cause: Throwable) : RuntimeException(cause)
class DatabaseQueryException(cause: Throwable) : RuntimeException(cause)
