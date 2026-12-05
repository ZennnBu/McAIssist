package com.aimvortex.mcassist;

import com.aimvortex.mcassist.config.ConfigManager;
import com.aimvortex.mcassist.gui.McAIssistScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;

import static com.mojang.brigadier.builder.LiteralArgumentBuilder.literal;

public final class McAIssistClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("mcai").executes(context -> {
                Minecraft.getInstance().gui.setScreen(new McAIssistScreen());
                return 1;
            }))
        );
    }
}
