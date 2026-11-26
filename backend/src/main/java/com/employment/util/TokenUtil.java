package com.employment.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Lightweight HMAC-SHA256 stateless token generator using standard JDK crypto APIs.
 */
@Component
public class TokenUtil {

    @Value("${app.auth.secret:graduate-employment-default-dev-secret-change-me}")
    private String secret;

    private static final long TOKEN_TTL_MS = 7L * 24 * 60 * 60 * 1000;

    public String generateToken(String role, Integer userId, String principal) {
        try {
            long exp = System.currentTimeMillis() + TOKEN_TTL_MS;
            String header = base64Url("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
            String payloadJson = String.format(
                    "{\"sub\":\"%s\",\"role\":\"%s\",\"uid\":%d,\"exp\":%d}",
                    escapeJson(principal), escapeJson(role), userId != null ? userId : 0, exp);
            String payload = base64Url(payloadJson);
            String unsigned = header + "." + payload;
            String sig = sign(unsigned);
            return unsigned + "." + sig;
        } catch (Exception e) {
            return "token-" + role + "-" + userId;
        }
    }

    private String sign(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(key);
        byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
    }

    private String base64Url(String raw) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
