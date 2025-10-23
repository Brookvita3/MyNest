package software.project.apartment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class MiniApartmentManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(MiniApartmentManagementApplication.class, args);
	}

}
