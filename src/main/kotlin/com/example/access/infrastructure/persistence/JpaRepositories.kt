package com.example.access.infrastructure.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface UserJpaRepository : JpaRepository<UserEntity, Long> {
    fun findByUsername(username: String): UserEntity?
}

interface ResourceJpaRepository : JpaRepository<ResourceEntity, Long> {
    fun findByPath(path: String): ResourceEntity?
    fun existsByPath(path: String): Boolean
}

interface PermissionJpaRepository : JpaRepository<PermissionEntity, Long> {
    fun existsByUser_UsernameAndResource_PathInAndAction(
        username: String, resourcePaths: Collection<String>, action: String
    ): Boolean
}
