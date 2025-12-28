package de.bbs2wob.pixeldesaster.Stundenplan.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die Role-Klasse und ihre Funktionalitäten.
 */
public class RoleTest {

    private Role role;

    @BeforeEach
    void setUp() {
        role = new Role();
    }

    /**
     * Testet die Grundfunktionen der Rolle (Setter und Getter).
     */
    @Test
    void testBasicRoleFunctions() {
        // Testdaten
        Long id = 1L;
        String name = "ROLE_ADMIN";

        // Setzen der Werte
        role.setId(id);
        role.setName(name);

        // Überprüfung der Werte
        assertEquals(id, role.getId());
        assertEquals(name, role.getName());
    }

    /**
     * Testet die Erstellung verschiedener Rollentypen.
     */
    @Test
    void testDifferentRoleTypes() {
        // Test für verschiedene Rollentypen
        String[] roleTypes = { "ROLE_ADMIN", "ROLE_USER", "ROLE_TEACHER", "ROLE_STUDENT" };

        for (String roleType : roleTypes) {
            Role testRole = new Role();
            testRole.setName(roleType);
            assertEquals(roleType, testRole.getName());
        }
    }

    /**
     * Testet die Gleichheit von Rollen.
     */
    @Test
    void testRoleEquality() {
        Role role1 = new Role();
        Role role2 = new Role();

        role1.setId(1L);
        role1.setName("ROLE_ADMIN");

        role2.setId(1L);
        role2.setName("ROLE_ADMIN");

        // Überprüfe Gleichheit
        assertEquals(role1.getId(), role2.getId());
        assertEquals(role1.getName(), role2.getName());
    }

    /**
     * Testet die Erstellung einer Rolle mit ungültigem Namen.
     */
    @Test
    void testInvalidRoleName() {
        role.setName("");
        assertEquals("", role.getName(), "Leerer Rollenname sollte möglich sein");

        role.setName(null);
        assertNull(role.getName(), "Null als Rollenname sollte möglich sein");
    }
}