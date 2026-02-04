package ro.tuc.ds2020.controllers;

import lombok.AllArgsConstructor;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2020.dtos.DeviceDTO;
import ro.tuc.ds2020.entities.User;
import ro.tuc.ds2020.services.UserService;

import javax.validation.Valid;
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

    @GetMapping()
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<List<User>> getUsers() {
        List<User> users = userService.findUserIds();
        for (User user : users) {
            Link userLink = linkTo(methodOn(UserController.class)
                    .getUser(user.getId())).withRel("userDetails");
            user.add(userLink);
        }
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @PostMapping()
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<User> insertUser(@Valid @RequestBody User user) {
        return userService.insert(user);
    }

    @GetMapping(value = "/{id}")
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<User> getUser(@PathVariable("id") UUID userId) {
        return userService.findUserById(userId);
    }

    @DeleteMapping(value = "/{id}")
    @PreAuthorize("hasAuthority('ADMINISTRATOR')")
    public ResponseEntity<Object> delete(@PathVariable("id") UUID userId){
        return userService.delete(userId);
    }
}
