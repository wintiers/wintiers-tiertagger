package com.wintiers.tiertagger.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.wintiers.tiertagger.tier.Tier;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

public final class WinTiersApi {
    public static final String WEBSITE = "https://wintiers.com";
    public static final int BATCH_LIMIT = 64;

    private static final String DEFAULT_BASE_URL = WEBSITE + "/api/tagger/v1";
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();
    private final String baseUrl;
    private final String userAgent;

    public WinTiersApi(String modVersion) {
        this.baseUrl = System.getProperty("wintiers.api", DEFAULT_BASE_URL).replaceAll("/+$", "");
        this.userAgent = "WinTiersTierTagger/" + modVersion;
    }

    public static boolean isValidName(String name) {
        return name != null && NAME.matcher(name).matches();
    }

    public CompletableFuture<List<GameMode>> gameModes() {
        return send(get("/gamemodes")).thenApply(response -> {
            JsonObject body = expectOk(response).getAsJsonObject();
            List<GameMode> modes = new ArrayList<>();
            for (JsonElement element : body.getAsJsonArray("gamemodes")) {
                JsonObject mode = element.getAsJsonObject();
                modes.add(new GameMode(mode.get("id").getAsString(), mode.get("name").getAsString()));
            }
            return modes;
        });
    }

    public CompletableFuture<Optional<PlayerProfile>> profile(UUID uuid) {
        return fetchProfile("/players/" + uuid);
    }

    public CompletableFuture<Optional<PlayerProfile>> profile(String name) {
        if (!isValidName(name)) {
            return CompletableFuture.completedFuture(Optional.empty());
        }
        return fetchProfile("/players/name/" + URLEncoder.encode(name, StandardCharsets.UTF_8));
    }

    public CompletableFuture<Map<UUID, PlayerTiers>> tiers(Collection<UUID> uuids) {
        if (uuids.isEmpty() || uuids.size() > BATCH_LIMIT) {
            throw new IllegalArgumentException("Between 1 and " + BATCH_LIMIT + " players per request");
        }
        JsonArray list = new JsonArray();
        uuids.forEach(uuid -> list.add(uuid.toString()));
        JsonObject payload = new JsonObject();
        payload.add("uuids", list);

        HttpRequest request = request("/players/batch")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        return send(request).thenApply(response -> {
            JsonObject players = expectOk(response).getAsJsonObject().getAsJsonObject("players");
            Map<UUID, PlayerTiers> result = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : players.entrySet()) {
                JsonObject player = entry.getValue().getAsJsonObject();
                result.put(UUID.fromString(entry.getKey()), new PlayerTiers(
                        player.get("name").getAsString(),
                        optionalString(player, "region"),
                        parseTiers(player.getAsJsonObject("tiers")),
                        parseTiers(optionalObject(player, "peakTiers"))));
            }
            return result;
        });
    }

    private CompletableFuture<Optional<PlayerProfile>> fetchProfile(String path) {
        return send(get(path)).thenApply(response -> {
            if (response.statusCode() == 404) {
                return Optional.empty();
            }
            JsonObject body = expectOk(response).getAsJsonObject();
            JsonElement position = body.get("position");
            return Optional.of(new PlayerProfile(
                    UUID.fromString(body.get("uuid").getAsString()),
                    body.get("name").getAsString(),
                    optionalString(body, "region"),
                    body.get("points").getAsInt(),
                    body.get("title").getAsString(),
                    position == null || position.isJsonNull() ? null : position.getAsInt(),
                    body.get("rankedPlayers").getAsInt(),
                    parseTiers(body.getAsJsonObject("tiers")),
                    parseTiers(optionalObject(body, "peakTiers"))));
        });
    }

    private HttpRequest get(String path) {
        return request(path).GET().build();
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(TIMEOUT)
                .header("Accept", "application/json")
                .header("User-Agent", userAgent);
    }

    private CompletableFuture<HttpResponse<String>> send(HttpRequest request) {
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static JsonElement expectOk(HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            throw new ApiException(response.statusCode());
        }
        return JsonParser.parseString(response.body());
    }

    private static Map<String, Tier> parseTiers(JsonObject tiers) {
        Map<String, Tier> result = new LinkedHashMap<>();
        if (tiers != null) {
            for (Map.Entry<String, JsonElement> entry : tiers.entrySet()) {
                Tier.parse(entry.getValue().getAsString()).ifPresent(tier -> result.put(entry.getKey(), tier));
            }
        }
        return result;
    }

    private static JsonObject optionalObject(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : null;
    }

    private static String optionalString(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? null : value.getAsString();
    }

    public static final class ApiException extends RuntimeException {
        private final int status;

        public ApiException(int status) {
            super("WinTiers API responded with HTTP " + status);
            this.status = status;
        }

        public int status() {
            return status;
        }

        public boolean isRateLimited() {
            return status == 429;
        }
    }
}
