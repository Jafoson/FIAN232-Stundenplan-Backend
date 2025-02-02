package de.bbs2wob.pixeldesaster.Stundenplan;

import de.bbs2wob.pixeldesaster.Stundenplan.repository.AddressRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.RoleRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import de.bbs2wob.pixeldesaster.Stundenplan.service.RoleAssignmentService;
import de.bbs2wob.pixeldesaster.Stundenplan.test.DataSeeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StundenplanApplication implements CommandLineRunner {

	private final DataSeeder dataSeeder; // <-- Spring injiziert automatisch

	@Autowired
	public StundenplanApplication(DataSeeder dataSeeder) {
		this.dataSeeder = dataSeeder;
	}

	@Autowired
	public UserRepository userRepository;

	public static void main(String[] args) {
		SpringApplication.run(StundenplanApplication.class, args);
	}

	@Override
	public void run(String... args) {
		if(userRepository.count() == 0){
			dataSeeder.seedData();
		}
	}
}