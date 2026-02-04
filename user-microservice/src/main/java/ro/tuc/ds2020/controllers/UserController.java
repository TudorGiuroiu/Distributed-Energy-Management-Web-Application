package ro.tuc.ds2020.controllers;


import lombok.AllArgsConstructor;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2020.dtos.UserDTO;
import ro.tuc.ds2020.services.RabbitMqProducerService;
import ro.tuc.ds2020.services.UserService;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@CrossOrigin
@RequestMapping(value = "/user")
@AllArgsConstructor
public class UserController {

    private final UserService userService;
    private final RabbitMqProducerService producer;

    @GetMapping()
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<List<UserDTO>> getUsers() {
        List<UserDTO> dtos = userService.findUsers();
        for (UserDTO dto : dtos) {
            Link userLink = linkTo(methodOn(UserController.class)
                    .getUser(dto.getId())).withRel("userDetails");
            dto.add(userLink);
        }
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }

    @GetMapping(value = "/admins")
    public ResponseEntity<List<UserDTO>> getAdmins() {
        List<UserDTO> userDTOList = userService.findUsersWithRoleAdmin();
        return new ResponseEntity<>(userDTOList, HttpStatus.OK);
    }

    @PostMapping()
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<UserDTO> insertProsumer(@Valid @RequestBody UserDTO userDTO) {
        ResponseEntity<UserDTO> response = userService.insert(userDTO);
        if(response.getStatusCode() == HttpStatus.OK)
            producer.sendInsertMessage(response.getBody().getId());
        return response;
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable("id") UUID userId) {
        return userService.findUserById(userId);
    }

    @PutMapping(value = "/{id}")
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<UserDTO> updateUser(@PathVariable("id") UUID userId, @RequestBody UserDTO userDTO){
        return userService.update(userId, userDTO);
    }

    @DeleteMapping(value = "/{id}")
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<?> delete(@PathVariable("id") UUID userId){
        ResponseEntity<?> response = userService.delete(userId);
        if(response.getStatusCode() == HttpStatus.OK)
            producer.sendDeleteMessage(userId);
        return response;
    }
}
