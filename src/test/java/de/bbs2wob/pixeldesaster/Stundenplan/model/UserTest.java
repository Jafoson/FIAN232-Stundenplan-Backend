package de.bbs2wob.pixeldesaster.Stundenplan.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die User-Klasse und ihre Funktionalitäten.
 */
public class UserTest {

    private User user;
    private Address address;
    private Role role;

    @BeforeEach
    void setUp() {
        user = new User();
        address = new Address();
        role = new Role();
    }

    /**
     * Testet die Grundfunktionen des Users (Setter und Getter).
     */
    @Test
    void testBasicUserFunctions() {
        // Testdaten
        String name = "Max";
        String lastname = "Mustermann";
        String email = "max.mustermann@example.com";
        String password = "hashedPassword123";
        String telefon = "0123456789";
        Date birthDate = new Date();
        LocalDateTime now = LocalDateTime.now();

        // Setzen der Werte
        user.setName(name);
        user.setLastname(lastname);
        user.setEmail(email);
        user.setEncryptedPassword(password);
        user.setTelefonNummer(telefon);
        user.setBirthDate(birthDate);
        user.setCreatedAt(now);
        user.setLastLogin(now);

        // Überprüfung der Werte
        assertEquals(name, user.getName());
        assertEquals(lastname, user.getLastname());
        assertEquals(email, user.getEmail());
        assertEquals(password, user.getEncryptedPassword());
        assertEquals(telefon, user.getTelefonNummer());
        assertEquals(birthDate, user.getBirthDate());
        assertEquals(now, user.getCreatedAt());
        assertEquals(now, user.getLastLogin());
    }

    /**
     * Testet die Adress-Beziehung des Users.
     */
    @Test
    void testUserAddressRelation() {
        // Adresse vorbereiten
        address.setStreet("Musterstraße");
        address.setHouseNumber("123");
        address.setCity("Musterstadt");
        address.setPostalCode("12345");

        // Adresse setzen und überprüfen
        user.setAddress(address);
        assertEquals(address, user.getAddress());
        assertEquals("Musterstraße", user.getAddress().getStreet());
    }

    /**
     * Testet die Rollen-Beziehung des Users.
     */
    @Test
    void testUserRoleRelation() {
        // Rolle vorbereiten
        role.setName("ROLE_USER");
        HashSet<Role> roles = new HashSet<>();
        roles.add(role);

        // Rollen setzen und überprüfen
        user.setRoles(roles);
        assertEquals(1, user.getRoles().size());
        assertTrue(user.getRoles().contains(role));
    }

    /**
     * Testet die automatische Erstellung des CreatedAt-Zeitstempels.
     */
    @Test
    void testCreatedAtInitialization() {
        User newUser = new User();
        assertNotNull(newUser.getCreatedAt());
        assertTrue(newUser.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    /**
     * Testet das Hinzufügen mehrerer Rollen zu einem Benutzer.
     */
    @Test
    void testMultipleUserRoles() {
        // Rollen vorbereiten
        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");
        Role teacherRole = new Role();
        teacherRole.setName("ROLE_TEACHER");

        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        roles.add(teacherRole);

        // Rollen setzen und überprüfen
        user.setRoles(roles);
        assertEquals(2, user.getRoles().size());
        assertTrue(user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ROLE_ADMIN")));
        assertTrue(user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ROLE_TEACHER")));
    }

    /**
     * Testet das Entfernen von Rollen eines Benutzers.
     */
    @Test
    void testRemoveUserRole() {
        // Rolle hinzufügen
        role.setName("ROLE_USER");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        // Überprüfen, dass Rolle hinzugefügt wurde
        assertEquals(1, user.getRoles().size());

        // Rolle entfernen
        roles.remove(role);
        user.setRoles(roles);

        // Überprüfen, dass Rolle entfernt wurde
        assertEquals(0, user.getRoles().size());
    }

    /**
     * Testet das Aktualisieren einer Benutzerrolle.
     */
    @Test
    void testUpdateUserRole() {
        // Erste Rolle setzen
        role.setName("ROLE_USER");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        // Rolle aktualisieren
        role.setName("ROLE_ADMIN");

        // Überprüfen, dass die Rolle aktualisiert wurde
        assertTrue(user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ROLE_ADMIN")));
        assertFalse(user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ROLE_USER")));
    }

    /**
     * Testet die Erstellung eines Benutzers mit leerer Rollenliste.
     */
    @Test
    void testUserWithEmptyRoles() {
        // Überprüfen, dass die Rollenliste initial nicht null ist
        assertNotNull(user.getRoles());
        assertTrue(user.getRoles().isEmpty());

        // Leere Rollenliste setzen
        user.setRoles(new HashSet<>());
        assertTrue(user.getRoles().isEmpty());
    }
}