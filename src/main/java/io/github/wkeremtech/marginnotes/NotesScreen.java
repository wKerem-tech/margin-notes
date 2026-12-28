package io.github.wkeremtech.marginnotes;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class NotesScreen extends ListScreen {
    public NotesScreen(Screen parent) {
        super(Component.translatable("margin-notes.title"), parent, true);
    }

    @Override
    protected Component emptyText() {
        return Component.translatable("margin-notes.empty");
    }

    @Override
    protected List<Row> rows(String query) {
        List<Row> rows = new ArrayList<>();
        DateFormat date = DateFormat.getDateInstance(DateFormat.SHORT);
        for (Note note : MarginNotes.here()) {
            if (!query.isEmpty() && !note.matches(query)) continue;
            Component title = note.title().isEmpty() ? Component.translatable("margin-notes.untitled") : Component.literal(note.title());
            var detail = Component.literal(date.format(new Date(note.changed)) + "  ");
            if (note.pinned) detail.append(Component.translatable("margin-notes.pinned").withColor(0xF2853D)).append("  ");
            detail.append(note.preview());
            rows.add(new Row(new ItemStack(note.pinned ? Items.FILLED_MAP : Items.PAPER), title, detail,
                    () -> minecraft.setScreen(new EditScreen(this, note)), () -> askDelete(note, title)));
        }
        return rows;
    }

    private void askDelete(Note note, Component title) {
        minecraft.setScreen(new ConfirmScreen(yes -> {
            if (yes) {
                MarginNotes.here().remove(note);
                MarginNotes.save();
            }
            minecraft.setScreen(this);
        }, Component.translatable("selectWorld.delete"), title));
    }

    @Override
    protected List<Button> footer() {
        return List.of(Button.builder(Component.translatable("margin-notes.new"), b -> {
            Note note = new Note();
            note.changed = System.currentTimeMillis();
            MarginNotes.here().addFirst(note);
            minecraft.setScreen(new EditScreen(this, note));
        }).build());
    }
}
