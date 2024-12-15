package de.bbs2wob.pixeldesaster.Stundenplan.repository;

import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    // Du kannst hier benutzerdefinierte Abfragen hinzufügen, z.B.:
    // Optional<User> findByEmail(String email);
}
