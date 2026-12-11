package local.spearlunge;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.function.BooleanSupplier;

public final class Macro {
    private static boolean lungeWasDown, menuWasDown;
    private static int returnTo = -1, returnTimer, cooldown;

    public static boolean singleplayer(Minecraft mc) {
        return mc.hasSingleplayerServer()
                && mc.getSingleplayerServer() != null
                && !mc.getSingleplayerServer().isPublished(); // off once opened to LAN
    }

    private static boolean down(Minecraft mc, int key) {
        return GLFW.glfwGetKey(mc.getWindow().handle(), key) == GLFW.GLFW_PRESS;
    }

    public static void tick(Minecraft mc, BooleanSupplier attack) {
        if (mc.player == null || !singleplayer(mc)) {
            returnTo = -1;
            return;
        }
        Config cfg = Config.INSTANCE;
        Inventory inv = mc.player.getInventory();

        boolean menu = down(mc, cfg.menuKey);
        if (menu && !menuWasDown && mc.screen == null) mc.setScreen(new MenuScreen());
        menuWasDown = menu;

        boolean held = down(mc, cfg.lungeKey);
        boolean pressed = held && !lungeWasDown;
        lungeWasDown = held;

        if (cooldown > 0) cooldown--;

        if (cfg.autoSprint && mc.screen == null && mc.options.keyUp.isDown()
                && !mc.player.isShiftKeyDown() && !mc.player.isUsingItem()
                && !mc.player.horizontalCollision
                && (mc.player.isCreative() || mc.player.getFoodData().getFoodLevel() > 6)) {
            mc.player.setSprinting(true);
        }

        if (returnTo >= 0) {
            if (--returnTimer <= 0) {
                inv.setSelectedSlot(returnTo);
                returnTo = -1;
            }
            return;
        }

        if (!cfg.enabled || mc.screen != null || cooldown > 0) return;
        if (!(pressed || (cfg.repeat && held))) return;
        if (mc.player.isUsingItem()) return;
        if (cfg.checkHunger && !mc.player.isCreative() && mc.player.getFoodData().getFoodLevel() <= 6) return;

        int spear = findSpear(inv, cfg);
        if (spear < 0) return;

        int current = inv.getSelectedSlot();
        returnTo = cfg.returnSlot == 0 ? current : cfg.returnSlot - 1;
        returnTimer = Math.max(1, cfg.swapBackTicks);
        cooldown = Math.max(returnTimer + 1, cfg.repeatTicks);

        inv.setSelectedSlot(spear);
        attack.getAsBoolean();
    }

    private static int findSpear(Inventory inv, Config cfg) {
        if (cfg.spearSlot > 0) {
            return usable(inv.getItem(cfg.spearSlot - 1), cfg) ? cfg.spearSlot - 1 : -1;
        }
        for (int i = 0; i < 9; i++) {
            if (usable(inv.getItem(i), cfg)) return i;
        }
        return -1;
    }

    private static boolean usable(ItemStack stack, Config cfg) {
        if (!stack.has(DataComponents.PIERCING_WEAPON)) return false;
        if (!cfg.requireLunge) return true;
        return stack.getEnchantments().keySet().stream()
                .anyMatch(e -> e.getRegisteredName().equals("minecraft:lunge"));
    }
}
