package io.github.wkeremtech.marginnotes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NoteTest {
    private static Note of(String text) {
        Note note = new Note();
        note.text = text;
        return note;
    }

    @Test
    void firstWrittenLineIsTheTitle() {
        assertEquals("Base", of("\n  Base \n\n iron\ngold").title());
        assertEquals("iron  gold", of("\n  Base \n\n iron\ngold").preview());
        assertEquals("", of(" \n ").title());
    }

    @Test
    void boxesOnlyAtTheStart() {
        assertEquals("☐ iron", Note.boxes("[] iron"));
        assertEquals("  ☐ iron", Note.boxes("  [ ] iron"));
        assertEquals("☑ iron", Note.boxes("[x] iron"));
        assertEquals("a [] b", Note.boxes("a [] b"));
    }

    @Test
    void searchNeedsEveryWord() {
        assertTrue(of("Nether hub\n100 64").matches("hub nether"));
        assertFalse(of("Nether hub").matches("hub end"));
    }
}
