package com.example.access

import com.example.access.application.AccessService
import com.example.access.application.PasswordHasher
import com.example.access.domain.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

private class FakeRepository : AccessRepository {
    private val users = mapOf(
        "alice" to User("s4lt_alice", "e723c99012295153f1d2fc5f95e22a674900f0ce4c9f288253e4bcbcb7fe9c9a"),
        "bob" to User("b0b_s4lt", "7ec1d3b142fdc59c5821a0215bf24d75242e8f5b7820776802d9c3ff0566eca9")
    )
    private val resources = mapOf("A" to 100, "A.B" to 50, "A.B.C" to 20, "A.D" to 80, "X" to 10, "X.Y" to 5)
    private val permissions = listOf(
        Triple("alice", "A", setOf(Action.READ, Action.WRITE)),
        Triple("alice", "A.B.C", setOf(Action.EXECUTE)),
        Triple("alice", "X", setOf(Action.READ)),
        Triple("bob", "A.D", setOf(Action.READ)),
        Triple("bob", "X.Y", setOf(Action.READ, Action.WRITE, Action.EXECUTE))
    )
    override fun findUser(login: String) = users[login]
    override fun findResourceMaxVolume(resourcePath: String) = resources[resourcePath]
    override fun hasPermission(login: String, resourcePath: String, action: Action): Boolean {
        val parts = resourcePath.split(".")
        return (1..parts.size).any { depth ->
            val ancestor = parts.take(depth).joinToString(".")
            permissions.any { it.first == login && it.second == ancestor && it.third.contains(action) }
        }
    }
}

class AccessServiceTest {
    private fun service() = AccessService(FakeRepository(), PasswordHasher())
    private fun check(login: String = "alice", password: String = "qwerty", action: String = "read",
                      resource: String = "A.B.C", volume: String = "10") =
        service().checkAccess(login, password, action, resource, volume)

    @Test fun shouldParseEverySupportedAction() {
        assertEquals(Action.READ, Action.parse("read")); assertEquals(Action.WRITE, Action.parse("write"))
        assertEquals(Action.EXECUTE, Action.parse("execute"))
    }
    @Test fun shouldReturnNullForUnknownAction() { assertNull(Action.parse("delete")); assertNull(Action.parse("")) }
    @Test fun shouldHashPasswordUsingSaltAndSha256() {
        assertEquals("e723c99012295153f1d2fc5f95e22a674900f0ce4c9f288253e4bcbcb7fe9c9a", PasswordHasher().hash("qwerty", "s4lt_alice"))
    }
    @Test fun shouldProduceDifferentHashesForDifferentSalts() {
        assertNotEquals(PasswordHasher().hash("password", "salt-one"), PasswordHasher().hash("password", "salt-two"))
    }
    @Test fun shouldGrantInheritedReadPermissionToAlice() { assertTrue(FakeRepository().hasPermission("alice", "A.B.C", Action.READ)) }
    @Test fun shouldGrantExplicitExecutePermissionToAlice() { assertTrue(FakeRepository().hasPermission("alice", "A.B.C", Action.EXECUTE)) }
    @Test fun shouldGrantInheritedWritePermissionToAlice() { assertTrue(FakeRepository().hasPermission("alice", "A.B.C", Action.WRITE)) }
    @Test fun shouldGrantPermissionToBobOnNestedResource() { assertTrue(FakeRepository().hasPermission("bob", "X.Y", Action.WRITE)) }
    @Test fun shouldDenyPermissionForUnknownUser() { assertFalse(FakeRepository().hasPermission("nobody", "A", Action.READ)) }
    @Test fun shouldAcceptValidResourcePaths() {
        assertTrue(RESOURCE_REGEX.matches("A")); assertTrue(RESOURCE_REGEX.matches("A.B.C"))
        assertTrue(RESOURCE_REGEX.matches("resource_1.child2"))
    }
    @Test fun shouldRejectInvalidResourcePaths() {
        listOf("", ".A", "A.", "A..B", "A-B", "A".repeat(21)).forEach { assertFalse(RESOURCE_REGEX.matches(it)) }
    }
    @Test fun shouldReturnSuccessForValidRequest() { assertEquals(Code.OK, check()) }
    @Test fun shouldReturnWrongLoginForUnknownUser() { assertEquals(Code.WRONG_LOGIN, check(login = "nobody")) }
    @Test fun shouldReturnWrongPasswordForInvalidPassword() { assertEquals(Code.WRONG_PASSWORD, check(password = "wrong")) }
    @Test fun shouldReturnUnknownActionForUnsupportedAction() { assertEquals(Code.UNKNOWN_ACTION, check(action = "delete")) }
    @Test fun shouldReturnBadFormatForNegativeVolume() { assertEquals(Code.BAD_FORMAT, check(volume = "-1")) }
    @Test fun shouldReturnNoResourceForUnknownResource() { assertEquals(Code.NO_RESOURCE, check(resource = "A.Z")) }
    @Test fun shouldReturnNoAccessWhenPermissionIsMissing() { assertEquals(Code.NO_ACCESS, check(login = "bob", password = "12345", resource = "A.B")) }
    @Test fun shouldReturnVolumeExceededWhenRequestedVolumeIsTooLarge() { assertEquals(Code.VOLUME_EXCEEDED, check(volume = "21")) }
}
