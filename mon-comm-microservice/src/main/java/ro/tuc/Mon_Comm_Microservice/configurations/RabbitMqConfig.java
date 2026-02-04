package ro.tuc.Mon_Comm_Microservice.configurations;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {
    public static final String MEASUREMENTS_QUEUE_NAME = "measurements_queue";
    public static final String DEVICE_MONITOR_QUEUE_NAME = "device-monitor-queue";
    @Bean
    public Queue measurementsQueue(){
        return new Queue(MEASUREMENTS_QUEUE_NAME, false);
    }
    @Bean
    public Queue deviceMonitorQueue(){
        return new Queue(DEVICE_MONITOR_QUEUE_NAME, false);
    }
}
