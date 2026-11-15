package com.example.fieldservice;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class InfraiHttpClient {
    public static final String BASE_URL = "https://api.infrai.cc/v1";
    private final String key;
    private final HttpClient client;

    public InfraiHttpClient(String key) {
        this.key = key;
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String send(String method, String path, String body) throws IOException, InterruptedException {
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json");
            builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (envelope.contains("\"ok\":false")) {
                throw new InfraiException(envelope, response.statusCode());
            }
            if (response.statusCode() == 429 && attempt < 3) {
                long retryAfter = response.headers().firstValueAsLong("Retry-After").orElse(1L);
                Thread.sleep(Math.max(retryAfter * 1000L, (1L << attempt) * 250L));
                continue;
            }
            if (response.statusCode() >= 500) {
                throw new IOException("Infrai transport status " + response.statusCode());
            }
            return envelope;
        }
        throw new IOException("request retry budget exhausted");
    }

    public static final class InfraiException extends IOException {
        private final int status;
        public InfraiException(String envelope, int status) { super(envelope); this.status = status; }
        public int status() { return status; }
    }
}
