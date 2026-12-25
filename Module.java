package de.ouwe0;

public enum Module {
    FPS("HUD", "FPS", "Zeigt die Bilder pro Sekunde"),
    COORDS("HUD", "Koordinaten", "Position und Blickrichtung"),
    CLOCK("HUD", "Uhr", "Echte Uhrzeit"),
    KEYSTROKES("HUD", "Keystrokes", "WASD und Maustasten"),
    ARMOR("HUD", "Ruestung", "Ruestung mit Haltbarkeit"),
    FULLBRIGHT("Visuals", "Fullbright", "Nachtsicht (nur bei dir)"),
    ZOOM("Visuals", "Zoom", "C gedrueckt halten"),
    TOGGLESPRINT("Misc", "ToggleSprint", "Sprint bleibt an");

    public final String category, title, info;
    public boolean enabled;

    Module(String category, String title, String info) {
        this.category = category;
        this.title = title;
        this.info = info;
    }

    public static Module byName(String name) {
        for (Module m : values()) if (m.title.equalsIgnoreCase(name)) return m;
        return null;
    }
}
