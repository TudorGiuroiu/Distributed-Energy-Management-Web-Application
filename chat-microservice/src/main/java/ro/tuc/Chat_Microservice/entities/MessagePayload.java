package ro.tuc.Chat_Microservice.entities;

import lombok.Getter;
import ro.tuc.Chat_Microservice.dtos.MessageDTO;
import ro.tuc.Chat_Microservice.enums.NotificationType;

@Getter
public class MessagePayload {
    private MessageDTO messageDTO;
    private NotificationType notificationType;
}
