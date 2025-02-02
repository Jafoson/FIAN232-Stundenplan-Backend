package de.bbs2wob.pixeldesaster.Stundenplan.service;

import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.exception.CSVImportException;
import de.bbs2wob.pixeldesaster.Stundenplan.exception.InvalidFieldException;
import de.bbs2wob.pixeldesaster.Stundenplan.exception.ValidationException;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Address;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Role;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.AddressRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.result.ImportResult;
import de.bbs2wob.pixeldesaster.Stundenplan.util.DateUtils;
import de.bbs2wob.pixeldesaster.Stundenplan.error.ImportError;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class CSVImportService {

    private static final Logger log = LoggerFactory.getLogger(CSVImportService.class);
    private RoleType[] roleTypes;

    private static final Set<String> ALLOWED_CONTENT_TYPES = new HashSet<>(Arrays.asList(
            "text/csv",
            "application/csv",
            "application/vnd.ms-excel"
    ));

    private static final int BATCH_SIZE = 100;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private RoleAssignmentService roleAssignmentService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public ImportResult importCSV(MultipartFile file, Map<String, String> columnMapping, RoleType... roleTypes) {
        this.roleTypes = roleTypes;
        validateFile(file);

        System.out.println("ROLETYPES: " + this.roleTypes);

        ImportResult result = new ImportResult();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            CSVParser parser = createParser(reader);
            List<CSVRecord> records = parser.getRecords();

            processRecordsInBatches(records, columnMapping, result);

            return result;
        } catch (Exception e) {
            log.error("Fehler beim CSV-Import: ", e);
            throw new CSVImportException("Fehler beim Verarbeiten der CSV-Datei: " + e.getMessage(), e);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new CSVImportException("Keine Datei hochgeladen");
        }
        if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new CSVImportException("Ungültiges Dateiformat. Erlaubt sind nur CSV-Dateien.");
        }
    }

    private CSVParser createParser(BufferedReader reader) throws Exception {
        return new CSVParser(reader, CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build());
    }

    @Transactional
    private void processRecordsInBatches(List<CSVRecord> records, Map<String, String> columnMapping, ImportResult result) {
        List<Address> addressesToSave = new ArrayList<>();
        List<User> usersToSave = new ArrayList<>();

        // Debugging: Logge die Header der CSV-Datei
        log.debug("CSV Headers: " + records.get(0).getParser().getHeaderNames());
        log.debug("Column Mapping: " + columnMapping);

        for (int i = 0; i < records.size(); i++) {
            try {
                CSVRecord record = records.get(i);

                // Überspringe Zeilen mit zu wenigen Spalten
                if (record.size() < columnMapping.size()) {
                    log.error("Überspringe Zeile {}: Erwartete {} Spalten, aber nur {} gefunden", i + 1, columnMapping.size(), record.size());
                    result.incrementFailureCount();
                    continue;
                }

                User user = new User();
                Address address = new Address();
                boolean hasAddress = false;

                // Setze Standardwerte
                user.setCreatedAt(LocalDateTime.now());
                user.setLastLogin(LocalDateTime.now());

                for (Map.Entry<String, String> entry : columnMapping.entrySet()) {
                    String csvHeader = entry.getKey();
                    String entityField = entry.getValue();

                    if (!record.isMapped(csvHeader) || record.get(csvHeader).trim().isEmpty()) {
                        continue;
                    }

                    String value = record.get(csvHeader).trim();

                    if (isAddressField(entityField)) {
                        updateAddress(address, entityField, value);
                        hasAddress = true;
                    } else {
                        updateUser(user, entityField, value);
                    }
                }

                validateUserData(user);

                // Überprüfe, ob die E-Mail bereits existiert
                Optional<User> existingUserOpt = userRepository.findByEmail(user.getEmail());
                if (existingUserOpt.isPresent()) {
                    User existingUser = existingUserOpt.get();
                    user = existingUser; // Setze den bestehenden Benutzer

                    // Wenn eine Adresse vorhanden ist, überprüfe, ob sie bereits existiert
                    if (hasAddress) {
                        Optional<Address> existingAddressOpt = addressRepository.findByStreetAndPostalCodeAndCity(
                                address.getStreet(), address.getPostalCode(), address.getCity());
                        if (existingAddressOpt.isPresent()) {
                            address = existingAddressOpt.get(); // Setze die bestehende Adresse
                        }
                    }
                } else {
                    // Wenn der Benutzer nicht existiert, füge eine neue Adresse hinzu
                    if (hasAddress) {
                        validateAddressData(address);
                        addressesToSave.add(address);
                        user.setAddress(address);
                    }
                    usersToSave.add(user);
                }

                result.incrementSuccessCount();

                // Batch-Verarbeitung
                if (usersToSave.size() >= BATCH_SIZE || i == records.size() - 1) {
                    saveData(addressesToSave, usersToSave);
                    addressesToSave.clear();
                    usersToSave.clear();
                }

            } catch (Exception e) {
                log.error("Fehler bei Zeile {}: {}", i + 1, e.getMessage());
                result.incrementFailureCount();
            }
        }
    }

    private boolean isAddressField(String field) {
        return field.equals("street") || field.equals("houseNumber") ||
                field.equals("postalCode") || field.equals("city") ||
                field.equals("country") || field.equals("additionalInfo");
    }

    private void updateUser(User user, String field, String value) {
        switch (field) {
            case "name":
                user.setName(value);
                break;
            case "lName":
                user.setLastname(value);
                break;
            case "mail":
                user.setEmail(value);
                break;
            case "number":
                user.setTelefonNummer(value);
                break;
            case "birthDate":
                user.setBirthDate(DateUtils.parseToDate(value));
                break;
            case "password":
                user.setEncryptedPassword(passwordEncoder.encode(value));
                break;
            default:
                throw new InvalidFieldException("Ungültiges Benutzerfeld: " + field);
        }
    }

    private void updateAddress(Address address, String field, String value) {
        switch (field) {
            case "street":
                address.setStreet(value);
                break;
            case "houseNumber":
                address.setHouseNumber(value);
                break;
            case "postalCode":
                address.setPostalCode(value);
                break;
            case "city":
                address.setCity(value);
                break;
            case "country":
                address.setCountry(value);
                break;
            case "additionalInfo":
                address.setAdditionalInfo(value);
                break;
            default:
                throw new InvalidFieldException("Ungültiges Adressfeld: " + field);
        }
    }

    private void validateUserData(User user) {
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new ValidationException("E-Mail ist erforderlich");
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new ValidationException("Name ist erforderlich");
        }
        if (user.getEncryptedPassword() == null || user.getEncryptedPassword().trim().isEmpty()) {
            throw new ValidationException("Passwort ist erforderlich");
        }
    }

    private void validateAddressData(Address address) {
        if (address.getStreet() == null || address.getStreet().trim().isEmpty()) {
            throw new ValidationException("Straße ist erforderlich");
        }
        if (address.getCity() == null || address.getCity().trim().isEmpty()) {
            throw new ValidationException("Stadt ist erforderlich");
        }
        if (address.getPostalCode() == null || address.getPostalCode().trim().isEmpty()) {
            throw new ValidationException("Postleitzahl ist erforderlich");
        }
    }

    @Transactional
    private void saveData(List<Address> addresses, List<User> users) {
        if (!addresses.isEmpty()) {
            addressRepository.saveAll(addresses);
        }
        userRepository.saveAll(users);

        // Rollen zuweisen
        users.forEach(user -> roleAssignmentService.assignRolesToUser(user.getEmail(), roleTypes));
    }

    // Hilfsmethoden zur Überprüfung der Existenz von E-Mail und Adresse
    private Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    private Optional<Address> findAddress(String street, String postalCode, String city) {
        return addressRepository.findByStreetAndPostalCodeAndCity(street, postalCode, city);
    }
}