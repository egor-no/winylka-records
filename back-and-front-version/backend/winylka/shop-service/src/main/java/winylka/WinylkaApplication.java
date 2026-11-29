package winylka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WinylkaApplication {

	public static void main(String[] args) {
		SpringApplication.run(WinylkaApplication.class, args);
	}

}
