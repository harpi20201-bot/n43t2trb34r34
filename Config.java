package pl.waterweb;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    public static class Bind {
        public int key = GLFW.GLFW_KEY_V;   // ujemne = przycisk myszy
        public String item = "cobweb";      // id itemu albo numer slotu 1-9
        public int delay = 1;               // ticki między wodą a zabraniem
        transient boolean wasDown;
    }

    public List<Bind> binds = new ArrayList<>();

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("waterweb.json");

    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null && c.binds != null) return c;
        } catch (Exception ignored) { }
        Config c = new Config();
        c.binds.add(new Bind());
        return c;
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
