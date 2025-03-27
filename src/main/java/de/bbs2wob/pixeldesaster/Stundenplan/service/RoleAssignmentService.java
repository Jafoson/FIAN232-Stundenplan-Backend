package de.bbs2wob.pixeldesaster.Stundenplan.service;

import de.bbs2wob.pixeldesaster.Stundenplan.enums.RoleType;
import de.bbs2wob.pixeldesaster.Stundenplan.model.Role;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.RoleRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class RoleAssignmentService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    /**
     * Weise einem Benutzer eine oder mehrere Rollen zu.
     *
     * @param userEmail Die E-Mail des Benutzers, dem Rollen zugewiesen werden
     *                  sollen.
     * @param roleTypes Die Namen der Rollen, die dem Benutzer zugewiesen werden
     *                  sollen.
     * @return Der aktualisierte Benutzer.
     * @throws RuntimeException Wenn der Benutzer oder eine Rolle nicht gefunden
     *                          wird.
     */
    @Transactional
    public User assignRolesToUser(String userEmail, RoleType... roleTypes) {
        // Benutzer anhand der E-Mail suchen
        Optional<User> optionalUser = userRepository.findByEmail(userEmail);
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("Benutzer mit E-Mail " + userEmail + " nicht gefunden");
        }

        User user = optionalUser.get();

        // Rollen anhand ihrer Namen laden und dem Benutzer zuweisen
        for (RoleType roleType : roleTypes) {
            Role role = roleRepository.findByName(roleType.name());
            if (role == null) {
                throw new RuntimeException("Rolle mit Name " + roleType + " nicht gefunden");
            }
            user.getRoles().add(role); // Rolle hinzufügen
        }

        // Benutzer speichern und zurückgeben
        return userRepository.save(user);
    }
}
