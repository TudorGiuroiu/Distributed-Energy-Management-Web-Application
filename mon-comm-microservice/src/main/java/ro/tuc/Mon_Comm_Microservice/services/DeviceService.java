package ro.tuc.Mon_Comm_Microservice.services;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import ro.tuc.Mon_Comm_Microservice.entities.Device;
import ro.tuc.Mon_Comm_Microservice.repositories.DeviceRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
    private final DeviceRepository deviceRepository;

    public List<Device> findAll() {
        return deviceRepository.findAll().stream().toList();
    }

    public ResponseEntity<Device> findDeviceById(UUID id) {
        return deviceRepository.findById(id)
                .map(userId -> {
                    LOGGER.info("Device with id {} was found in db", id);
                    return userId;
                })
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    LOGGER.info("Device with id {} was not found in db", id);
                    return ResponseEntity.notFound().build();
                });
    }

    public ResponseEntity<Device> insert(Device device) {
        Device resultedDevice = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was inserted in db", resultedDevice.getId());
        return ResponseEntity.ok(resultedDevice);
    }

    public ResponseEntity<Object> delete(UUID id) {
        return deviceRepository.findById(id)
                .map(user -> {
                    deviceRepository.deleteById(id);
                    LOGGER.debug("Device with id {} was deleted from db", id);
                    return ResponseEntity.ok().build();
                })
                .orElseGet(() -> {
                    LOGGER.debug("Device with id {} was not found in db", id);
                    return ResponseEntity.notFound().build();
                });
    }
    public ResponseEntity<Device> update(UUID id, Device device) {
        Optional<Device> deviceOptional = deviceRepository.findById(id);
        if (deviceOptional.isEmpty()) {
            LOGGER.error("Device with id {} was not found in db", id);
            return ResponseEntity.notFound().build();
        }

        Device updatedDevice = Device.builder()
                .id(id)
                .maximumHourlyEnergyConsumption(device.getMaximumHourlyEnergyConsumption())
                .userId(device.getUserId())
                .build();

        Device resultedDevice = deviceRepository.save(updatedDevice);
        LOGGER.debug("Device with id {} was updated in db", resultedDevice.getId());
        return ResponseEntity.ok(resultedDevice);
    }
}