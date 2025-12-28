package de.bbs2wob.pixeldesaster.Stundenplan.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.RoleRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.service.RoleAssignmentService;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.AddressRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Address;
import java.text.SimpleDateFormat;

@Component
public class CreateAdminUser implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleAssignmentService roleAssignmentService;

    @Autowired
    private AddressRepository addressRepository;

    @Override
    public void run(String... args) throws Exception {
        // Admin-Benutzer erstellen
        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            User admin = new User();
            admin.setName("Admin");
            admin.setLastname("Boss");
            admin.setEmail("admin@example.com");
            admin.setEncryptedPassword(passwordEncoder.encode("admin"));
            userRepository.save(admin);
            roleAssignmentService.assignRolesToUser(admin.getEmail(), RoleType.ADMIN);
        }

        // Lehrer-Benutzer erstellen
        if (userRepository.findByEmail("lehrer@example.com").isEmpty()) {
            User lehrer = new User();
            lehrer.setName("Max");
            lehrer.setLastname("Mustermann");
            lehrer.setEmail("lehrer@example.com");
            lehrer.setEncryptedPassword(passwordEncoder.encode("lehrer"));
            userRepository.save(lehrer);
            roleAssignmentService.assignRolesToUser(lehrer.getEmail(), RoleType.TEACHER);
        }

        // --- Automatisch generierte User aus der Tabelle ---
        // STUDENTS
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        if (userRepository.findByEmail("bengt.bruns@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("1");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Bengt");
            user.setLastname("Bruns");
            user.setEmail("bengt.bruns@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Bbruns25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-01"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("collin.howe@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("2");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Collin");
            user.setLastname("Howe");
            user.setEmail("collin.howe@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Chowe25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-02"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("celine.d.alise@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("3");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Celine");
            user.setLastname("DÂ´alise");
            user.setEmail("celine.d.alise@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Cdalise25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-03"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("david.jaeger@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("4");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("David");
            user.setLastname("Jäger");
            user.setEmail("david.jaeger@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Djaeger25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-04"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("emanuel.laschinsky@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("5");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Emanuel");
            user.setLastname("Laschinsky");
            user.setEmail("emanuel.laschinsky@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Elaschinksky25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-05"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("lindsay.fischer@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("6");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Lindsay-Jessy");
            user.setLastname("Fischer");
            user.setEmail("lindsay.fischer@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Lfischer25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-06"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("leon.grahn@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("7");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Leon");
            user.setLastname("Grahn");
            user.setEmail("leon.grahn@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Lgrahn25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-07"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("lukas.niegsch@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("8");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Lukas");
            user.setLastname("Niegsch");
            user.setEmail("lukas.niegsch@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Lniegsch25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-08"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("luisa.grabowski@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("9");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Luisa");
            user.setLastname("Grabowski");
            user.setEmail("luisa.grabowski@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Lgrabowsk25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-09"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("lennart.illemann@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("10");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Lennart");
            user.setLastname("Illemann");
            user.setEmail("lennart.illemann@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Lillemann25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-10"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("lennox.joel.mueller@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("11");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Lennox Joel");
            user.setLastname("Müller");
            user.setEmail("lennox.joel.mueller@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Lmueller25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-11"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("miles.jakob.taake@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("12");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Miles Jakob");
            user.setLastname("Taale");
            user.setEmail("miles.jakob.taake@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Mtaale25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-12"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("jonathan.mischkowski@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("13");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Jonathan");
            user.setLastname("Mischkowski");
            user.setEmail("jonathan.mischkowski@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Jmischkowski25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-13"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("julian.schwabe@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("14");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Julian");
            user.setLastname("Schwabe");
            user.setEmail("julian.schwabe@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Jschwabe25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-14"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("jan.niklas.voigt@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("15");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Jan Niklas");
            user.setLastname("Voigt");
            user.setEmail("jan.niklas.voigt@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Jvoigt25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-15"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("jason.mund@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("16");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Jason");
            user.setLastname("Mund");
            user.setEmail("jason.mund@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Jmund25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-16"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("rene.ressel@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("17");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Rene");
            user.setLastname("Ressel");
            user.setEmail("rene.ressel@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Rressel25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-17"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("moritz.menzel@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("18");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Moritz");
            user.setLastname("Menzel");
            user.setEmail("moritz.menzel@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Mmenzel25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-18"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("philipp.neumann@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("19");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Philipp");
            user.setLastname("Neumann");
            user.setEmail("philipp.neumann@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Pneumann25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-19"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        if (userRepository.findByEmail("thea.schwanke@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("20");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Thea");
            user.setLastname("Schwanke");
            user.setEmail("thea.schwanke@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Tschwanke25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-20"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.STUDENTS);
        }
        // TEACHER
        if (userRepository.findByEmail("jmueller-lenz@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("21");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Joanna");
            user.setLastname("Müller-Lenz");
            user.setEmail("jmueller-lenz@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Jmueller25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-21"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.TEACHER);
        }
        if (userRepository.findByEmail("cseider@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("22");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Christoph");
            user.setLastname("Seider");
            user.setEmail("cseider@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Cseider25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-22"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.TEACHER);
        }
        if (userRepository.findByEmail("kgoetz@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("23");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Kurt");
            user.setLastname("Götz");
            user.setEmail("kgoetz@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Kgoetz25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-23"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.TEACHER);
        }
        if (userRepository.findByEmail("shess@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("24");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Sven");
            user.setLastname("Heß");
            user.setEmail("shess@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Shess25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-24"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.TEACHER);
        }
        if (userRepository.findByEmail("fvogt@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("22");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Franziska");
            user.setLastname("Vogt");
            user.setEmail("fvogt@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Fvogt25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-25"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.TEACHER);
        }
        if (userRepository.findByEmail("tjess@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("23");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Thomas");
            user.setLastname("Jess");
            user.setEmail("tjess@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Tjess25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-26"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.TEACHER);
        }
        if (userRepository.findByEmail("smill@bbs2wob.de").isEmpty()) {
            Address address = new Address();
            address.setStreet("Musterstraße");
            address.setHouseNumber("24");
            address.setPostalCode("12345");
            address.setCity("Musterstadt");
            address.setCountry("Deutschland");
            addressRepository.save(address);
            User user = new User();
            user.setName("Solveig");
            user.setLastname("Mill");
            user.setEmail("smill@bbs2wob.de");
            user.setEncryptedPassword(passwordEncoder.encode("Smill25"));
            user.setAddress(address);
            user.setTelefonNummer("0123456789");
            user.setBirthDate(sdf.parse("2000-01-27"));
            userRepository.save(user);
            roleAssignmentService.assignRolesToUser(user.getEmail(), RoleType.TEACHER);
        }
    }
}
