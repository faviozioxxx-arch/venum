package dev.venom.client.license;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;

public final class LicenseClient {
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("venom-license.properties");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private LicenseClient() { }

    public static String endpoint() {
        Properties p = new Properties();
        if (Files.exists(CONFIG)) {
            try (var reader = Files.newBufferedReader(CONFIG)) { p.load(reader); }
            catch (IOException ignored) { }
        }
        return p.getProperty("verify_endpoint", "").trim();
    }

    public static CompletableFuture<Result> verify(String key) {
        String endpoint = endpoint();
        if (endpoint.isBlank()) return CompletableFuture.completedFuture(new Result(false, "Set verify_endpoint in config/venom-license.properties", ""));
        try {
            JsonObject body = new JsonObject();
            body.addProperty("key", key.trim());
            HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(12))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                    .build();
            return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        try {
                            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                            boolean valid = response.statusCode() == 200 && json.has("valid") && json.get("valid").getAsBoolean();
                            return new Result(valid, json.has("message") ? json.get("message").getAsString() : "No server message", json.has("expires_at") ? json.get("expires_at").getAsString() : "");
                        } catch (RuntimeException ex) { return new Result(false, "Invalid response from license server", ""); }
                    }).exceptionally(ex -> new Result(false, "Could not reach license server", ""));
        } catch (IllegalArgumentException ex) {
            return CompletableFuture.completedFuture(new Result(false, "Invalid verify_endpoint URL", ""));
        }
    }

    public record Result(boolean valid, String message, String expiresAt) { }
}
