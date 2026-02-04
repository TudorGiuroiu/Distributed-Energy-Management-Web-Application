package ro.tuc.Chat_Microservice.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ro.tuc.Chat_Microservice.dtos.MessageDTO;
import ro.tuc.Chat_Microservice.entities.Message;

@Mapper(componentModel = "spring")
public interface MessageMapper {
    @Mapping(source = "message.sender.id", target = "senderId")
    @Mapping(source = "message.receiver.id", target = "receiverId")
    MessageDTO messageToMessageDTO(Message message);
}
