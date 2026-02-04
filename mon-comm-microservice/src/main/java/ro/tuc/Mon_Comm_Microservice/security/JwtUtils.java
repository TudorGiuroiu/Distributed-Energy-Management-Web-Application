package ro.tuc.Mon_Comm_Microservice.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

@Component
public class JwtUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(JwtUtils.class);
    private final AppProperties appProperties;
    private final SecretKey key;

    public JwtUtils(AppProperties appProperties) {
        this.appProperties = appProperties;
        this.key = new SecretKeySpec(Base64.getDecoder().decode(this.appProperties.getJwtSecret()), "HmacSHA256");
    }

    public boolean validateJwt(String jwt) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(jwt);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            LOGGER.error("Invalid jwt signature: {}", e.getMessage());
        }
        return false;
    }

    public String getUsernameFromJwt(String jwt){
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(jwt).getPayload().getSubject();
    }

    @SuppressWarnings("unchecked")
    public Set<String> getAuthoritiesFromJwt(String jwt){
        return new HashSet<>((ArrayList<String>) Jwts.parser().verifyWith(key).build().parseSignedClaims(jwt).getPayload().get("roles"));
    }
}