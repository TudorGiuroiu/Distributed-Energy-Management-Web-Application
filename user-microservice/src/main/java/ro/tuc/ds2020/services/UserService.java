package ro.tuc.ds2020.services;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.dtos.UserDTO;
import ro.tuc.ds2020.entities.ERole;
import ro.tuc.ds2020.entities.Role;
import ro.tuc.ds2020.entities.User;
import ro.tuc.ds2020.mappers.UserMapper;
import ro.tuc.ds2020.repositories.RoleRepository;
import ro.tuc.ds2020.repositories.UserRepository;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    @Autowired
    private final PasswordEncoder passwordEncoder;

    public List<UserDTO> findUsers() {
        return userRepository.findAll().stream().map(userMapper::userToUserDTO).toList();
    }

    public List<UserDTO> findUsersWithRoleAdmin() {
        Optional<Role> adminRole = roleRepository.findByName(ERole.ADMINISTRATOR);
        if(adminRole.isPresent())
        {
            LOGGER.info("Role {} was found in db", ERole.ADMINISTRATOR);
            return userRepository.findByRolesContaining(adminRole.get()).stream().map(userMapper::userToUserDTO).toList();
        }
        else
        {
            LOGGER.info("Role {} was not found in db", ERole.ADMINISTRATOR);
            return new ArrayList<>();
        }
    }

    public ResponseEntity<UserDTO> findUserById(UUID id) {

        return userRepository.findById(id)
                .map(user -> {
                    LOGGER.info("User with id {} was found in db", id);
                    return userMapper.userToUserDTO(user);
                })
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    LOGGER.error("User with id {} was not found in db", id);
                    return ResponseEntity.notFound().build();
                });
    }

    public ResponseEntity<UserDTO> insert(UserDTO userDTO) {

        Set<Role> roles = roleRepository.findByNameIsIn(userDTO.getRoles());

        User newUser = User.builder()
                .name(userDTO.getName())
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .roles(roles)
                .build();

        User resultedUser = userRepository.save(newUser);
        LOGGER.debug("User with id {} was inserted in db", resultedUser.getId());
        return ResponseEntity.ok(userMapper.userToUserDTO(resultedUser));
    }

    public ResponseEntity<UserDTO> update(UUID id, UserDTO userDTO) {

        Optional<User> userOptional = userRepository.findById(id);

        if(userOptional.isEmpty())
        {
            LOGGER.error("User with id {} was not found in db", id);
            return ResponseEntity.notFound().build();
        }

        Set<Role> roles = roleRepository.findByNameIsIn(userDTO.getRoles());

        User updatedUser = User.builder()
                    .id(id)
                    .name(userDTO.getName())
                    .password(Objects.equals(userDTO.getPassword(), "") ? userOptional.get().getPassword() : passwordEncoder.encode(userDTO.getPassword()))
                    .roles(roles)
                    .build();

        User resultedUser = userRepository.save(updatedUser);
        LOGGER.debug("User with id {} was updated in db", resultedUser.getId());

        return ResponseEntity.ok(userMapper.userToUserDTO(resultedUser));
    }

    public ResponseEntity<?> delete(UUID id){

        return userRepository.findById(id)
                .map(user -> {
                    userRepository.deleteById(id);
                    LOGGER.debug("User with id {} was deleted from db", id);
                    return ResponseEntity.ok().build();
                })
                .orElseGet(() -> {
                    LOGGER.debug("User with id {} was not found in db", id);
                    return ResponseEntity.notFound().build();
                });
    }
}
