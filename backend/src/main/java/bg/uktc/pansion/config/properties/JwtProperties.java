package bg.uktc.pansion.config.properties;

import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * JSON Web Token signing configuration.
 *
 * @param secret                 HMAC signing secret (must be at least 32 bytes for HS256);
 *                               random for each start when not set
 * @param issuer                 the {@code iss} claim value
 * @param accessTokenSeconds     lifetime of access tokens in seconds
 * @param refreshTokenSeconds    lifetime of refresh tokens in seconds
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        long accessTokenSeconds,
        long refreshTokenSeconds
) {
    public JwtProperties {
        if (secret == null || secret.isBlank()) {
            // Never fall back to a value from the source code: anyone could sign tokens with it.
            byte[] random = new byte[32];
            new SecureRandom().nextBytes(random);
            secret = HexFormat.of().formatHex(random);
            LoggerFactory.getLogger(JwtProperties.class)
                    .warn("JWT_SECRET is not set; using a random secret, so every restart signs users out");
        }
        if (issuer == null || issuer.isBlank()) {
            issuer = "uktc-pansion";
        }
        if (accessTokenSeconds <= 0) {
            accessTokenSeconds = 14_400; // 4 hours, matching the legacy backend
        }
        if (refreshTokenSeconds <= 0) {
            refreshTokenSeconds = 1_209_600; // 14 days
        }
    }
}
