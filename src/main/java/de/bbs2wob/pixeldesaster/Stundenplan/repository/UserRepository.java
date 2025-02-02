package de.bbs2wob.pixeldesaster.Stundenplan.repository;

import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email); // Benutzer nach E-Mail suchen
}
