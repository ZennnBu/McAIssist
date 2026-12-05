package com.aimvortex.mcassist.ai;

import com.aimvortex.mcassist.chat.ChatHistory;
import com.aimvortex.mcassist.config.ConfigManager;
import com.aimvortex.mcassist.config.McAIConfig;
import com.aimvortex.mcassist.config.ProviderSettings;
import com.aimvortex.mcassist.config.ProviderType;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public final class AIService {
    private static final HttpClient CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(20))
        .build();

    private AIService() {
    }

    public static CompletableFuture<String> ask(String prompt) {
        List<ChatHistory.ChatLine> history = ChatHistory.snapshot();
        if (history.isEmpty() || !history.get(history.size() - 1).role().equals("You")
            || !history.get(history.size() - 1).content().equals(prompt)) {
            ChatHistory.add("You", prompt);
        }

        McAIConfig config = ConfigManager.get();
        ProviderType provider = config.selectedType();
        ProviderSettings settings = config.settingsFor(provider);

        if (settings.apiKey == null || settings.apiKey.isBlank()) {
            return CompletableFuture.failedFuture(new IllegalStateException(
                "API key missing. Open /mcai settings and add your key."));
        }
        if (settings.endpoint == null || settings.endpoint.isBlank()
            || settings.model == null || settings.model.isBlank()) {
            return CompletableFuture.failedFuture(new IllegalStateException(
                "Provider endpoint or model is empty. Check provider settings."));
        }

        try {
            HttpRequest request = createRequest(provider, settings);
            return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        throw new CompletionException(new IllegalStateException(
                            "HTTP " + response.statusCode() + ": " + safeError(response.body())));
                    }
                    return parseResponse(provider, response.body());
                });
        } catch (Exception exception) {
            return CompletableFuture.failedFuture(exception);
        }
    }

    private static HttpRequest createRequest(ProviderType provider, ProviderSettings settings) {
        String endpoint = settings.endpoint.trim();
        JsonObject body = switch (provider) {
            case OPENAI, CUSTOM -> openAiBody(settings.model);
            case CLAUDE -> claudeBody(settings.model);
            case GEMINI -> geminiBody();
        };

        if (provider == ProviderType.GEMINI) {
            endpoint = endpoint.replace("{model}", settings.model);
            String separator = endpoint.contains("?") ? "&" : "?";
            endpoint += separator + "key=" + URLEncoder.encode(settings.apiKey, StandardCharsets.UTF_8);
        }

        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(endpoint))
            .timeout(Duration.ofSeconds(90))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString()));

        switch (provider) {
            case OPENAI, CUSTOM -> builder.header("Authorization", "Bearer " + settings.apiKey);
            case CLAUDE -> builder.header("x-api-key", settings.apiKey)
                .header("anthropic-version", "2023-06-01");
            case GEMINI -> {
            }
        }
        return builder.build();
    }

    private static JsonObject openAiBody(String model) {
        JsonObject body = new JsonObject();
        body.addProperty("model", model);
        JsonArray messages = new JsonArray();
        JsonObject system = new JsonObject();
        system.addProperty("role", "system");
        system.addProperty("content", "You are McAIssist, a helpful Minecraft assistant. Give clear, safe, concise answers.");
        messages.add(system);
        for (ChatHistory.ChatLine line : ChatHistory.snapshot()) {
            JsonObject item = new JsonObject();
            item.addProperty("role", line.role().equals("You") ? "user" : "assistant");
            item.addProperty("content", line.content());
            messages.add(item);
        }
        body.add("messages", messages);
        body.addProperty("temperature", 0.7);
        return body;
    }

    private static JsonObject claudeBody(String model) {
        JsonObject body = new JsonObject();
        body.addProperty("model", model);
        body.addProperty("max_tokens", 1200);
        body.addProperty("system", "You are McAIssist, a helpful Minecraft assistant. Give clear, safe, concise answers.");
        JsonArray messages = new JsonArray();
        for (ChatHistory.ChatLine line : ChatHistory.snapshot()) {
            JsonObject item = new JsonObject();
            item.addProperty("role", line.role().equals("You") ? "user" : "assistant");
            item.addProperty("content", line.content());
            messages.add(item);
        }
        body.add("messages", messages);
        return body;
    }

    private static JsonObject geminiBody() {
        JsonObject body = new JsonObject();
        JsonArray contents = new JsonArray();
        for (ChatHistory.ChatLine line : ChatHistory.snapshot()) {
            JsonObject content = new JsonObject();
            content.addProperty("role", line.role().equals("You") ? "user" : "model");
            JsonArray parts = new JsonArray();
            JsonObject part = new JsonObject();
            part.addProperty("text", line.content());
            parts.add(part);
            content.add("parts", parts);
            contents.add(content);
        }
        body.add("contents", contents);
        JsonObject systemInstruction = new JsonObject();
        JsonArray systemParts = new JsonArray();
        JsonObject systemText = new JsonObject();
        systemText.addProperty("text", "You are McAIssist, a helpful Minecraft assistant. Give clear, safe, concise answers.");
        systemParts.add(systemText);
        systemInstruction.add("parts", systemParts);
        body.add("systemInstruction", systemInstruction);
        return body;
    }

    private static String parseResponse(ProviderType provider, String raw) {
        JsonObject json = JsonParser.parseString(raw).getAsJsonObject();
        return switch (provider) {
            case OPENAI, CUSTOM -> json.getAsJsonArray("choices").get(0)
                .getAsJsonObject().getAsJsonObject("message").get("content").getAsString();
            case CLAUDE -> json.getAsJsonArray("content").get(0).getAsJsonObject().get("text").getAsString();
            case GEMINI -> json.getAsJsonArray("candidates").get(0).getAsJsonObject()
                .getAsJsonObject("content").getAsJsonArray("parts").get(0).getAsJsonObject()
                .get("text").getAsString();
        };
    }

    private static String safeError(String raw) {
        try {
            JsonObject json = JsonParser.parseString(raw).getAsJsonObject();
            if (json.has("error")) {
                if (json.get("error").isJsonObject() && json.getAsJsonObject("error").has("message")) {
                    return json.getAsJsonObject("error").get("message").getAsString();
                }
                return json.get("error").toString();
            }
        } catch (Exception ignored) {
        }
        return raw == null ? "Unknown provider error" : raw.substring(0, Math.min(raw.length(), 300));
    }
}
