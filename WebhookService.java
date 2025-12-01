package com.example.webhooksql;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;
import java.util.Optional;

@Service
public class WebhookService {

    private final WebClient webClient;

    @Value("${webhook.generator.url}")
    private String generatorUrl;

    @Value("${webhook.generator.requestBody}")
    private String generatorRequestBody;

    public WebhookService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    /**
     * Step 1: Call webhook generator and return JSON response as Map.
     */
    public Map<String, Object> generateWebhook() {
        return webClient.post()
                .uri(generatorUrl)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(generatorRequestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    /**
     * Extract callback URL from response.
     */
    public Optional<String> extractCallbackUrl(Map<String, Object> resp) {
        String[] keys = {"webhook", "callbackUrl", "callback_url", "webhookUrl", "webhook_url", "url"};

        for (String k : keys) {
            Object v = resp.get(k);
            if (v instanceof String && !((String) v).isBlank()) {
                return Optional.of((String) v);
            }
        }

        // Check nested "data"
        Object data = resp.get("data");
        if (data instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) data;
            for (String k : keys) {
                Object v = map.get(k);
                if (v instanceof String && !((String) v).isBlank()) {
                    return Optional.of((String) v);
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Extract JWT access token from response.
     */
    public Optional<String> extractAccessToken(Map<String, Object> resp) {
        String[] keys = {"accessToken", "access_token", "token", "jwt"};

        for (String k : keys) {
            Object v = resp.get(k);
            if (v instanceof String && !((String) v).isBlank()) {
                return Optional.of((String) v);
            }
        }

        // Check nested "data"
        Object data = resp.get("data");
        if (data instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) data;
            for (String k : keys) {
                Object v = map.get(k);
                if (v instanceof String && !((String) v).isBlank()) {
                    return Optional.of((String) v);
                }
            }
        }

        return Optional.empty();
    }
}
