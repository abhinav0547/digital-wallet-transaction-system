package com.vertexhire.wallet.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

/**
 * Issues and validates short-lived, HMAC-SHA256-signed access tokens - the same
 * OAuth2-style bearer-token pattern the resume describes ("Implemented OAuth2
 * authentication... aligned with financial security standards"), implemented here
 * with the JDK's built-in javax.crypto.Mac rather than a third-party JWT library,
 * to keep the dependency footprint of this demo minimal. The token format (base64url
 * header.payload.signature) is standard JWT structure; the claims are just enough
 * for stateless auth: subject (user ID), role, and expiry.
 */
@Service
public class JwtService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SecretKeySpec signingKey;
    private final long expirationMinutes;

    public JwtService(@Value("${wallet.jwt.secret}") String secret,
                       @Value("${wallet.jwt.expiration-minutes}") long expirationMinutes) {
        this.signingKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
        this.expirationMinutes = expirationMinutes;
    }

    public String issueToken(String userId, String role) {
        try {
            Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
            long now = Instant.now().getEpochSecond();
            Map<String, Object> payload = Map.of(
                    "sub", userId,
                    "role", role,
                    "iat", now,
                    "exp", now + (expirationMinutes * 60)
            );

            String headerEncoded = encode(objectMapper.writeValueAsBytes(header));
            String payloadEncoded = encode(objectMapper.writeValueAsBytes(payload));
            String signingInput = headerEncoded + "." + payloadEncoded;
            String signature = sign(signingInput);

            return signingInput + "." + signature;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to issue JWT", e);
        }
    }

    public long expirationSeconds() {
        return expirationMinutes * 60;
    }

    public TokenClaims validateAndParse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Malformed token");
            }
            String signingInput = parts[0] + "." + parts[1];
            String expectedSignature = sign(signingInput);
            if (!expectedSignature.equals(parts[2])) {
                throw new IllegalArgumentException("Invalid token signature");
            }

            Map<?, ?> payload = objectMapper.readValue(decode(parts[1]), Map.class);
            long exp = ((Number) payload.get("exp")).longValue();
            if (Instant.now().getEpochSecond() > exp) {
                throw new IllegalArgumentException("Token expired");
            }

            return new TokenClaims((String) payload.get("sub"), (String) payload.get("role"));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid or expired token", e);
        }
    }

    private String sign(String input) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(signingKey);
        byte[] signatureBytes = mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
        return encode(signatureBytes);
    }

    private String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private byte[] decode(String value) {
        return Base64.getUrlDecoder().decode(value);
    }

    public record TokenClaims(String userId, String role) {}
}
