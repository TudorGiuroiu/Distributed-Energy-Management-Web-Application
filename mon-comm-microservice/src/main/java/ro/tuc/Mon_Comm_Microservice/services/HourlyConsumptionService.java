package ro.tuc.Mon_Comm_Microservice.services;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import ro.tuc.Mon_Comm_Microservice.dtos.ConsumptionDTO;
import ro.tuc.Mon_Comm_Microservice.entities.Device;
import ro.tuc.Mon_Comm_Microservice.entities.HourlyConsumption;
import ro.tuc.Mon_Comm_Microservice.mappers.ConsumptionMapper;
import ro.tuc.Mon_Comm_Microservice.repositories.DeviceRepository;
import ro.tuc.Mon_Comm_Microservice.repositories.HourlyConsumptionRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class HourlyConsumptionService {
    private static final Logger LOGGER = LoggerFactory.getLogger(HourlyConsumptionService.class);
    private final HourlyConsumptionRepository hourlyConsumptionRepository;
    private final DeviceRepository deviceRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ConsumptionMapper consumptionMapper;

    public List<ConsumptionDTO> findConsumptionsByUserId(UUID userId, LocalDate day){
        long startOfDay = day
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
        long endOfDay = day
                .plusDays(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli() - 1;
        return hourlyConsumptionRepository.findAllByUserAndDay(userId, startOfDay, endOfDay).stream().map(consumptionMapper::hourlyConsumptionToConsumptionDTO).toList();
    }

    public ResponseEntity<HourlyConsumption> insert(HourlyConsumption hourlyConsumption){
        HourlyConsumption resultedHourlyConsumption = hourlyConsumptionRepository.save(hourlyConsumption);
        LOGGER.debug("Hourly Consumption with id {} was inserted in db", resultedHourlyConsumption.getId());
        return ResponseEntity.ok(resultedHourlyConsumption);
    }

    public ResponseEntity<HourlyConsumption> update(UUID id, HourlyConsumption updatedHourlyConsumption) {

        Optional<HourlyConsumption> hourlyConsumptionOptional = hourlyConsumptionRepository.findById(id);
        Optional<Device> deviceOptional = deviceRepository.findById(updatedHourlyConsumption.getDevice().getId());

        if(hourlyConsumptionOptional.isEmpty()){
            LOGGER.debug("Hourly Consumption with id {} was not found in db", id);
            return ResponseEntity.notFound().build();
        }

        if(deviceOptional.isEmpty()){
            LOGGER.error("Device with id {} was not found in db", updatedHourlyConsumption.getDevice().getId());
            return ResponseEntity.notFound().build();
        }

        updatedHourlyConsumption.setId(id);

        HourlyConsumption resultedHourlyConsumption = hourlyConsumptionRepository.save(updatedHourlyConsumption);
        LOGGER.debug("Hourly Consumption with id {} was updated in db", resultedHourlyConsumption.getId());
        return ResponseEntity.ok(resultedHourlyConsumption);
    }

    public ResponseEntity<HourlyConsumption> recalculate(long timestamp, UUID deviceId, float value) {
        Optional<Device> deviceOptional = deviceRepository.findById(deviceId);

        if (deviceOptional.isEmpty()) {
            LOGGER.debug("Device with id {} was not found in db", deviceId);
            return ResponseEntity.notFound().build();
        }

        long lastHour = convertToLastWholeHour(timestamp);

        Optional<HourlyConsumption> optionalHourlyConsumption =
                hourlyConsumptionRepository.findByDeviceAndTimestamp(deviceOptional.get(), lastHour);

        HourlyConsumption newHourlyConsumption = null;
        if(optionalHourlyConsumption.isEmpty()){
            LOGGER.debug("Device with id {} has not registered consumption in the last hour", deviceId);

            HourlyConsumption hc = HourlyConsumption.builder()
                    .device(deviceOptional.get())
                    .value(value)
                    .timestamp(lastHour)
                    .build();
            newHourlyConsumption = insert(hc).getBody();
        }
        else
        {
            HourlyConsumption fromDBHourlyConsumption = optionalHourlyConsumption.get();
            LOGGER.debug("HourlyConsumption with id {} was found in db", fromDBHourlyConsumption.getId());
            fromDBHourlyConsumption.setValue(fromDBHourlyConsumption.getValue() + value);
            newHourlyConsumption = update(fromDBHourlyConsumption.getId(), fromDBHourlyConsumption).getBody();
        }
        if(newHourlyConsumption.getValue() > newHourlyConsumption.getDevice().getMaximumHourlyEnergyConsumption())
            messagingTemplate.convertAndSend("/topic/" + newHourlyConsumption.getDevice().getUserId(), newHourlyConsumption.getDevice().getId());

        return ResponseEntity.ok(newHourlyConsumption);
    }

    private long convertToLastWholeHour(long milliseconds) {
        Instant instant = Instant.ofEpochMilli(milliseconds);
        Instant startOfLastHour = instant.truncatedTo(ChronoUnit.HOURS);
        return startOfLastHour.toEpochMilli();
    }
}
