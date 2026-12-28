package io.github.wkeremtech.marginnotes;

import java.util.Locale;

public final class Note {
    public String text = "";
    public long changed;
    public boolean pinned;

    /** The first line that is not empty, or "". */
    public String title() {
        return text.lines().map(String::strip).filter(line -> !line.isEmpty()).findFirst().map(Note::boxes).orElse("");
    }

    /** What follows the title, on one line. */
    public String preview() {
        String rest = text.lines().map(String::strip).filter(line -> !line.isEmpty()).skip(1).limit(4)
                .map(Note::boxes).reduce((a, b) -> a + "  " + b).orElse("");
        return rest.length() > 120 ? rest.substring(0, 120) : rest;
    }

    public boolean matches(String query) {
        String lower = text.toLowerCase(Locale.ROOT);
        for (String word : query.split("\\s+")) if (!lower.contains(word)) return false;
        return true;
    }

    /** Turns [] and [x] at the start of a line into boxes. */
    public static String boxes(String line) {
        String trimmed = line.stripLeading();
        String indent = line.substring(0, line.length() - trimmed.length());
        if (trimmed.startsWith("[]")) return indent + "☐" + trimmed.substring(2);
        if (trimmed.startsWith("[ ]")) return indent + "☐" + trimmed.substring(3);
        if (trimmed.startsWith("[x]") || trimmed.startsWith("[X]")) return indent + "☑" + trimmed.substring(3);
        return line;
    }
}
