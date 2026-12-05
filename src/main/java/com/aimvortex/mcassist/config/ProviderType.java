package com.aimvortex.mcassist.config;

public enum ProviderType {
    OPENAI("OpenAI"),
    GEMINI("Google Gemini"),
    CLAUDE("Anthropic Claude"),
    CUSTOM("Custom OpenAI-compatible");

    private final String displayName;

    ProviderType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public ProviderType next() {
        ProviderType[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
