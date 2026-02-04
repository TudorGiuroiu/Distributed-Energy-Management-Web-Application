package ro.tuc.Chat_Microservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.Chat_Microservice.entities.User;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
}
