package ro.tuc.ds2020.services;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.configurations.RabbitMqConfig;

import java.util.UUID;

@Service
@AllArgsConstructor
public class RabbitMqProducerService {
    private final RabbitTemplate rabbitTemplate;
    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMqProducerService.class);

    public void sendInsertMessage(UUID id){
        String message = "{"
                + "\"command\":\"insert\","
                + "\"user_id\":\"" + id.toString() + "\""
                + "}";
        rabbitTemplate.convertAndSend(RabbitMqConfig.USER_DEVICE_QUEUE_NAME, message);
        rabbitTemplate.convertAndSend(RabbitMqConfig.USER_CHAT_QUEUE_NAME, message);
        LOGGER.info("Sent message: {}", message);
    }
    public void sendDeleteMessage(UUID id){
        String message = "{"
                + "\"command\":\"delete\","
                + "\"user_id\":\"" + id.toString() + "\""
                + "}";
        rabbitTemplate.convertAndSend(RabbitMqConfig.USER_DEVICE_QUEUE_NAME, message);
        rabbitTemplate.convertAndSend(RabbitMqConfig.USER_CHAT_QUEUE_NAME, message);
        LOGGER.info("Sent message: {}", message);
    }
}
