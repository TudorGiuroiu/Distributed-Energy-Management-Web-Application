package ro.tuc.Mon_Comm_Microservice.services;

import lombok.AllArgsConstructor;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import ro.tuc.Mon_Comm_Microservice.configurations.RabbitMqConfig;
import ro.tuc.Mon_Comm_Microservice.entities.Device;

import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class RabbitMqConsumerService {
    private final DeviceService deviceService;
    private final HourlyConsumptionService hourlyConsumptionService;
    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMqConsumerService.class);

    @RabbitListener(queues = RabbitMqConfig.MEASUREMENTS_QUEUE_NAME)
    public void receiveMessageFromDevices(String message){
        LOGGER.info("Received message: {}", message);

        JSONObject jo = new JSONObject(message);

        ResponseEntity<?> responseEntity = hourlyConsumptionService.recalculate(
                jo.getLong("timestamp"),
                UUID.fromString(jo.getString("device_id")),
                jo.getFloat("measurement_value")
        );

        if(responseEntity.getStatusCode().equals(HttpStatus.OK))
            LOGGER.info("RabbitMQ instruction executed successfully: {}", message);
        else
            LOGGER.info("RabbitMQ instruction failed: {}", message);
    }
    @RabbitListener(queues = RabbitMqConfig.DEVICE_MONITOR_QUEUE_NAME)
    public void receiveMessageFromDeviceMicroservice(String message) {
        LOGGER.info("Received message: {}", message);

        JSONObject jo = new JSONObject(message);

        UUID id = UUID.fromString(jo.getString("device_id"));
        ResponseEntity<?> response = switch (jo.getString("command")) {
            case "insert" -> {
                float maximumHourlyEnergyConsumption = jo.getFloat("maximum_hourly_energy_consumption");
                UUID userId = UUID.fromString(jo.getString("user_id"));
                Device newDevice = Device.builder()
                        .id(id)
                        .maximumHourlyEnergyConsumption(maximumHourlyEnergyConsumption)
                        .userId(userId)
                        .build();
                yield deviceService.insert(newDevice);
            }
            case "update" -> {
                float maximumHourlyEnergyConsumption = jo.getFloat("maximum_hourly_energy_consumption");
                UUID userId = UUID.fromString(jo.getString("user_id"));
                Device newDevice = Device.builder()
                        .maximumHourlyEnergyConsumption(maximumHourlyEnergyConsumption)
                        .userId(userId)
                        .build();
                yield deviceService.update(id, newDevice);
            }
            case "delete" -> deviceService.delete(id);
            default -> ResponseEntity.badRequest().build();
        };
        if (response.getStatusCode() == HttpStatus.OK)
            LOGGER.info("RabbitMQ instruction executed successfully: {}", message);
        else
            LOGGER.info("RabbitMQ instruction failed: {}", message);
    }
}
