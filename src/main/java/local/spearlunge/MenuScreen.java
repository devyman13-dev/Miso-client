package local.spearlunge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** Sidebar of modules on the left, settings on the right. */
public class MenuScreen extends Screen {
    private static final int W = 320, H = 220, SIDE = 90, ROW = 20;
    private static final int BG = 0xF0121218, PANEL = 0xFF1A1A23,
            ITEM = 0xFF22222D, WHITE = 0xFFFFFFFF, GREY = 0xFF8A8A99;
    private static final String[] TABS = {"Combat", "Movement", "Render", "Settings"};
    private static final int[] COLOURS = {0xFF7C5CFF, 0xFFFF4D6D, 0xFF2EC4B6, 0xFFFF9F1C};
    private static final String[] COLOUR_NAMES = {"Purple", "Red", "Teal", "Orange"};

    private static int tab = 0;
    private Consumer<Integer> binding;

    private record Setting(String name, Supplier<String> value, IntConsumer click) {}

    public MenuScreen() {
        super(Component.literal("Spear Lunge"));
    }

    private List<Setting> settings() {
        Config c = Config.INSTANCE;
        List<Setting> list = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                list.add(new Setting("Spear Lunge", () -> onOff(c.enabled), d -> c.enabled = !c.enabled));
                list.add(new Setting("Repeat while held", () -> onOff(c.repeat), d -> c.repeat = !c.repeat));
                list.add(new Setting("Require Lunge", () -> onOff(c.requireLunge), d -> c.requireLunge = !c.requireLunge));
                list.add(new Setting("Check hunger", () -> onOff(c.checkHunger), d -> c.checkHunger = !c.checkHunger));
                list.add(new Setting("Swap back (ticks)", () -> "" + c.swapBackTicks,
                        d -> c.swapBackTicks = Math.clamp(c.swapBackTicks + d, 1, 10)));
                list.add(new Setting("Repeat delay (ticks)", () -> "" + c.repeatTicks,
                        d -> c.repeatTicks = Math.clamp(c.repeatTicks + d, 2, 40)));
                list.add(new Setting("Spear slot", () -> c.spearSlot == 0 ? "Auto" : "" + c.spearSlot,
                        d -> c.spearSlot = Math.floorMod(c.spearSlot + d, 10)));
                list.add(new Setting("Return slot", () -> c.returnSlot == 0 ? "Previous" : "" + c.returnSlot,
                        d -> c.returnSlot = Math.floorMod(c.returnSlot + d, 10)));
            }
            case 1 -> list.add(new Setting("Auto Sprint", () -> onOff(c.autoSprint), d -> c.autoSprint = !c.autoSprint));
            case 2 -> list.add(new Setting("Menu colour", () -> COLOUR_NAMES[Math.floorMod(c.accent, 4)],
                    d -> c.accent = Math.floorMod(c.accent + d, 4)));
            default -> {
                list.add(new Setting("Lunge key", () -> keyName(c.lungeKey), d -> binding = k -> c.lungeKey = k));
                list.add(new Setting("Menu key", () -> keyName(c.menuKey), d -> binding = k -> c.menuKey = k));
            }
        }
        return list;
    }

    private static String onOff(boolean b) {
        return b ? "ON" : "OFF";
    }

    private static String keyName(int key) {
        return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = left(), y = top();
        int accent = COLOURS[Math.floorMod(Config.INSTANCE.accent, 4)];
        g.fill(x, y, x + W, y + H, BG);
        g.fill(x, y, x + W, y + 22, PANEL);
        g.fill(x, y + 22, x + SIDE, y + H, PANEL);
        g.drawString(font, "SPEAR LUNGE", x + 8, y + 7, accent);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 26 + i * ROW;
            if (i == tab) g.fill(x, ty, x + SIDE, ty + ROW - 2, accent);
            g.drawString(font, TABS[i], x + 10, ty + 5, WHITE);
        }

        List<Setting> list = settings();
        for (int i = 0; i < list.size(); i++) {
            Setting s = list.get(i);
            int ry = y + 26 + i * (ROW + 2);
            g.fill(x + SIDE + 6, ry, x + W - 6, ry + ROW, ITEM);
            g.drawString(font, s.name(), x + SIDE + 12, ry + 6, WHITE);
            String v = binding != null && tab == 3 ? "..." : s.value().get();
            g.drawString(font, v, x + W - 12 - font.width(v), ry + 6, v.equals("OFF") ? GREY : accent);
        }

        g.drawString(font, "Left click: toggle / up   Right click: down", x + SIDE + 6, y + H - 12, GREY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() - left(), my = event.y() - top() - 26;
        if (my < 0 || mx < 0 || mx > W) return false;

        if (mx < SIDE) {
            int i = (int) my / ROW;
            if (i < TABS.length) {
                tab = i;
                binding = null;
            }
            return true;
        }

        int i = (int) my / (ROW + 2);
        List<Setting> list = settings();
        if (i < list.size()) {
            list.get(i).click().accept(event.button() == 1 ? -1 : 1);
            Config.INSTANCE.save();
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (binding != null) {
            if (event.key() != GLFW.GLFW_KEY_ESCAPE) {
                binding.accept(event.key());
                Config.INSTANCE.save();
            }
            binding = null;
            return true;
        }
        if (event.key() == Config.INSTANCE.menuKey) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
