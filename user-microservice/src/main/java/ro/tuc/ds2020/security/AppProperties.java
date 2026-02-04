package ro.tuc.ds2020.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix = "app")
@Data
public class AppProperties {

    private String jwtSecret;
    private long jwtExpirationMs;
}
