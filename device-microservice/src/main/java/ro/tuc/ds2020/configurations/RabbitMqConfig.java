package ro.tuc.ds2020.configurations;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMqConfig {
    public static final String DEVICE_MONITOR_QUEUE_NAME = "device-monitor-queue";
    public static final String USER_DEVICE_QUEUE_NAME = "user-device-queue";
    @Bean
    public Queue queue(){
        return new Queue(USER_DEVICE_QUEUE_NAME, false);
    }
}
