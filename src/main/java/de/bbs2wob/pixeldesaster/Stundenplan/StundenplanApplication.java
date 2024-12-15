package de.bbs2wob.pixeldesaster.Stundenplan;

import de.bbs2wob.pixeldesaster.Stundenplan.repository.UserRepository;
import de.bbs2wob.pixeldesaster.Stundenplan.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StundenplanApplication implements CommandLineRunner {

	@Autowired
	private UserRepository userRepository;

	public static void main(String[] args) {
		SpringApplication.run(StundenplanApplication.class, args);
	}


	@Override
	public void run(String... args) throws Exception {
		if(userRepository.count() == 0) {
			User user = new User();
			user.setName("Max");
			user.setLastname("Mustermann");
			user.setEmail("max.mustermann@gmail.com");
			user.setEncryptedPassword("password");
			userRepository.save(user);
		}
	}
}
