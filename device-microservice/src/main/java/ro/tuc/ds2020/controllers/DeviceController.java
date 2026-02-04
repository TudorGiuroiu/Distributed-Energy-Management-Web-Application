package ro.tuc.ds2020.controllers;


import lombok.AllArgsConstructor;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2020.dtos.DeviceDTO;
import ro.tuc.ds2020.services.DeviceService;
import ro.tuc.ds2020.services.RabbitMqProducerService;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@CrossOrigin
@RequestMapping(value = "/device")
@AllArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final RabbitMqProducerService producer;

    @GetMapping()
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<List<DeviceDTO>> getDevices() {
        List<DeviceDTO> dtos = deviceService.findDevices();
        for (DeviceDTO dto : dtos) {
            Link deviceLink = linkTo(methodOn(DeviceController.class)
                    .getDevice(dto.getId())).withRel("deviceDetails");
            dto.add(deviceLink);
        }
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }

    @GetMapping(value = "/user/{id}")
        public ResponseEntity<List<DeviceDTO>> getDevicesByUserId(@PathVariable("id") UUID userId){
        List<DeviceDTO> dtos = deviceService.findDevicesByUserId(userId);
        for (DeviceDTO dto : dtos) {
            Link deviceLink = linkTo(methodOn(DeviceController.class)
                    .getDevice(dto.getId())).withRel("deviceDetails");
            dto.add(deviceLink);
        }
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }

    @PostMapping()
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<DeviceDTO> insertDevice(@Valid @RequestBody DeviceDTO deviceDTO) {
        ResponseEntity<DeviceDTO> response = deviceService.insert(deviceDTO);
        if(response.getStatusCode().equals(HttpStatus.OK))
            producer.sendInsertMessage(
                    response.getBody().getId(),
                    response.getBody().getMaximumHourlyEnergyConsumption(),
                    response.getBody().getUserId()
            );
        return response;
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<DeviceDTO> getDevice(@PathVariable("id") UUID deviceId) {
        return deviceService.findDeviceById(deviceId);
    }

    @PutMapping(value = "/{id}")
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<DeviceDTO> updateDevice(@PathVariable("id") UUID deviceId, @RequestBody DeviceDTO deviceDTO){
        ResponseEntity<DeviceDTO> response = deviceService.update(deviceId, deviceDTO);
        if(response.getStatusCode().equals(HttpStatus.OK))
            producer.sendUpdateMessage(
                    response.getBody().getId(),
                    response.getBody().getMaximumHourlyEnergyConsumption(),
                    response.getBody().getUserId()
            );
        return response;
    }

    @DeleteMapping(value = "/{id}")
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<?> delete(@PathVariable("id") UUID deviceId){
        ResponseEntity<?> response = deviceService.delete(deviceId);
        if(response.getStatusCode().equals(HttpStatus.OK))
            producer.sendDeleteMessage(deviceId);
        return response;
    }

    @DeleteMapping(value = "user/{id}")
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<?> deleteAllByUserId(@PathVariable("id") UUID userId){
        deviceService.findDevicesByUserId(userId).forEach(
                device->
            producer.sendDeleteMessage(device.getId())
        );
        return deviceService.deleteDevicesByUserId(userId);
    }
}
