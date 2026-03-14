package com.irrationalways.springmigrate.advisor;

import com.google.gson.*;
import com.intellij.openapi.diagnostic.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * AI advisor that connects to OpenAI/Anthropic/custom endpoints to provide
 * migration advice for ambiguous cases. The AI acts as an advisor with
 * preview power — it never modifies files directly.
 *
 * All code context is sent to the user's own AI provider. No data is sent
 * to IrrationalWays servers.
 */
public class AiMigrationAdvisor {

    private static final Logger LOG = Logger.getInstance(AiMigrationAdvisor.class);
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final String SYSTEM_PROMPT = """
            You are a Spring Boot migration expert. The developer is migrating from Spring Boot 3.x to 4.0.

            When given a code snippet, analyze it and provide:
            1. What needs to change and why
            2. The migrated code (as a diff or replacement)
            3. Any risks or edge cases to watch for

            Be concise and practical. Focus on breaking changes and deprecated APIs.
            If the code doesn't need migration changes, say so clearly.
            """;

    /**
     * Ask the AI advisor for migration guidance on a code snippet.
     *
     * @param codeSnippet The code to analyze
     * @param context     Additional context (e.g., "This is a Spring Security configuration class")
     * @return AI advice text, or null if the AI is not configured or the request fails
     */
    @Nullable
    public static String getAdvice(@NotNull String codeSnippet, @Nullable String context) {
        AiAdvisorSettings settings = AiAdvisorSettings.getInstance();
        if (!settings.isEnabled() || settings.getApiKey().isBlank()) {
            return null;
        }

        String userMessage = buildUserMessage(codeSnippet, context);

        try {
            return switch (settings.getProvider()) {
                case ANTHROPIC -> callAnthropic(settings, userMessage);
                default -> callOpenAiCompatible(settings, userMessage);
            };
        } catch (Exception e) {
            LOG.warn("AI advisor request failed", e);
            return "AI advisor error: " + e.getMessage();
        }
    }

    public static boolean isConfigured() {
        AiAdvisorSettings settings = AiAdvisorSettings.getInstance();
        return settings.isEnabled() && !settings.getApiKey().isBlank();
    }

    @NotNull
    private static String buildUserMessage(@NotNull String codeSnippet, @Nullable String context) {
        StringBuilder sb = new StringBuilder();
        if (context != null && !context.isBlank()) {
            sb.append("Context: ").append(context).append("\n\n");
        }
        sb.append("Analyze this code for Spring Boot 3.x → 4.0 migration:\n\n```java\n");
        sb.append(codeSnippet);
        sb.append("\n```");
        return sb.toString();
    }

    @NotNull
    private static String callOpenAiCompatible(@NotNull AiAdvisorSettings settings,
                                                @NotNull String userMessage) throws IOException, InterruptedException {
        JsonObject request = new JsonObject();
        request.addProperty("model", settings.getModel());
        request.addProperty("max_tokens", 2048);

        JsonArray messages = new JsonArray();
        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content", SYSTEM_PROMPT);
        messages.add(systemMsg);

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userMessage);
        messages.add(userMsg);

        request.add("messages", messages);

        HttpRequest httpReq = HttpRequest.newBuilder()
                .uri(URI.create(settings.getApiEndpoint()))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + settings.getApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(request.toString()))
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(httpReq, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            return "API error (HTTP " + response.statusCode() + "): " + response.body();
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        return json.getAsJsonArray("choices")
                .get(0).getAsJsonObject()
                .getAsJsonObject("message")
                .get("content").getAsString();
    }

    @NotNull
    private static String callAnthropic(@NotNull AiAdvisorSettings settings,
                                         @NotNull String userMessage) throws IOException, InterruptedException {
        JsonObject request = new JsonObject();
        request.addProperty("model", settings.getModel());
        request.addProperty("max_tokens", 2048);
        request.addProperty("system", SYSTEM_PROMPT);

        JsonArray messages = new JsonArray();
        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userMessage);
        messages.add(userMsg);

        request.add("messages", messages);

        HttpRequest httpReq = HttpRequest.newBuilder()
                .uri(URI.create(settings.getApiEndpoint()))
                .header("Content-Type", "application/json")
                .header("x-api-key", settings.getApiKey())
                .header("anthropic-version", "2023-06-01")
                .POST(HttpRequest.BodyPublishers.ofString(request.toString()))
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(httpReq, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            return "API error (HTTP " + response.statusCode() + "): " + response.body();
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        return json.getAsJsonArray("content")
                .get(0).getAsJsonObject()
                .get("text").getAsString();
    }
}
