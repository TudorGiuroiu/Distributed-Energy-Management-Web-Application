package ro.tuc.Chat_Microservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ChatMicroservice {

	public static void main(String[] args) {
		SpringApplication.run(ChatMicroservice.class, args);
	}

}
