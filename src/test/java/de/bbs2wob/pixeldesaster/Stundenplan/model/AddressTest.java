package de.bbs2wob.pixeldesaster.Stundenplan.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die Address-Klasse und ihre Funktionalitäten.
 */
public class AddressTest {

    private Address address;
    private User user;

    @BeforeEach
    void setUp() {
        address = new Address();
        user = new User();
    }

    /**
     * Testet die Grundfunktionen der Adresse (Setter und Getter).
     */
    @Test
    void testBasicAddressFunctions() {
        // Testdaten
        String street = "Musterstraße";
        String houseNumber = "123";
        String postalCode = "12345";
        String city = "Musterstadt";
        String additionalInfo = "Erdgeschoss";
        String country = "Deutschland";

        // Setzen der Werte
        address.setStreet(street);
        address.setHouseNumber(houseNumber);
        address.setPostalCode(postalCode);
        address.setCity(city);
        address.setAdditionalInfo(additionalInfo);
        address.setCountry(country);

        // Überprüfung der Werte
        assertEquals(street, address.getStreet());
        assertEquals(houseNumber, address.getHouseNumber());
        assertEquals(postalCode, address.getPostalCode());
        assertEquals(city, address.getCity());
        assertEquals(additionalInfo, address.getAdditionalInfo());
        assertEquals(country, address.getCountry());
    }

    /**
     * Testet die User-Beziehung der Adresse.
     */
    @Test
    void testAddressUserRelation() {
        // User vorbereiten
        user.setName("Max Mustermann");
        user.setEmail("max@example.com");
        List<User> users = new ArrayList<>();
        users.add(user);

        // User zur Adresse hinzufügen und überprüfen
        address.setUsers(users);
        assertEquals(1, address.getUsers().size());
        assertEquals("Max Mustermann", address.getUsers().get(0).getName());
    }

    /**
     * Testet das Hinzufügen mehrerer User zu einer Adresse.
     */
    @Test
    void testMultipleUsersForAddress() {
        // Mehrere User erstellen
        User user1 = new User();
        user1.setName("Max Mustermann");
        User user2 = new User();
        user2.setName("Erika Musterfrau");

        List<User> users = new ArrayList<>();
        users.add(user1);
        users.add(user2);

        // User zur Adresse hinzufügen und überprüfen
        address.setUsers(users);
        assertEquals(2, address.getUsers().size());
        assertTrue(address.getUsers().stream()
                .anyMatch(u -> u.getName().equals("Max Mustermann")));
        assertTrue(address.getUsers().stream()
                .anyMatch(u -> u.getName().equals("Erika Musterfrau")));
    }
}