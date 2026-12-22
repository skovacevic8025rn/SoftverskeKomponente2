package rs.raf.client;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.swing.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

class ApiClient {

    private static final String BASE = "http://localhost:8080";

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    String token;

    String field(String json, String name) {
        return mapper.readTree(json).path(name).asString("");
    }

    List<Object[]> rows(String json, String... names) {
        List<Object[]> rows = new ArrayList<>();
        for (JsonNode node : mapper.readTree(json)) {
            Object[] row = new Object[names.length];
            for (int i = 0; i < names.length; i++) {
                row[i] = node.path(names[i]).asString("");
            }
            rows.add(row);
        }
        return rows;
    }

    private String send(String method, String path, Map<String, String> body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(BASE + path))
                .timeout(Duration.ofSeconds(10));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        HttpRequest.BodyPublisher publisher = HttpRequest.BodyPublishers.noBody();
        if (body != null) {
            request.header("Content-Type", "application/json");
            publisher = HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body));
        }
        HttpResponse<String> response = http.send(request.method(method, publisher).build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            String message = response.body().startsWith("{") ? field(response.body(), "message") : "";
            throw new RuntimeException(message.isEmpty() ? "Greska " + response.statusCode() : message);
        }
        return response.body();
    }

    // body == null znaci GET, inace POST
    void call(String path, Map<String, String> body, Consumer<String> onSuccess) {
        run(body == null ? "GET" : "POST", path, body, onSuccess);
    }

    void put(String path, Map<String, String> body, Consumer<String> onSuccess) {
        run("PUT", path, body, onSuccess);
    }

    private void run(String method, String path, Map<String, String> body, Consumer<String> onSuccess) {
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return send(method, path, body);
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception e) {
                    String message = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    JOptionPane.showMessageDialog(null,
                            message != null ? message : "Server nije dostupan.",
                            "Greska", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}