package com.redboost;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedBoostClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("redboost");

    private static BoostConfig config;
    private static Snapshot original;   // Werte vor dem Boost, zum Zurueckschalten
    private static boolean boosted = false;
    private static KeyBinding toggleKey;
    private int tickCounter = 0;

    /** Merkt sich die urspruenglichen Einstellungen. */
    private record Snapshot(int view, int sim, double entity, int maxFps, boolean vsync,
                            CloudRenderMode clouds, boolean shadows, GraphicsMode graphics,
                            ParticlesMode particles, int biome) {}

    @Override
    public void onInitializeClient() {
        config = BoostConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redboost.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                KeyBinding.Category.create(Identifier.of("redboost", "main"))
        ));

        // Boost automatisch beim Beitreten einer Welt / eines Servers
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (config.enabled) client.execute(() -> applyBoost(client));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                if (boosted) removeBoost(client); else applyBoost(client);
                msg(client, boosted ? "Boost AN" : "Boost AUS");
            }
            // FPS-Anzeige ca. alle 0,5 Sekunden aktualisieren
            if (config.showFps && client.player != null && ++tickCounter >= 10) {
                tickCounter = 0;
                client.inGameHud.setOverlayMessage(
                        Text.literal("FPS: " + client.getCurrentFps() + (boosted ? "  [BOOST]" : "")), false);
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("fpsboost")
                        .executes(ctx -> {
                            MinecraftClient c = MinecraftClient.getInstance();
                            ctx.getSource().sendFeedback(Text.literal(
                                    "Red Boost: " + (boosted ? "AN" : "AUS") + " | FPS: " + c.getCurrentFps()
                                            + " | /fpsboost on|off|fps"));
                            return Command.SINGLE_SUCCESS;
                        })
                        .then(ClientCommandManager.literal("on").executes(ctx -> {
                            applyBoost(MinecraftClient.getInstance());
                            ctx.getSource().sendFeedback(Text.literal("Boost AN"));
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(ClientCommandManager.literal("off").executes(ctx -> {
                            removeBoost(MinecraftClient.getInstance());
                            ctx.getSource().sendFeedback(Text.literal("Boost AUS"));
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(ClientCommandManager.literal("fps").executes(ctx -> {
                            config.showFps = !config.showFps;
                            config.save();
                            ctx.getSource().sendFeedback(Text.literal("FPS-Anzeige: " + (config.showFps ? "AN" : "AUS")));
                            return Command.SINGLE_SUCCESS;
                        }))));
    }

    private static void msg(MinecraftClient client, String text) {
        if (client.player != null) client.player.sendMessage(Text.literal("[Red Boost] " + text), true);
    }

    public static void applyBoost(MinecraftClient client) {
        GameOptions o = client.options;
        if (!boosted || original == null) {
            original = new Snapshot(
                    o.getViewDistance().getValue(),
                    o.getSimulationDistance().getValue(),
                    o.getEntityDistanceScaling().getValue(),
                    o.getMaxFps().getValue(),
                    o.getEnableVsync().getValue(),
                    o.getCloudRenderMode().getValue(),
                    o.getEntityShadows().getValue(),
                    o.getGraphicsMode().getValue(),
                    o.getParticles().getValue(),
                    o.getBiomeBlendRadius().getValue());
        }
        o.getViewDistance().setValue(config.viewDistance);
        o.getSimulationDistance().setValue(config.simulationDistance);
        o.getEntityDistanceScaling().setValue(config.entityDistance);
        o.getMaxFps().setValue(config.maxFps);
        o.getEnableVsync().setValue(config.vsync);
        o.getCloudRenderMode().setValue(config.clouds ? CloudRenderMode.FAST : CloudRenderMode.OFF);
        o.getEntityShadows().setValue(config.entityShadows);
        o.getGraphicsMode().setValue(config.fastGraphics ? GraphicsMode.FAST : GraphicsMode.FANCY);
        o.getParticles().setValue(config.minimalParticles ? ParticlesMode.MINIMAL : ParticlesMode.ALL);
        o.getBiomeBlendRadius().setValue(config.biomeBlend);
        boosted = true;
        LOGGER.info("Boost angewendet");
    }

    public static void removeBoost(MinecraftClient client) {
        if (original == null) return;
        GameOptions o = client.options;
        o.getViewDistance().setValue(original.view());
        o.getSimulationDistance().setValue(original.sim());
        o.getEntityDistanceScaling().setValue(original.entity());
        o.getMaxFps().setValue(original.maxFps());
        o.getEnableVsync().setValue(original.vsync());
        o.getCloudRenderMode().setValue(original.clouds());
        o.getEntityShadows().setValue(original.shadows());
        o.getGraphicsMode().setValue(original.graphics());
        o.getParticles().setValue(original.particles());
        o.getBiomeBlendRadius().setValue(original.biome());
        boosted = false;
        LOGGER.info("Boost entfernt");
    }
}
