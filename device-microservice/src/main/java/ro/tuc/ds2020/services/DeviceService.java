package ro.tuc.ds2020.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.controllers.handlers.exceptions.model.ResourceNotFoundException;
import ro.tuc.ds2020.dtos.DeviceDTO;
import ro.tuc.ds2020.entities.Device;
import ro.tuc.ds2020.entities.User;
import ro.tuc.ds2020.mappers.DeviceMapper;
import ro.tuc.ds2020.repositories.DeviceRepository;
import ro.tuc.ds2020.repositories.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;
    private final DeviceMapper deviceMapper;

    public List<DeviceDTO> findDevices() {
        return deviceRepository.findAll().stream().map(deviceMapper::deviceToDeviceDTO).toList();
    }

    public ResponseEntity<DeviceDTO> findDeviceById(UUID id) {

        return deviceRepository.findById(id)
                .map(device -> {
                    LOGGER.info("Device with id {} was found in db", id);
                    return deviceMapper.deviceToDeviceDTO(device);
                })
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    LOGGER.error("Device with id {} was not found in db", id);
                    return ResponseEntity.notFound().build();
                });
    }

    public List<DeviceDTO> findDevicesByUserId(UUID id){
        Optional<User> userOptional = userRepository.findById(id);

        if(userOptional.isEmpty()){
            LOGGER.debug("User with id {} was not found in db", id);
            return new ArrayList<>();
        }

        return deviceRepository.findAllByUser(userOptional.get()).stream().map(deviceMapper::deviceToDeviceDTO).toList();
    }

    public ResponseEntity<DeviceDTO> insert(DeviceDTO deviceDTO) {

        Optional<User> userOptional = userRepository.findById(deviceDTO.getUserId());

        if(userOptional.isEmpty()){
            LOGGER.debug("User with id {} was not found in db", deviceDTO.getUserId());
            return ResponseEntity.notFound().build();
        }

        Device newDevice = Device.builder()
                .description(deviceDTO.getDescription())
                .address(deviceDTO.getAddress())
                .maximumHourlyEnergyConsumption(deviceDTO.getMaximumHourlyEnergyConsumption())
                .user(userOptional.get())
                .build();

        Device resultedDevice = deviceRepository.save(newDevice);
        LOGGER.debug("Device with id {} was inserted in db", resultedDevice.getId());
        return ResponseEntity.ok(deviceMapper.deviceToDeviceDTO(resultedDevice));
    }

    public ResponseEntity<DeviceDTO> update(UUID id, DeviceDTO deviceDTO) {

        Optional<Device> deviceOptional = deviceRepository.findById(id);
        Optional<User> userOptional = userRepository.findById(deviceDTO.getUserId());

        if(deviceOptional.isEmpty()){
            LOGGER.error("Device with id {} was not found in db", id);
            return ResponseEntity.notFound().build();
        }
        if(userOptional.isEmpty()){
            LOGGER.debug("User with id {} was not found in db", deviceDTO.getUserId());
            return ResponseEntity.notFound().build();
        }

        Device updatedDevice = Device.builder()
                .id(id)
                .description(deviceDTO.getDescription())
                .address(deviceDTO.getAddress())
                .maximumHourlyEnergyConsumption(deviceDTO.getMaximumHourlyEnergyConsumption())
                .user(userOptional.get())
                .build();

        Device resultedDevice = deviceRepository.save(updatedDevice);
        LOGGER.debug("Device with id {} was updated in db", resultedDevice.getId());
        return ResponseEntity.ok(deviceMapper.deviceToDeviceDTO(resultedDevice));
    }

    public ResponseEntity<Object> delete(UUID id){

        return deviceRepository.findById(id)
                .map(device -> {
                    deviceRepository.deleteById(id);
                    LOGGER.debug("Device with id {} was deleted from db", id);
                    return ResponseEntity.ok().build();
                })
                .orElseGet(() -> {
                    LOGGER.debug("Device with id {} was not found in db", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Transactional
    public ResponseEntity<Object> deleteDevicesByUserId(UUID userId){
        Optional<User> userOptional = userRepository.findById(userId);

        if(userOptional.isEmpty()){
            LOGGER.debug("User with id {} was not found in db", userId);
            return ResponseEntity.notFound().build();
        }

        try{
            deviceRepository.deleteAllByUser(userOptional.get());
            LOGGER.debug("All devices for user with id {} were deleted from db", userId);
            return ResponseEntity.ok().build();
        }catch (Exception e) {
            LOGGER.debug("There was a problem with devices deletion: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}
