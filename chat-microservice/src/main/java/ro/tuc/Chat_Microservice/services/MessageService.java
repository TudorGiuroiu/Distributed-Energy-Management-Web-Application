package ro.tuc.Chat_Microservice.services;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import ro.tuc.Chat_Microservice.dtos.MessageDTO;
import ro.tuc.Chat_Microservice.entities.Message;
import ro.tuc.Chat_Microservice.entities.User;
import ro.tuc.Chat_Microservice.mappers.MessageMapper;
import ro.tuc.Chat_Microservice.repositories.MessageRepository;
import ro.tuc.Chat_Microservice.repositories.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MessageService.class);
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final MessageMapper messageMapper;

    public List<MessageDTO> findMessages(UUID adminId, UUID clientId) {
        return messageRepository
                .findAllByChatters(adminId, clientId)
                .stream()
                .map(messageMapper::messageToMessageDTO)
                .toList();
    }

    public ResponseEntity<MessageDTO> insert(MessageDTO messageDTO) {
        Optional<User> senderOptional = userRepository.findById(messageDTO.getSenderId());
        Optional<User> receiverOptional = userRepository.findById(messageDTO.getReceiverId());

        if(senderOptional.isEmpty()){
            LOGGER.debug("User with id {} was not found in db", messageDTO.getSenderId());
            return ResponseEntity.notFound().build();
        }

        if(receiverOptional.isEmpty()){
            LOGGER.debug("User with id {} was not found in db", messageDTO.getReceiverId());
            return ResponseEntity.notFound().build();
        }

        Message newMessage = Message.builder()
                .text(messageDTO.getText())
                .sender(senderOptional.get())
                .receiver(receiverOptional.get())
                .timestamp(messageDTO.getTimestamp())
                .build();

        Message resultedMessage = messageRepository.save(newMessage);
        LOGGER.debug("Message with id {} was inserted in db", resultedMessage.getId());
        return ResponseEntity.ok(messageMapper.messageToMessageDTO(resultedMessage));
    }
}
