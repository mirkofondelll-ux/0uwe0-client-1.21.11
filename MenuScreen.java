package de.ouwe0;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static final int PANEL = 0xF20F1317, SIDE = 0xFF0B0E11, CARD = 0xFF171D23,
            ACCENT = 0xFF14B8A6, WHITE = 0xFFFFFFFF, GRAY = 0xFF8A97A3;
    private static final String[] TABS = {"HUD", "Visuals", "Misc", "Configs"};
    private static String tab = "Configs";

    private record Button(int x, int y, int w, int h, Runnable action) {}

    private final List<Button> buttons = new ArrayList<>();
    private EditBox input;
    private int left, top, w, h, scroll;

    public MenuScreen() {
        super(Component.literal("0uwe0 Client"));
    }

    @Override
    protected void init() {
        w = Math.min(420, width - 20);
        h = Math.min(260, height - 20);
        left = (width - w) / 2;
        top = (height - h) / 2;
        if (tab.equals("Configs")) {
            String old = input == null ? "" : input.getValue();
            input = new EditBox(font, left + 112, top + 32, w - 236, 16, Component.literal("Name"));
            input.setHint(Component.literal("Suchen / neuer Name"));
            input.setValue(old);
            input.setResponder(s -> scroll = 0);
            addRenderableWidget(input);
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x80000000);
        g.fill(left, top, left + w, top + h, PANEL);
        g.fill(left, top, left + 100, top + h, SIDE);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        buttons.clear();
        g.drawString(font, "0uwe0", left + 12, top + 10, ACCENT, false);
        g.drawString(font, "Premium Edition", left + 12, top + 21, GRAY, false);

        int y = top + 44;
        for (String t : TABS) {
            if (t.equals(tab)) g.fill(left + 6, y, left + 94, y + 20, 0xFF123B37);
            g.drawString(font, t, left + 14, y + 6, t.equals(tab) ? WHITE : GRAY, false);
            buttons.add(new Button(left + 6, y, 88, 20, () -> {
                tab = t;
                scroll = 0;
                input = null;
                rebuildWidgets();
            }));
            y += 24;
        }

        g.drawString(font, tab, left + 112, top + 12, WHITE, false);
        if (tab.equals("Configs")) renderConfigs(g, mx, my);
        else renderModules(g, mx, my);
        super.render(g, mx, my, delta);
    }

    private void renderModules(GuiGraphics g, int mx, int my) {
        int y = top + 32;
        for (Module m : Module.values()) {
            if (!m.category.equals(tab)) continue;
            g.fill(left + 108, y, left + w - 8, y + 32, CARD);
            g.drawString(font, m.title, left + 116, y + 6, WHITE, false);
            g.drawString(font, m.info, left + 116, y + 19, GRAY, false);
            button(g, mx, my, left + w - 52, y + 8, 36, m.enabled ? "AN" : "AUS", m.enabled,
                    () -> m.enabled = !m.enabled);
            y += 36;
        }
    }

    private void renderConfigs(GuiGraphics g, int mx, int my) {
        String text = input.getValue().trim();
        button(g, mx, my, left + w - 118, top + 32, 52, "Import", false, () -> {
            String clip = minecraft.keyboardHandler.getClipboard();
            if (!text.isEmpty() && Configs.apply(clip)) Configs.save(text);
        });
        button(g, mx, my, left + w - 60, top + 32, 52, "+ Neu", true, () -> {
            if (!text.isEmpty()) {
                Configs.save(text);
                input.setValue("");
            }
        });

        List<String> names = Configs.list().stream()
                .filter(n -> n.toLowerCase().contains(text.toLowerCase())).toList();
        int visible = Math.max(1, (h - 60) / 32);
        scroll = Math.max(0, Math.min(scroll, names.size() - visible));
        int y = top + 54;
        for (String name : names.stream().skip(scroll).limit(visible).toList()) {
            g.fill(left + 108, y, left + w - 8, y + 28, CARD);
            g.drawString(font, font.plainSubstrByWidth(name, w - 270), left + 116, y + 10, WHITE, false);
            button(g, mx, my, left + w - 144, y + 6, 40, "Apply", true, () -> Configs.load(name));
            button(g, mx, my, left + w - 100, y + 6, 40, "Share", false,
                    () -> minecraft.keyboardHandler.setClipboard(Configs.read(name)));
            button(g, mx, my, left + w - 56, y + 6, 40, "X", false, () -> Configs.delete(name));
            y += 32;
        }
        if (names.isEmpty())
            g.drawString(font, "Keine Configs. Name eingeben, dann + Neu.", left + 112, y + 6, GRAY, false);
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, int bw, String label,
                        boolean primary, Runnable action) {
        boolean hover = mx >= x && mx < x + bw && my >= y && my < y + 16;
        g.fill(x, y, x + bw, y + 16, primary ? (hover ? 0xFF2DD4BF : ACCENT) : (hover ? 0xFF33404B : 0xFF242D36));
        g.drawString(font, label, x + (bw - font.width(label)) / 2, y + 4, WHITE, false);
        buttons.add(new Button(x, y, bw, 16, action));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (e.button() == 0) {
            for (Button b : List.copyOf(buttons)) {
                if (e.x() >= b.x && e.x() < b.x + b.w && e.y() >= b.y && e.y() < b.y + b.h) {
                    b.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        scroll -= (int) Math.signum(sy);
        return true;
    }

    @Override
    public void onClose() {
        Configs.save("auto");
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
