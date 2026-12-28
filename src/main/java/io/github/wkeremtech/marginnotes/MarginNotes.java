package io.github.wkeremtech.marginnotes;

import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

public final class MarginNotes implements ClientModInitializer {
    public static final String ID = "margin-notes";
    private static final Type TYPE = new TypeToken<Map<String, List<Note>>>() { }.getType();
    private static final int WIDTH = 130;
    private static final int LINES = 14;

    public static KeyMapping open;
    private static Map<String, List<Note>> all = new HashMap<>();
    private static boolean unsaved;
    private static int ticks;

    @Override
    public void onInitializeClient() {
        all = Store.load(Places.config("notes.json"), TYPE, HashMap::new);
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        open = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.margin-notes.open", GLFW.GLFW_KEY_N, category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) if (mc.level != null) mc.setScreen(new NotesScreen(mc.screen));
            if (++ticks % 60 == 0 && unsaved) save();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> save());
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ID, "pinned"), MarginNotes::draw);
    }

    public static List<Note> here() {
        return all.computeIfAbsent(Places.world(), k -> new ArrayList<>());
    }

    public static Note pinned() {
        for (Note note : here()) if (note.pinned) return note;
        return null;
    }

    public static void changed() {
        unsaved = true;
    }

    public static void save() {
        unsaved = false;
        all.values().removeIf(List::isEmpty);
        Store.save(Places.config("notes.json"), all);
    }

    private static void draw(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        Note note = pinned();
        if (note == null || note.text.isBlank()) return;
        List<FormattedCharSequence> lines = new ArrayList<>();
        int titleLines = 0;
        for (String line : note.text.strip().split("\n")) {
            lines.addAll(mc.font.split(Component.literal(line.isEmpty() ? " " : Note.boxes(line)), WIDTH - 10));
            if (titleLines == 0) titleLines = lines.size();
            if (lines.size() > LINES) break;
        }
        boolean cut = lines.size() > LINES;
        if (cut) lines = lines.subList(0, LINES);
        int height = lines.size() * 10 + (cut ? 16 : 8);
        int x = g.guiWidth() - WIDTH - 4;
        // Above the middle, clear of status effects at the top and chat at the bottom.
        int y = Math.max(54, (g.guiHeight() - height) / 2 - 10);
        g.fill(x, y, x + WIDTH, y + height, 0x80101418);
        g.fill(x, y, x + 2, y + height, 0xFFF2853D);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(mc.font, lines.get(i), x + 7, y + 5 + i * 10, i < titleLines ? 0xFFF7E9B8 : 0xFFE0E0E0);
        }
        if (cut) g.drawString(mc.font, "...", x + 7, y + 3 + LINES * 10, 0xFFA0A0A0);
    }
}
