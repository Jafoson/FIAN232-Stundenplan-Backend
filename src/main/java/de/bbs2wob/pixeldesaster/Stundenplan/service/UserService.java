package de.bbs2wob.pixeldesaster.Stundenplan.service;

import de.bbs2wob.pixeldesaster.Stundenplan.dto.AddressDTO;
import de.bbs2wob.pixeldesaster.Stundenplan.dto.UserDTO;
import de.bbs2wob.pixeldesaster.Stundenplan.dto.UserUpdateDTO;
import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Address;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Course;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Role;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.AddressRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.CourseRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.RoleRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserDTO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Benutzer nicht gefunden"));
        return convertToDTO(user);
    }

    public List<UserDTO> getUsersByRole(RoleType roleType) {
        Role role = roleRepository.findByName(roleType.name());
        if (role == null) {
            throw new EntityNotFoundException("Rolle nicht gefunden");
        }
        return userRepository.findByRoles(role).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDTO updateUser(Long userId, UserDTO userDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Benutzer nicht gefunden"));

        // Aktualisiere nur die erlaubten Felder
        if (userDTO.getName() != null) {
            user.setName(userDTO.getName());
        }
        if (userDTO.getLastname() != null) {
            user.setLastname(userDTO.getLastname());
        }
        if (userDTO.getTelefonNummer() != null) {
            user.setTelefonNummer(userDTO.getTelefonNummer());
        }
        if (userDTO.getBirthDate() != null) {
            user.setBirthDate(userDTO.getBirthDate());
        }
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }

        // Adresse aktualisieren
        if (userDTO.getAddress() != null) {
            Address address = user.getAddress();
            if (address == null) {
                address = new Address();
            }

            AddressDTO addressDTO = userDTO.getAddress();
            if (addressDTO.getStreet() != null) {
                address.setStreet(addressDTO.getStreet());
            }
            if (addressDTO.getHouseNumber() != null) {
                address.setHouseNumber(addressDTO.getHouseNumber());
            }
            if (addressDTO.getPostalCode() != null) {
                address.setPostalCode(addressDTO.getPostalCode());
            }
            if (addressDTO.getCity() != null) {
                address.setCity(addressDTO.getCity());
            }

            address = addressRepository.save(address);
            user.setAddress(address);
        }

        // Kurse aktualisieren
        if (userDTO.getCourseIds() != null) {
            // Entferne den Benutzer aus allen Kursen
            courseRepository.findAll().forEach(course -> {
                course.getStudents().remove(user);
                courseRepository.save(course);
            });

            // Füge den Benutzer zu den neuen Kursen hinzu
            userDTO.getCourseIds().forEach(courseId -> {
                Course course = courseRepository.findById(courseId)
                        .orElseThrow(() -> new EntityNotFoundException("Kurs mit ID " + courseId + " nicht gefunden"));
                course.getStudents().add(user);
                courseRepository.save(course);
            });
        }

        // Email und Passwort werden nicht aktualisiert, da diese separat behandelt
        // werden sollten
        // Roles werden nicht aktualisiert, da diese separat behandelt werden sollten

        return convertToDTO(userRepository.save(user));
    }

    // @Transactional
    // public UserDTO assignUserToCourse(Long userId, Long courseId) {
    // User user = userRepository.findById(userId)
    // .orElseThrow(() -> new EntityNotFoundException("Benutzer nicht gefunden"));
    // Course course = courseRepository.findById(courseId)
    // .orElseThrow(() -> new EntityNotFoundException("Kurs nicht gefunden"));

    // user.getCourses().add(course);
    // return convertToDTO(userRepository.save(user));
    // }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Benutzer nicht gefunden"));

        // Lösche zuerst alle Kursverknüpfungen von der Course-Seite
        courseRepository.findAll().forEach(course -> {
            course.getStudents().remove(user);
            courseRepository.save(course);
        });

        // Dann lösche den Benutzer
        userRepository.deleteById(userId);
    }

    @Transactional
    public UserDTO createUser(UserDTO userDTO) {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("E-Mail-Adresse bereits vergeben");
        }

        User user = new User();
        user.setName(userDTO.getName());
        user.setLastname(userDTO.getLastname());
        user.setEmail(userDTO.getEmail());
        user.setEncryptedPassword(passwordEncoder.encode("changeme")); // Standardpasswort
        user.setTelefonNummer(userDTO.getTelefonNummer());
        user.setBirthDate(userDTO.getBirthDate());

        // Setze die STUDENTS-Rolle
        Role studentsRole = roleRepository.findByName(RoleType.STUDENTS.name());
        if (studentsRole == null) {
            throw new IllegalStateException("STUDENTS-Rolle nicht gefunden");
        }
        user.getRoles().add(studentsRole);

        if (userDTO.getAddress() != null) {
            Address address = convertToEntity(userDTO.getAddress());
            address = addressRepository.save(address);
            user.setAddress(address);
        }

        // Speichere den Benutzer zuerst
        final User savedUser = userRepository.save(user);

        // Füge den Benutzer zu den angegebenen Kursen hinzu
        if (userDTO.getCourseIds() != null && !userDTO.getCourseIds().isEmpty()) {
            userDTO.getCourseIds().forEach(courseId -> {
                Course course = courseRepository.findById(courseId)
                        .orElseThrow(() -> new EntityNotFoundException("Kurs mit ID " + courseId + " nicht gefunden"));
                course.getStudents().add(savedUser);
                courseRepository.save(course);
            });
        }

        return convertToDTO(savedUser);
    }

    public boolean isCurrentUser(Long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findById(userId)
                .map(user -> user.getEmail().equals(email))
                .orElse(false);
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setLastname(user.getLastname());
        dto.setEmail(user.getEmail());
        dto.setTelefonNummer(user.getTelefonNummer());
        dto.setBirthDate(user.getBirthDate());
        dto.setRoles(user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet()));

        // Hole die Kurs-IDs von der Course-Seite
        Set<Long> courseIds = courseRepository.findAll().stream()
                .filter(course -> course.getStudents().contains(user))
                .map(Course::getId)
                .collect(Collectors.toSet());
        dto.setCourseIds(courseIds);

        if (user.getAddress() != null) {
            dto.setAddress(convertToDTO(user.getAddress()));
        }
        return dto;
    }

    private AddressDTO convertToDTO(Address address) {
        AddressDTO dto = new AddressDTO();
        dto.setStreet(address.getStreet());
        dto.setHouseNumber(address.getHouseNumber());
        dto.setPostalCode(address.getPostalCode());
        dto.setCity(address.getCity());
        return dto;
    }

    private Address convertToEntity(AddressDTO dto) {
        Address address = new Address();
        address.setStreet(dto.getStreet());
        address.setHouseNumber(dto.getHouseNumber());
        address.setPostalCode(dto.getPostalCode());
        address.setCity(dto.getCity());
        return address;
    }
}