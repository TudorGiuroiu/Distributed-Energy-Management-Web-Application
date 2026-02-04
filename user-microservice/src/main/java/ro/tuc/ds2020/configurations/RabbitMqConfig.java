package ro.tuc.ds2020.configurations;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMqConfig {
    public static final String USER_CHAT_QUEUE_NAME = "user-chat-queue";
    public static final String USER_DEVICE_QUEUE_NAME = "user-device-queue";
    @Bean
    public Queue userDeviceQueue(){
        return new Queue(USER_DEVICE_QUEUE_NAME, false);
    }
    @Bean
    public Queue userChatQueue(){
        return new Queue(USER_CHAT_QUEUE_NAME, false);
    }
}
