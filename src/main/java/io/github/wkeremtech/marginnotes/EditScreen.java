package io.github.wkeremtech.marginnotes;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class EditScreen extends Screen {
    private final Screen parent;
    private final Note note;
    private MultiLineEditBox box;

    public EditScreen(Screen parent, Note note) {
        super(Component.translatable("margin-notes.edit"));
        this.parent = parent;
        this.note = note;
    }

    @Override
    protected void init() {
        int w = Math.min(360, width - 30);
        int x = (width - w) / 2;
        box = MultiLineEditBox.builder().setX(x).setY(26).setPlaceholder(Component.translatable("margin-notes.write"))
                .build(font, w, height - 74, title);
        box.setCharacterLimit(8000);
        box.setValue(note.text);
        box.setValueListener(text -> {
            note.text = text;
            note.changed = System.currentTimeMillis();
            MarginNotes.changed();
        });
        addRenderableWidget(box);
        setInitialFocus(box);

        int each = (w - 8) / 3;
        addRenderableWidget(Button.builder(Component.translatable("margin-notes.here"), b -> addCoordinates())
                .bounds(x, height - 28, each, 20).build());
        addRenderableWidget(Button.builder(pinLabel(), b -> {
            boolean on = !note.pinned;
            for (Note other : MarginNotes.here()) other.pinned = false;
            note.pinned = on;
            MarginNotes.changed();
            b.setMessage(pinLabel());
        }).bounds(x + each + 4, height - 28, each, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x + 2 * (each + 4), height - 28, each, 20).build());
    }

    private Component pinLabel() {
        return Component.translatable(note.pinned ? "margin-notes.unpin" : "margin-notes.pin");
    }

    private void addCoordinates() {
        if (minecraft.player == null) return;
        String dimension = Places.dimension();
        String name = dimension.substring(dimension.indexOf(':') + 1).replace('_', ' ');
        String text = minecraft.player.getBlockX() + " " + minecraft.player.getBlockY() + " " + minecraft.player.getBlockZ() + " (" + name + ")";
        String old = box.getValue();
        box.setValue(old.isEmpty() || old.endsWith("\n") || old.endsWith(" ") ? old + text : old + " " + text);
        setFocused(box);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 10, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        // An empty note is not worth keeping.
        if (note.text.isBlank()) MarginNotes.here().remove(note);
        MarginNotes.save();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
