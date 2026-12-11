package local.spearlunge;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;

/** Saved to .minecraft/config/spearlunge.json */
public class Config {
    public boolean enabled = true;
    public boolean repeat = false;
    public boolean requireLunge = true;
    public boolean checkHunger = true;
    public int lungeKey = GLFW.GLFW_KEY_V;
    public int menuKey = GLFW.GLFW_KEY_RIGHT_SHIFT;
    public int spearSlot = 0;     // 0 = auto-detect, 1-9 = fixed
    public int returnSlot = 0;    // 0 = previous slot, 1-9 = fixed
    public int swapBackTicks = 1;
    public int repeatTicks = 6;
    public boolean autoSprint = false;
    public int accent = 0;        // menu colour

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("spearlunge.json");
    public static final Config INSTANCE = load();

    private static Config load() {
        try {
            Config c = GSON.fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {
            // missing or broken file: use defaults
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[spearlunge] could not save config: " + e);
        }
    }
}
