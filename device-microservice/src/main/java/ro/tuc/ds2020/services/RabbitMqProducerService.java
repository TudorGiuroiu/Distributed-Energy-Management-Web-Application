package ro.tuc.ds2020.services;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.configurations.RabbitMqConfig;

import java.util.UUID;

@Service
@AllArgsConstructor
public class RabbitMqProducerService {
    private final RabbitTemplate rabbitTemplate;
    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMqProducerService.class);
    public void sendInsertMessage(UUID id, Float maximumHourlyEnergyConsumption, UUID userId){
        String message = "{"
                + "\"command\":\"insert\","
                + "\"device_id\":\"" + id.toString() + "\","
                + "\"maximum_hourly_energy_consumption\":" + maximumHourlyEnergyConsumption.toString() + ","
                + "\"user_id\":\"" + userId.toString() + "\""
                + "}";
        rabbitTemplate.convertAndSend(RabbitMqConfig.DEVICE_MONITOR_QUEUE_NAME, message);
        LOGGER.info("Sent message: {}", message);
    }
    public void sendDeleteMessage(UUID id){
        String message = "{"
                + "\"command\":\"delete\","
                + "\"device_id\":\"" + id.toString() + "\""
                + "}";
        rabbitTemplate.convertAndSend(RabbitMqConfig.DEVICE_MONITOR_QUEUE_NAME, message);
        LOGGER.info("Sent message: {}", message);
    }
    public void sendUpdateMessage(UUID id, Float maximumHourlyEnergyConsumption, UUID userId){
        String message = "{"
                + "\"command\":\"update\","
                + "\"device_id\":\"" + id.toString() + "\","
                + "\"maximum_hourly_energy_consumption\":" + maximumHourlyEnergyConsumption.toString() + ","
                + "\"user_id\":\"" + userId.toString() + "\""
                + "}";
        rabbitTemplate.convertAndSend(RabbitMqConfig.DEVICE_MONITOR_QUEUE_NAME, message);
        LOGGER.info("Sent message: {}", message);
    }
}
