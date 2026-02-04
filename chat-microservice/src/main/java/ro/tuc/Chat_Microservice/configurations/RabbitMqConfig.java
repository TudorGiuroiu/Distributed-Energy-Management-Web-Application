package ro.tuc.Chat_Microservice.configurations;

import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {
    public static final String USER_CHAT_QUEUE_NAME = "user-chat-queue";
}
