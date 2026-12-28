package io.github.wkeremtech.marginnotes.test;

import io.github.wkeremtech.marginnotes.EditScreen;
import io.github.wkeremtech.marginnotes.MarginNotes;
import io.github.wkeremtech.marginnotes.NotesScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public final class PlayTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // The test machine has no graphics card: draw little until the world is there, or nothing is left to make it.
        context.runOnClient(mc -> {
            mc.options.menuBackgroundBlurriness().set(0);
            mc.options.framerateLimit().set(10);
            mc.options.renderDistance().set(5);
            mc.options.simulationDistance().set(5);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            context.runOnClient(mc -> {
                mc.options.menuBackgroundBlurriness().set(5);
                mc.options.framerateLimit().set(60);
            });
            context.getInput().pressKey(MarginNotes.open);
            context.waitForScreen(NotesScreen.class);
            context.waitTicks(3);
            context.takeScreenshot("empty");
            context.clickScreenButton("margin-notes.new");
            context.waitForScreen(EditScreen.class);
            type(context, "Castle plans", "[x] flatten the hill", "[] 12 stacks of stone bricks", "[] find a librarian with Mending", "Quarry at ");
            context.clickScreenButton("margin-notes.here");
            context.clickScreenButton("margin-notes.pin");
            context.waitTicks(3);
            context.takeScreenshot("edit");
            context.clickScreenButton("gui.done");
            context.waitTicks(3);
            context.takeScreenshot("list");
            context.setScreen(() -> null);
            context.waitTicks(3);
            context.takeScreenshot("pinned");
            String text = context.computeOnClient(mc -> MarginNotes.pinned().text);
            check(text.startsWith("Castle plans\n[x] flatten"), "typing works");
            check(text.contains("(overworld)"), "coordinates are added");

            context.getInput().pressKey(MarginNotes.open);
            context.waitForScreen(NotesScreen.class);
            context.clickScreenButton("margin-notes.new");
            context.waitForScreen(EditScreen.class);
            context.clickScreenButton("gui.done");
            context.waitTicks(3);
            check(context.computeOnClient(mc -> MarginNotes.here().size()) == 1, "empty notes are thrown away");
        }
    }

    private static void type(ClientGameTestContext context, String... lines) {
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) context.getInput().pressKey(org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER);
            context.getInput().typeChars(lines[i]);
        }
        context.waitTicks(2);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("Failed: " + what);
        System.out.println("PLAYTEST ok: " + what);
    }
}
