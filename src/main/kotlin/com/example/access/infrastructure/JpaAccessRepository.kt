package com.example.access.infrastructure

import com.example.access.domain.*
import com.example.access.infrastructure.persistence.*
import org.springframework.dao.DataAccessException
import org.springframework.jdbc.CannotGetJdbcConnectionException
import org.springframework.stereotype.Repository

@Repository
class JpaAccessRepository(
    private val users: UserJpaRepository,
    private val resources: ResourceJpaRepository,
    private val permissions: PermissionJpaRepository
) : AccessRepository {
    override fun findUser(login: String): User? = safely {
        users.findByUsername(login)?.let { User(it.salt, it.passwordHash) }
    }

    override fun findResourceMaxVolume(resourcePath: String): Int? = safely {
        resources.findByPath(resourcePath)?.maxVolume
    }

    override fun hasPermission(login: String, resourcePath: String, action: Action): Boolean = safely {
        val parts = resourcePath.split(".")
        val ancestors = parts.indices.map { parts.take(it + 1).joinToString(".") }
        permissions.existsByUser_UsernameAndResource_PathInAndAction(login, ancestors, action.flag)
    }

    private inline fun <T> safely(block: () -> T): T = try {
        block()
    } catch (e: CannotGetJdbcConnectionException) {
        throw DatabaseConnectionException(e)
    } catch (e: DataAccessException) {
        throw DatabaseQueryException(e)
    }
}
