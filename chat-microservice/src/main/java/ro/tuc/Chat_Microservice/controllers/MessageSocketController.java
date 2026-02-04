package ro.tuc.Chat_Microservice.controllers;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import ro.tuc.Chat_Microservice.dtos.MessageDTO;
import ro.tuc.Chat_Microservice.entities.MessagePayload;
import ro.tuc.Chat_Microservice.enums.NotificationType;
import ro.tuc.Chat_Microservice.services.MessageService;
import ro.tuc.Chat_Microservice.services.UserService;

import java.util.UUID;

@AllArgsConstructor
@CrossOrigin
@Controller
public class MessageSocketController {
    private static final Logger LOGGER = LoggerFactory.getLogger(MessageSocketController.class);
    private final SimpMessagingTemplate messagingTemplate;
    private final MessageService messageService;

    @MessageMapping("/chat/{senderId}/{receiverId}")
    public void handleChatMessage(
            @DestinationVariable UUID senderId,
            @DestinationVariable UUID receiverId,
            MessagePayload payload) {
        if (payload.getMessageDTO() != null) {
            MessageDTO messageDTO = payload.getMessageDTO();
            String destination = String.format("/topic/%s/%s", senderId, receiverId);
            messagingTemplate.convertAndSend(destination, messageDTO);
            messageService.insert(messageDTO); // Optionally store the message in the DB
            LOGGER.info("Message {} was sent to destination {}", messageDTO, destination);
        } else if (payload.getNotificationType() != null) {
            NotificationType notificationType = payload.getNotificationType();
            String destination = String.format("/topic/%s/%s", senderId, receiverId);
            messagingTemplate.convertAndSend(destination, notificationType);
            LOGGER.info("Notification {} was sent to destination {}", notificationType, destination);
        } else {
            LOGGER.error("Unknown payload type received");
        }
    }

    @MessageMapping("/notification/{senderId}/{receiverId}")
    public void handleNotification(
            @DestinationVariable UUID senderId,
            @DestinationVariable UUID receiverId,
            NotificationType notificationType) {
        String destination = String.format("/topic/%s/%s", senderId, receiverId);
        messagingTemplate.convertAndSend(destination, notificationType);

    }
}
