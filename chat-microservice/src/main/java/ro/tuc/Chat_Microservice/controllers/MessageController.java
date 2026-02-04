package ro.tuc.Chat_Microservice.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.tuc.Chat_Microservice.dtos.MessageDTO;
import ro.tuc.Chat_Microservice.services.MessageService;

import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping(value = "/message")
@AllArgsConstructor
public class MessageController {
    private final MessageService messageService;

    @GetMapping(value = "/{admin_id}/{client_id}")
    public ResponseEntity<List<MessageDTO>> getMessages(
            @PathVariable("admin_id") UUID adminId,
            @PathVariable("client_id") UUID clientId
    ){
        List<MessageDTO> dtos = messageService.findMessages(adminId, clientId);
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }

    @PostMapping()
    public ResponseEntity<MessageDTO> insertMessage(@RequestBody MessageDTO messageDTO) {
        return messageService.insert(messageDTO);
    }
}
