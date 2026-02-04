package ro.tuc.Chat_Microservice.services;

import lombok.AllArgsConstructor;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import ro.tuc.Chat_Microservice.configurations.RabbitMqConfig;
import ro.tuc.Chat_Microservice.entities.User;

import java.util.UUID;

@Service
@AllArgsConstructor
public class RabbitMqConsumerService {
    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMqConsumerService.class);

    private final UserService userService;

    @RabbitListener(queues = RabbitMqConfig.USER_CHAT_QUEUE_NAME)
    public void receiveMessage(String message) {
        LOGGER.info("Received message: {}", message);

        JSONObject jo = new JSONObject(message);

        UUID id = UUID.fromString(jo.getString("user_id"));

        ResponseEntity<?> response = switch (jo.getString("command")) {
            case "insert" -> {
                User newUser = User.builder()
                        .id(id)
                        .build();
                yield userService.insert(newUser);
            }
            case "delete" -> userService.delete(id);
            default -> ResponseEntity.badRequest().build();
        };
        if(response.getStatusCode() == HttpStatus.OK)
            LOGGER.info("RabbitMQ instruction executed successfully: {}", message);
        else
            LOGGER.info("RabbitMQ instruction failed: {}", message);
    }
}
