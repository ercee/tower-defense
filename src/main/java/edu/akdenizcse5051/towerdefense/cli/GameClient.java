package edu.akdenizcse5051.towerdefense.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.Map;

/** Minimal HTTP client for the game API; works on raw JSON trees. */
public class GameClient {

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String baseUrl;

    public GameClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public JsonNode init() {
        return send("POST", "/api/game/init", null);
    }

    public JsonNode info() {
        return send("GET", "/api/game/info", null);
    }

    public JsonNode state() {
        return send("GET", "/api/game/state", null);
    }

    public JsonNode tick(double deltaTime) {
        return send("POST", "/api/game/tick", Map.of("deltaTime", deltaTime));
    }

    public JsonNode nextWave() {
        return send("POST", "/api/waves/next", null);
    }

    public JsonNode buildTower(String type, int x, int y) {
        return send("POST", "/api/towers", Map.of("type", type, "x", x, "y", y));
    }

    public JsonNode upgradeTower(String towerId, String upgradeType) {
        return send("POST", "/api/towers/" + towerId + "/upgrade",
                Map.of("upgradeType", upgradeType));
    }

    public JsonNode changeStrategy(String towerId, String strategy) {
        return send("PUT", "/api/towers/" + towerId + "/strategy",
                Map.of("strategy", strategy));
    }

    private JsonNode send(String method, String path, Object body) {
        try {
            HttpRequest.BodyPublisher publisher = body == null
                    ? BodyPublishers.noBody()
                    : BodyPublishers.ofString(mapper.writeValueAsString(body));
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .header("Content-Type", "application/json")
                    .method(method, publisher)
                    .build();
            HttpResponse<String> response = http.send(request, BodyHandlers.ofString());
            JsonNode json = mapper.readTree(response.body());
            if (response.statusCode() >= 400) {
                throw new ApiException(response.statusCode(),
                        json.path("error").asText("request failed"));
            }
            return json;
        } catch (IOException e) {
            throw new ApiException(0, "Cannot reach " + baseUrl + " - is the server running?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "Interrupted");
        }
    }
}
