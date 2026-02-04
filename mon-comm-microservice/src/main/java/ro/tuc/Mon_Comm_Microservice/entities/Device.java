package ro.tuc.Mon_Comm_Microservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class Device{
    @Id
    private UUID id;

    @Column(name = "maximum_hourly_energy_consumption", nullable = false)
    private Float maximumHourlyEnergyConsumption;

    @JoinColumn(name = "user_id", nullable = false)
    private UUID userId;
}
