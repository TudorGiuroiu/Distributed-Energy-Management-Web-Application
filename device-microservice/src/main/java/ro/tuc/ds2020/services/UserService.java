package ro.tuc.ds2020.services;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.dtos.DeviceDTO;
import ro.tuc.ds2020.entities.User;
import ro.tuc.ds2020.mappers.DeviceMapper;
import ro.tuc.ds2020.repositories.DeviceRepository;
import ro.tuc.ds2020.repositories.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;

    public List<User> findUserIds(){
        return userRepository.findAll().stream().toList();
    }

    public ResponseEntity<User> findUserById(UUID id){
        return userRepository.findById(id)
                .map(userId -> {
                    LOGGER.info("User with id {} was found in db", id);
                    return userId;
                })
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    LOGGER.info("User with id {} was not found in db", id);
                    return ResponseEntity.notFound().build();
                });
    }

    public ResponseEntity<User> insert(User user){
        User newUserId = User.builder()
                .id(user.getId())
                .build();

        User resultedUserId = userRepository.save(newUserId);
        LOGGER.debug("User with id {} was inserted in db", resultedUserId.getId());
        return ResponseEntity.ok(resultedUserId);
    }

    public ResponseEntity<Object> delete(UUID id) {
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
