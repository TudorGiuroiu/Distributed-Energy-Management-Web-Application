package ro.tuc.Mon_Comm_Microservice.dtos;

import lombok.*;

import java.util.UUID;

@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class ConsumptionDTO{
    private UUID id;
    private long timestamp;
    private float value;
    private UUID deviceId;
}
