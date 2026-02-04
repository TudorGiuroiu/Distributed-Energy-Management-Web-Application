package ro.tuc.Mon_Comm_Microservice.controllers;

import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.tuc.Mon_Comm_Microservice.dtos.ConsumptionDTO;
import ro.tuc.Mon_Comm_Microservice.services.HourlyConsumptionService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping(value = "/consumption")
@AllArgsConstructor
public class ConsumptionController {
    private final HourlyConsumptionService consumptionService;

    @GetMapping(value = "/user/{id}/{day}")
    public ResponseEntity<List<ConsumptionDTO>> getHourlyConsumptionsByUserId(
            @PathVariable("id") UUID userId,
            @PathVariable("day") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day
    ){
        List<ConsumptionDTO> consumptionDTOS = consumptionService.findConsumptionsByUserId(userId, day);
        return new ResponseEntity<>(consumptionDTOS, HttpStatus.OK);
    }
}
