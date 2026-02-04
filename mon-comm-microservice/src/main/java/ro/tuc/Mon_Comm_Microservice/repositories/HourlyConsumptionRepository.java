package ro.tuc.Mon_Comm_Microservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ro.tuc.Mon_Comm_Microservice.entities.Device;
import ro.tuc.Mon_Comm_Microservice.entities.HourlyConsumption;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumption, UUID> {
    Optional<HourlyConsumption> findByDeviceAndTimestamp(Device device, long timestamp);
    @Query("""
        SELECT hc
        FROM HourlyConsumption hc
        JOIN hc.device d
        WHERE d.userId = :userId
          AND hc.timestamp BETWEEN :startTime AND :endTime
    """)
    List<HourlyConsumption> findAllByUserAndDay(UUID userId, Long startTime, Long endTime);

}
