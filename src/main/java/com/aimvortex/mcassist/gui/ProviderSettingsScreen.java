package com.aimvortex.mcassist.gui;

import com.aimvortex.mcassist.ai.AIService;
import com.aimvortex.mcassist.config.ConfigManager;
import com.aimvortex.mcassist.config.ProviderSettings;
import com.aimvortex.mcassist.config.ProviderType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ProviderSettingsScreen extends Screen {
    private final Screen parent;
    private ProviderType provider;
    private Button providerButton;
    private EditBox endpointBox;
    private EditBox modelBox;
    private EditBox keyBox;
    private String status = "API keys are stored locally in config/mcassist.json";

    public ProviderSettingsScreen(Screen parent) {
        super(Component.literal("McAIssist Provider Settings"));
        this.parent = parent;
        this.provider = ConfigManager.get().selectedType();
    }

    @Override
    protected void init() {
        int formWidth = Math.min(360, this.width - 32);
        int left = (this.width - formWidth) / 2;
        int y = 66;

        providerButton = Button.builder(Component.literal("Provider: " + provider.displayName()), button -> {
            save();
            provider = provider.next();
            ConfigManager.get().selectedProvider = provider.name();
            ConfigManager.save();
            providerButton.setMessage(Component.literal("Provider: " + provider.displayName()));
            loadFields();
        }).bounds(left, 34, formWidth, 20).build();
        addRenderableWidget(providerButton);

        endpointBox = new EditBox(this.font, left, y, formWidth, 20, Component.literal("API endpoint"));
        endpointBox.setMaxLength(512);
        addRenderableWidget(endpointBox);
        y += 38;

        modelBox = new EditBox(this.font, left, y, formWidth, 20, Component.literal("Model ID"));
        modelBox.setMaxLength(128);
        addRenderableWidget(modelBox);
        y += 38;

        keyBox = new EditBox(this.font, left, y, formWidth, 20, Component.literal("API key"));
        keyBox.setMaxLength(512);
        addRenderableWidget(keyBox);
        y += 34;

        addRenderableWidget(Button.builder(Component.literal("Save"), button -> save())
            .bounds(left, y, 82, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Test connection"), button -> testConnection())
            .bounds(left + 90, y, 130, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
            Minecraft.getInstance().gui.setScreen(parent))
            .bounds(left + formWidth - 72, y, 72, 20).build());

        loadFields();
    }

    private void loadFields() {
        ProviderSettings settings = ConfigManager.get().settingsFor(provider);
        if (endpointBox != null) endpointBox.setValue(settings.endpoint == null ? "" : settings.endpoint);
        if (modelBox != null) modelBox.setValue(settings.model == null ? "" : settings.model);
        if (keyBox != null) keyBox.setValue(settings.apiKey == null ? "" : settings.apiKey);
    }

    private void save() {
        ProviderSettings settings = ConfigManager.get().settingsFor(provider);
        settings.endpoint = endpointBox.getValue().trim();
        settings.model = modelBox.getValue().trim();
        settings.apiKey = keyBox.getValue().trim();
        ConfigManager.get().selectedProvider = provider.name();
        ConfigManager.save();
        status = "Saved " + provider.displayName() + " settings locally";
    }

    private void testConnection() {
        save();
        status = "Testing connection...";
        AIService.ask("Reply with exactly: McAIssist connection successful.")
            .whenComplete((answer, error) -> Minecraft.getInstance().execute(() -> {
                status = error == null ? "Connection successful" :
                    "Test failed: " + (error.getCause() == null ? error.getMessage() : error.getCause().getMessage());
            }));
    }

    @Override
    protected void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Keep the Minecraft world visible behind the transparent settings panel.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int formWidth = Math.min(360, this.width - 32);
        int left = (this.width - formWidth) / 2;
        graphics.fill(left - 12, 18, left + formWidth + 12, this.height - 20, 0xA8091020);
        graphics.fill(left - 11, 19, left + formWidth + 11, 21, 0xFF8B5CF6);
        graphics.centeredText(this.font, Component.literal("Provider Manager"), this.width / 2, 27, 0xFFFFFFFF);
        graphics.text(this.font, "API endpoint", left, 54, 0xFF67E8F9, false);
        graphics.text(this.font, "Model ID", left, 92, 0xFF67E8F9, false);
        graphics.text(this.font, "API key", left, 130, 0xFF67E8F9, false);
        graphics.text(this.font, "Keys stay on this device; never commit them to GitHub.", left, this.height - 52, 0xFFB7C4D8, false);
        graphics.text(this.font, trim(status, 58), left, this.height - 38, 0xFFE5E7EB, false);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private String trim(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 1) + "…";
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }
}
