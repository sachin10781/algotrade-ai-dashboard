
package com.algotrade.angelone;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
public class AngelOneService {

    private static final String LOGIN_URL =
        "https://apiconnect.angelone.in/rest/auth/angelbroking/user/v1/loginByPassword";

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
    .connectTimeout(java.time.Duration.ofSeconds(15))
    .build();

    @Value("${ANGEL_API_KEY}")
    private String apiKey;

    @Value("${ANGEL_CLIENT_CODE}")
    private String clientCode;

    @Value("${ANGEL_PIN}")
    private String pin;

    @Value("${ANGEL_TOTP_SECRET}")
    private String totpSecret;

    private volatile String jwtToken;
    private volatile String refreshToken;
    private volatile String feedToken;

    public synchronized boolean authenticate() throws Exception {

        String totp = generateTotp(totpSecret);

        String requestBody = mapper.writeValueAsString(
            Map.of(
                "clientcode", clientCode,
                "password", pin,
                "totp", totp
            )
        );

        HttpRequest request = HttpRequest.newBuilder()
            .timeout(java.time.Duration.ofSeconds(30))
            .uri(URI.create(LOGIN_URL))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header("X-UserType", "USER")
            .header("X-SourceID", "WEB")
            .header("X-PrivateKey", apiKey)
            .header("X-ClientLocalIP", "127.0.0.1")
            .header("X-ClientPublicIP", "127.0.0.1")
            .header("X-MACAddress", "00:00:00:00:00:00")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        JsonNode result = mapper.readTree(response.body());

        if (response.statusCode() == 200
                && result.path("status").asBoolean(false)) {

            JsonNode data = result.path("data");

            jwtToken = data.path("jwtToken").asText();
            refreshToken = data.path("refreshToken").asText();
            feedToken = data.path("feedToken").asText();

            if (jwtToken.isBlank() || feedToken.isBlank()) {
                throw new IllegalStateException(
                    "Angel One returned an incomplete session."
                );
            }

            return true;
        }

        throw new IllegalStateException(
            "Angel One authentication failed. HTTP status: "
                + response.statusCode()
                + ", error: "
                + result.path("message").asText("Unknown error")
        );
    }

    private String generateTotp(String secret) throws Exception {

        byte[] key = decodeBase32(secret);
        long counter = Instant.now().getEpochSecond() / 30;

        byte[] counterBytes = ByteBuffer.allocate(8)
            .putLong(counter)
            .array();

        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(key, "HmacSHA1"));

        byte[] hash = mac.doFinal(counterBytes);

        int offset = hash[hash.length - 1] & 0x0f;

        int binary =
            ((hash[offset] & 0x7f) << 24)
            | ((hash[offset + 1] & 0xff) << 16)
            | ((hash[offset + 2] & 0xff) << 8)
            | (hash[offset + 3] & 0xff);

        int otp = binary % 1_000_000;

        return String.format("%06d", otp);
    }

    private byte[] decodeBase32(String secret) {

        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
        String value = secret.replace(" ", "")
            .replace("=", "")
            .toUpperCase();

        java.io.ByteArrayOutputStream output =
            new java.io.ByteArrayOutputStream();

        int buffer = 0;
        int bitsLeft = 0;

        for (char c : value.toCharArray()) {
            int index = alphabet.indexOf(c);

            if (index < 0) {
                throw new IllegalArgumentException(
                    "Invalid TOTP secret format."
                );
            }

            buffer = (buffer << 5) | index;
            bitsLeft += 5;

            if (bitsLeft >= 8) {
                output.write((buffer >> (bitsLeft - 8)) & 0xff);
                bitsLeft -= 8;
            }
        }

        return output.toByteArray();
    }

    public boolean isAuthenticated() {
        return jwtToken != null && !jwtToken.isBlank();
    }

    public String getJwtToken() {
        return jwtToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getFeedToken() {
        return feedToken;
    }
}
