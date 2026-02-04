package ro.tuc.Chat_Microservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ro.tuc.Chat_Microservice.entities.Message;
import ro.tuc.Chat_Microservice.entities.User;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    @Query("""
    SELECT m
    FROM Message m
    WHERE
        (m.sender.id = :adminId AND m.receiver.id = :clientId) OR
        (m.sender.id = :clientId AND m.receiver.id = :adminId)
    ORDER BY m.timestamp ASC
    """)
    List<Message> findAllByChatters(UUID adminId, UUID clientId);
}
