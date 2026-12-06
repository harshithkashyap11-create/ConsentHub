package com.consenthub.integration;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

public final class ClientCredentials {
    private final RestClient http;
    private final String clientId;
    private final String secret;
    private String token;
    private Instant refreshAt = Instant.EPOCH;

    public ClientCredentials(String tokenUrl, String clientId, String secret) {
        if (secret.isBlank()) throw new IllegalArgumentException("Missing service credential");
        this.http = client(tokenUrl);
        this.clientId = clientId;
        this.secret = secret;
    }

    public synchronized String token() {
        if (Instant.now().isBefore(refreshAt)) return token;
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        var response = http.post().contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .headers(headers -> headers.setBasicAuth(clientId, secret)).body(form)
            .retrieve().body(new ParameterizedTypeReference<Map<String, Object>>() {});
        if (response == null || !(response.get("access_token") instanceof String accessToken)
                || !(response.get("expires_in") instanceof Number lifetime))
            throw new IllegalStateException("Identity provider returned an invalid response");
        token = accessToken;
        refreshAt = Instant.now().plusSeconds(Math.max(0, lifetime.longValue() - 15));
        return token;
    }

    public static RestClient client(String url) {
        var requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(Duration.ofSeconds(3));
        requests.setReadTimeout(Duration.ofSeconds(8));
        return RestClient.builder().baseUrl(url).requestFactory(requests).build();
    }
}
