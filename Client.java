package de.ouwe0;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class Client implements ClientModInitializer {
    private Integer oldFov;
    private Boolean oldSprint;

    @Override
    public void onInitializeClient() {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("ouwe0", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "0uwe0 Menue", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        KeyMapping zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "0uwe0 Zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        Configs.load("auto");
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            restore(mc);
            Configs.save("auto");
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) if (mc.screen == null) mc.setScreen(new MenuScreen());
            tick(mc, zoom.isDown());
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ouwe0", "hud"),
                (g, delta) -> Hud.render(g));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                literal("0uwe")
                        .then(literal("toggle").then(argument("modul", StringArgumentType.word()).executes(c -> {
                            Module m = Module.byName(StringArgumentType.getString(c, "modul"));
                            if (m != null) m.enabled = !m.enabled;
                            c.getSource().sendFeedback(Component.literal(m == null
                                    ? "Unbekanntes Modul" : m.title + (m.enabled ? " an" : " aus")));
                            return 1;
                        })))
                        .then(literal("save").then(argument("name", StringArgumentType.word()).executes(c -> {
                            boolean ok = Configs.save(StringArgumentType.getString(c, "name"));
                            c.getSource().sendFeedback(Component.literal(ok ? "Gespeichert" : "Fehler"));
                            return 1;
                        })))
                        .then(literal("load").then(argument("name", StringArgumentType.word()).executes(c -> {
                            boolean ok = Configs.load(StringArgumentType.getString(c, "name"));
                            c.getSource().sendFeedback(Component.literal(ok ? "Geladen" : "Nicht gefunden"));
                            return 1;
                        })))));
    }

    private void tick(Minecraft mc, boolean zooming) {
        if (mc.player == null) return;

        if (Module.ZOOM.enabled && zooming && mc.screen == null) {
            if (oldFov == null) {
                oldFov = mc.options.fov().get();
                mc.options.fov().set(30);
            }
        } else if (oldFov != null) {
            mc.options.fov().set(oldFov);
            oldFov = null;
        }

        if (Module.TOGGLESPRINT.enabled) {
            if (oldSprint == null) oldSprint = mc.options.toggleSprint().get();
            mc.options.toggleSprint().set(true);
        } else if (oldSprint != null) {
            mc.options.toggleSprint().set(oldSprint);
            oldSprint = null;
        }

        var effect = mc.player.getEffect(MobEffects.NIGHT_VISION);
        if (Module.FULLBRIGHT.enabled) {
            // nur setzen, wenn keine echte Nachtsicht aktiv ist
            if (effect == null || (!effect.showIcon() && effect.getDuration() < 220))
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
        } else if (effect != null && !effect.showIcon()) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    private void restore(Minecraft mc) {
        if (oldFov != null) mc.options.fov().set(oldFov);
        if (oldSprint != null) mc.options.toggleSprint().set(oldSprint);
        mc.options.save();
    }
}
