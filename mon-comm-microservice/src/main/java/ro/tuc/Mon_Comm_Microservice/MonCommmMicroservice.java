package ro.tuc.Mon_Comm_Microservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MonCommmMicroservice {

	public static void main(String[] args) {
		SpringApplication.run(MonCommmMicroservice.class, args);
	}

}
