package ro.tuc.ds2020.security;

import io.jsonwebtoken.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import ro.tuc.ds2020.entities.ERole;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class JwtUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(JwtUtils.class);
    private final AppProperties appProperties;
    private final SecretKey key;

    public JwtUtils(AppProperties appProperties) {
        this.appProperties = appProperties;
        this.key = new SecretKeySpec(Base64.getDecoder().decode(this.appProperties.getJwtSecret()), "HmacSHA256");
    }

    public String generateJwtToken(Authentication authentication) {
        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
        Set<ERole> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(ERole::valueOf)
                .collect(Collectors.toSet());

        MyUserDetails userPrincipal = (MyUserDetails) authentication.getPrincipal();
        return Jwts.builder()
                .subject(userPrincipal.getUsername())
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime() + appProperties.getJwtExpirationMs()))
                .signWith(key)
                .compact();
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
}
