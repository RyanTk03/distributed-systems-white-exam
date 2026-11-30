package ma.enset.ecom.orderservice.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

/**
 * customer-service et inventory-service sont sécurisés : chaque appel Feign doit porter un token.
 * - Appel déclenché par un utilisateur : on relaie SON token.
 * - Appel interne (sans requête HTTP entrante) : on signe un token de service court (5 min).
 */
@Configuration
public class FeignAuthConfig {

    private final JwtEncoder encoder;

    public FeignAuthConfig(@Value("${jwt.secret}") String secret) {
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    RequestInterceptor bearerTokenInterceptor() {
        return template -> {
            String incoming = null;
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                incoming = attrs.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            }
            template.header(HttpHeaders.AUTHORIZATION, incoming != null ? incoming : "Bearer " + serviceToken());
        };
    }

    private String serviceToken() {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("order-service")
                .subject("order-service")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .claim("roles", List.of("ADMIN"))
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}
