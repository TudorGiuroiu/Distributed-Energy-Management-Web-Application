package ro.tuc.Mon_Comm_Microservice.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ro.tuc.Mon_Comm_Microservice.dtos.ConsumptionDTO;
import ro.tuc.Mon_Comm_Microservice.entities.HourlyConsumption;

@Mapper(componentModel = "spring")
public interface ConsumptionMapper {
    @Mapping(source = "device.id", target = "deviceId")
    ConsumptionDTO hourlyConsumptionToConsumptionDTO(HourlyConsumption hourlyConsumption);
}
