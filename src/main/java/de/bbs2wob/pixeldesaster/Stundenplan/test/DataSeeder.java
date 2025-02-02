package de.bbs2wob.pixeldesaster.Stundenplan.test;

import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Address;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.AddressRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.RoleRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.service.RoleAssignmentService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final RoleAssignmentService roleAssignmentService; // <-- Neue Abhängigkeit

    public DataSeeder(UserRepository userRepository,
                      AddressRepository addressRepository,
                      RoleAssignmentService roleAssignmentService) { // <-- Spring injiziert diese automatisch
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.roleAssignmentService = roleAssignmentService;
    }

    public void seedData() {
        Address address = new Address();
        address.setStreet("Musterstraße");
        address.setHouseNumber("12a");
        address.setPostalCode("12345");
        address.setCity("Musterstadt");
        address.setCountry("Deutschland");
        addressRepository.save(address);

        User user = new User();
        user.setName("Max");
        user.setLastname("Mustermann");
        user.setEmail("max@example.com");
        user.setEncryptedPassword(new BCryptPasswordEncoder().encode("password"));
        user.setAddress(address);
        userRepository.save(user);

        // Jetzt wird die Rolle mit der korrekten Instanz zugewiesen
        roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.ADMIN);
    }
}