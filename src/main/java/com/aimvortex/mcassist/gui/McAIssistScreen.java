package com.aimvortex.mcassist.gui;

import com.aimvortex.mcassist.ai.AIService;
import com.aimvortex.mcassist.chat.ChatHistory;
import com.aimvortex.mcassist.config.ConfigManager;
import com.aimvortex.mcassist.config.ProviderType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class McAIssistScreen extends Screen {
    private EditBox messageBox;
    private String status = "Ready";
    private boolean waiting;

    public McAIssistScreen() {
        super(Component.literal("McAIssist"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(430, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        int bottom = this.height - 42;

        messageBox = new EditBox(this.font, left + 18, bottom - 2, panelWidth - 112, 20,
            Component.literal("Ask McAIssist..."));
        messageBox.setMaxLength(2000);
        addRenderableWidget(messageBox);

        addRenderableWidget(Button.builder(Component.literal("Send"), button -> sendMessage())
            .bounds(left + panelWidth - 84, bottom - 2, 66, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Settings"), button ->
            Minecraft.getInstance().setScreen(new ProviderSettingsScreen(this)))
            .bounds(left + 18, 12, 78, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Clear chat"), button -> {
            ChatHistory.clear();
            status = "Conversation cleared";
        }).bounds(left + 104, 12, 82, 20).build());

        messageBox.setFocused(true);
    }

    private void sendMessage() {
        if (waiting || messageBox == null) return;
        String prompt = messageBox.getValue().trim();
        if (prompt.isEmpty()) return;

        ChatHistory.add("You", prompt);
        messageBox.setValue("");
        waiting = true;
        status = "Contacting " + ConfigManager.get().selectedType().displayName() + "...";

        AIService.ask(prompt).whenComplete((answer, error) -> Minecraft.getInstance().execute(() -> {
            if (error == null) {
                ChatHistory.add("AI", answer);
                status = "Response received";
            } else {
                Throwable cause = error.getCause() == null ? error : error.getCause();
                ChatHistory.add("AI", "Error: " + cause.getMessage());
                status = "Request failed - check settings";
            }
            waiting = false;
        }));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = Math.min(430, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        int top = 40;
        int panelBottom = this.height - 34;

        // Alpha backgrounds intentionally keep the Minecraft world visible behind the UI.
        graphics.fill(left, top, left + panelWidth, panelBottom, 0xA8091020);
        graphics.fill(left + 1, top + 1, left + panelWidth - 1, top + 3, 0xFF8B5CF6);
        graphics.fill(left + 12, top + 34, left + panelWidth - 12, panelBottom - 42, 0x66141F35);

        graphics.drawString(this.font, "McAIssist", left + 16, top + 12, 0xFFFFFFFF);
        graphics.drawString(this.font, "MULTI-AI CHAT", left + 112, top + 14, 0xFF9CA3AF);
        ProviderType provider = ConfigManager.get().selectedType();
        graphics.drawString(this.font, "Provider: " + provider.displayName(), left + 16, top + 25, 0xFF67E8F9);

        List<ChatHistory.ChatLine> lines = ChatHistory.snapshot();
        int y = top + 44;
        int maxY = panelBottom - 50;
        for (ChatHistory.ChatLine line : lines) {
            if (y > maxY - 12) break;
            int color = line.role().equals("You") ? 0xFF67E8F9 : 0xFFE5E7EB;
            String prefix = line.role().equals("You") ? "YOU: " : "AI: ";
            graphics.drawString(this.font, prefix + trim(line.content(), 58), left + 20, y, color);
            y += 12;
        }

        graphics.drawString(this.font, status, left + 18, panelBottom - 25, 0xFFB7C4D8);
        if (waiting) {
            graphics.drawString(this.font, "Generating...", left + panelWidth - 104, panelBottom - 25, 0xFF67E8F9);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private String trim(String text, int max) {
        String clean = text == null ? "" : text.replace('\n', ' ').replace('\r', ' ');
        return clean.length() <= max ? clean : clean.substring(0, max - 1) + "…";
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == 257 && !waiting) {
            sendMessage();
            return true;
        }
        return super.keyPressed(event);
    }
}
