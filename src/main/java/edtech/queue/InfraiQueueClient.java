package edtech.queue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Small REST client for the queue calls used by the worker. */
public final class InfraiQueueClient {
    private static final String BASE = "https://api.infrai.cc";
    private final HttpClient http;
    private final String key;

    public InfraiQueueClient(HttpClient http, String key) {
        this.http = http;
        this.key = key;
    }

    public String consume(String queue, int maxMessages, int visibilityTimeout)
            throws IOException, InterruptedException {
        return request("POST", "/v1/queue/consume", "{\"queue\":\"" + quote(queue)
                + "\",\"max_messages\":" + maxMessages
                + ",\"visibility_timeout\":" + visibilityTimeout + "}");
    }

    public String ack(String queue, String messageId) throws IOException, InterruptedException {
        return request("POST", "/v1/queue/ack", "{\"queue\":\"" + quote(queue)
                + "\",\"message_id\":\"" + quote(messageId) + "\"}");
    }

    public String nack(String queue, String messageId) throws IOException, InterruptedException {
        return request("POST", "/v1/queue/nack", "{\"queue\":\"" + quote(queue)
                + "\",\"message_id\":\"" + quote(messageId) + "\"}");
    }

    private String request(String method, String path, String body)
            throws IOException, InterruptedException {
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + path))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            boolean ok = envelope.contains("\"ok\":true");
            if (response.statusCode() == 429 && attempt < 3) {
                Thread.sleep(500L * (1L << attempt));
                continue;
            }
            if (response.statusCode() >= 500) {
                throw new IOException("Infrai queue transport response: " + response.statusCode());
            }
            if (!ok) {
                throw new IOException("Infrai queue rejected request: " + envelope);
            }
            return envelope;
        }
        throw new IOException("queue request exhausted retries");
    }

    private static String quote(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
