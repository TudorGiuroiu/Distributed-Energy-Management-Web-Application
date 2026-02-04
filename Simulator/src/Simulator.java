import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.util.concurrent.TimeoutException;

public class Simulator {
    private final static int SLEEP_TIME_MILLIS = 10000;
    private final static String FILE_PATH = "sensor.csv";
    private final static String URI = "amqps://qribujal:MNHoTPaMMDYIOFGvUaXYVK-dwp8hJ0gi@cow.rmq2.cloudamqp.com/qribujal";
    private final static String USERNAME = "qribujal";
    private final static String PASSWORD = "MNHoTPaMMDYIOFGvUaXYVK-dwp8hJ0gi";
    private final static String QUEUE_NAME = "measurements_queue";
    private static final Logger LOGGER = LoggerFactory.getLogger(Simulator.class);

    public static void main(String[] args) throws IOException, TimeoutException, URISyntaxException, NoSuchAlgorithmException, KeyManagementException {
        UUID uuid;
        if (args.length == 1) {
            try {
                uuid = UUID.fromString(args[0]);
                LOGGER.info("Received UUID {}", uuid);
            } catch (IllegalArgumentException e) {
                LOGGER.error("Invalid UUID format");
                return;
            }
        } else {
            LOGGER.error("UUID not provided as argument");
            return;
        }

        ConnectionFactory factory = new ConnectionFactory();
        factory.setUri(URI);
        factory.setUsername(USERNAME);
        factory.setPassword(PASSWORD);

        Connection conn = null;
        Channel channel = null;
        try {
            conn = factory.newConnection();
            channel = conn.createChannel();

            channel.queueDeclarePassive(QUEUE_NAME);

            File file = new File(FILE_PATH);
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String message = generateMessage(line, uuid);
                    channel.basicPublish("", QUEUE_NAME, null, message.getBytes());
                    LOGGER.info("Sent message \"{}\"", message);
                    Thread.sleep(SLEEP_TIME_MILLIS);
                }
            } catch (IOException e) {
                LOGGER.info("Error reading from file");
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            assert channel != null;
            channel.close();
            conn.close();
        }
    }

    private static String generateMessage(String measurementValue, UUID deviceId){
        long currentTimeMillis = System.currentTimeMillis();

        return "{"
                + "\"timestamp\":\"" + currentTimeMillis + "\","
                + "\"device_id\":\"" + deviceId.toString() + "\","
                + "\"measurement_value\":" + measurementValue
                + "}";
    }
}
