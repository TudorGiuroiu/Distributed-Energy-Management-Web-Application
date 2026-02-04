package ro.tuc.Chat_Microservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class MessageDTO {
    private UUID id;
    private Long timestamp;
    private String text;
    private UUID senderId;
    private UUID receiverId;
}
