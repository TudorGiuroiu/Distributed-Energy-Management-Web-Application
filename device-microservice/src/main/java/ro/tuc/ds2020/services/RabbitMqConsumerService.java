package ro.tuc.ds2020.services;

import lombok.AllArgsConstructor;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.configurations.RabbitMqConfig;
import ro.tuc.ds2020.entities.User;

import java.util.UUID;

@Service
@AllArgsConstructor
public class RabbitMqConsumerService {
    private final UserService userService;
    private final DeviceService deviceService;
    private final RabbitMqProducerService producer;
    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMqConsumerService.class);

    @RabbitListener(queues = RabbitMqConfig.USER_DEVICE_QUEUE_NAME)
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
            case "delete" -> {
                ResponseEntity<User> responseEntityUser = userService.findUserById(id);
                deviceService.findDevicesByUserId(responseEntityUser.getBody().getId()).forEach(
                        deviceDTO -> producer.sendDeleteMessage(deviceDTO.getId())
                );
                yield userService.delete(id);
            }
            default -> ResponseEntity.badRequest().build();
        };
        if(response.getStatusCode() == HttpStatus.OK)
            LOGGER.info("RabbitMQ instruction executed successfully: {}", message);
        else
            LOGGER.info("RabbitMQ instruction failed: {}", message);
    }
}
