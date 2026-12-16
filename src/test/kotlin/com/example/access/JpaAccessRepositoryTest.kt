package com.example.access

import com.example.access.domain.Action
import com.example.access.infrastructure.JpaAccessRepository
import com.example.access.infrastructure.persistence.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import

@DataJpaTest(properties = [
    "spring.datasource.url=jdbc:h2:mem:lab8test;DB_CLOSE_DELAY=-1;MODE=LEGACY",
    "spring.jpa.hibernate.ddl-auto=validate",
    "spring.flyway.enabled=true"
])
@Import(JpaAccessRepository::class)
class JpaAccessRepositoryTest @Autowired constructor(
    private val accessRepository: JpaAccessRepository,
    private val users: UserJpaRepository,
    private val resources: ResourceJpaRepository,
    private val permissions: PermissionJpaRepository
) {
    @Test
    fun shouldApplyFlywayMigrationsAndLoadSeedUsers() {
        assertNotNull(users.findByUsername("alice"))
        assertNotNull(users.findByUsername("bob"))
    }

    @Test
    fun shouldFindResourceVolumeThroughJpaRepository() {
        assertEquals(20, accessRepository.findResourceMaxVolume("A.B.C"))
        assertNull(accessRepository.findResourceMaxVolume("missing"))
    }

    @Test
    fun shouldCheckDirectAndInheritedPermissions() {
        assertTrue(accessRepository.hasPermission("alice", "A.B.C", Action.READ))
        assertTrue(accessRepository.hasPermission("alice", "A.B.C", Action.EXECUTE))
        assertFalse(accessRepository.hasPermission("bob", "A.B.C", Action.WRITE))
    }
}
