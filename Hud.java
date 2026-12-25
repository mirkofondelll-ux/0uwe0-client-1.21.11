package de.ouwe0;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class Hud {
    private static final int BG = 0xA0101418, ACCENT = 0xFF2DD4BF, WHITE = 0xFFFFFFFF;

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        int y = 4;
        y = line(g, "0uwe0 Client", y, ACCENT);
        if (Module.FPS.enabled) y = line(g, mc.getFps() + " FPS", y, WHITE);
        if (Module.COORDS.enabled) {
            var p = mc.player;
            y = line(g, String.format("XYZ %d %d %d  %s", p.getBlockX(), p.getBlockY(), p.getBlockZ(),
                    p.getDirection().getName()), y, WHITE);
        }
        if (Module.CLOCK.enabled)
            y = line(g, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), y, WHITE);
        if (Module.KEYSTROKES.enabled) {
            var o = mc.options;
            key(g, "W", 26, y, 20, o.keyUp.isDown());
            key(g, "A", 4, y + 22, 20, o.keyLeft.isDown());
            key(g, "S", 26, y + 22, 20, o.keyDown.isDown());
            key(g, "D", 48, y + 22, 20, o.keyRight.isDown());
            key(g, "LMB", 4, y + 44, 31, o.keyAttack.isDown());
            key(g, "RMB", 37, y + 44, 31, o.keyUse.isDown());
        }
        if (Module.ARMOR.enabled) {
            int ay = g.guiHeight() - 90;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                g.renderItem(stack, 4, ay);
                g.renderItemDecorations(mc.font, stack, 4, ay);
                ay += 18;
            }
        }
    }

    private static int line(GuiGraphics g, String text, int y, int color) {
        var font = Minecraft.getInstance().font;
        g.fill(4, y, 12 + font.width(text), y + 13, BG);
        g.drawString(font, text, 8, y + 3, color, true);
        return y + 15;
    }

    private static void key(GuiGraphics g, String label, int x, int y, int w, boolean down) {
        var font = Minecraft.getInstance().font;
        g.fill(x, y, x + w, y + 20, down ? ACCENT : BG);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 6, WHITE, false);
    }
}
