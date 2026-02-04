package ro.tuc.Mon_Comm_Microservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.Mon_Comm_Microservice.entities.Device;

import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {
}
