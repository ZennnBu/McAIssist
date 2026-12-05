package com.aimvortex.mcassist.config;

public final class ProviderSettings {
    public String endpoint = "";
    public String model = "";
    public String apiKey = "";

    public ProviderSettings() {
    }

    public ProviderSettings(String endpoint, String model) {
        this.endpoint = endpoint;
        this.model = model;
    }
}
