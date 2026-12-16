package com.example.access.infrastructure.persistence

import jakarta.persistence.*

@Entity
@Table(name = "app_user")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,
    @Column(name = "username", nullable = false, unique = true, length = 64)
    var username: String = "",
    @Column(nullable = false, length = 128)
    var salt: String = "",
    @Column(name = "password_hash", nullable = false, length = 64)
    var passwordHash: String = "",
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    var permissions: MutableList<PermissionEntity> = mutableListOf()
)

@Entity
@Table(name = "resource")
class ResourceEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,
    @Column(name = "resource_path", nullable = false, unique = true, length = 256)
    var path: String = "",
    @Column(name = "max_volume", nullable = false)
    var maxVolume: Int = 0,
    @OneToMany(mappedBy = "resource", fetch = FetchType.LAZY)
    var permissions: MutableList<PermissionEntity> = mutableListOf()
)

@Entity
@Table(name = "permission", uniqueConstraints = [UniqueConstraint(
    name = "uk_permission_user_resource_action",
    columnNames = ["user_id", "resource_id", "action"]
)])
class PermissionEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,
    @Column(nullable = false, length = 16)
    var action: String = "",
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    var user: UserEntity? = null,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_id", nullable = false)
    var resource: ResourceEntity? = null
)
