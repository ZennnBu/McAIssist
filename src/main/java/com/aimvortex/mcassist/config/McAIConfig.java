package com.aimvortex.mcassist.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class McAIConfig {
    public String selectedProvider = ProviderType.OPENAI.name();
    public Map<String, ProviderSettings> providers = new LinkedHashMap<>();

    public McAIConfig() {
        providers.put(ProviderType.OPENAI.name(), new ProviderSettings(
            "https://api.openai.com/v1/chat/completions", "gpt-4.1-mini"));
        providers.put(ProviderType.GEMINI.name(), new ProviderSettings(
            "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent", "gemini-2.5-flash"));
        providers.put(ProviderType.CLAUDE.name(), new ProviderSettings(
            "https://api.anthropic.com/v1/messages", "claude-sonnet-4-20250514"));
        providers.put(ProviderType.CUSTOM.name(), new ProviderSettings(
            "https://your-api.example/v1/chat/completions", "your-model"));
    }

    public ProviderSettings settingsFor(ProviderType type) {
        return providers.computeIfAbsent(type.name(), ignored -> new ProviderSettings());
    }

    public ProviderType selectedType() {
        try {
            return ProviderType.valueOf(selectedProvider);
        } catch (IllegalArgumentException | NullPointerException ignored) {
            selectedProvider = ProviderType.OPENAI.name();
            return ProviderType.OPENAI;
        }
    }
}
