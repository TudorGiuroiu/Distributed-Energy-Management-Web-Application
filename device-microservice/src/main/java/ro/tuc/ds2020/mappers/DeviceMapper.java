package ro.tuc.ds2020.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.springframework.context.annotation.Bean;
import ro.tuc.ds2020.dtos.DeviceDTO;
import ro.tuc.ds2020.entities.Device;

@Mapper(componentModel = "spring")
public interface DeviceMapper {
    @Mapping(source = "device.user.id", target = "userId")
    DeviceDTO deviceToDeviceDTO(Device device);
}
