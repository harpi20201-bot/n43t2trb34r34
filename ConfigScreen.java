package pl.waterweb;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ConfigScreen extends Screen {
    private final Config config;
    private Config.Bind listening;

    public ConfigScreen(Config config) {
        super(Text.literal("WaterWeb: bind | item lub slot | z ręki | delay | usuń"));
        this.config = config;
    }

    @Override
    protected void init() {
        int x = width / 2 - 155, y = 40;
        for (Config.Bind b : config.binds) {
            String key = b == listening ? "> ? <" : name(b.key);
            button(key, x, y, 80, () -> listening = b);

            TextFieldWidget field = new TextFieldWidget(textRenderer, x + 85, y, 100, 20, Text.literal("item"));
            field.setMaxLength(100);
            field.setText(b.item);
            field.setChangedListener(t -> b.item = t);
            addDrawableChild(field);

            button("Ręka", x + 190, y, 40, () -> {
                var stack = client.player.getMainHandStack();
                if (!stack.isEmpty()) b.item = Registries.ITEM.getId(stack.getItem()).toString();
            });
            button("D: " + b.delay, x + 235, y, 45, () -> b.delay = (b.delay + 1) % 6);
            button("X", x + 285, y, 20, () -> config.binds.remove(b));
            y += 24;
        }
        if (config.binds.size() < 6) {
            button("+ Dodaj bind", width / 2 - 105, y + 6, 100, () -> {
                Config.Bind b = new Config.Bind();
                b.key = 0;
                config.binds.add(b);
            });
        }
        button("Zapisz", width / 2 + 5, y + 6, 100, this::close);
    }

    // Po kliknięciu przebudowuje ekran, żeby odświeżyć napisy
    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), btn -> {
            action.run();
            if (client.currentScreen == this) clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    private String name(int key) {
        if (key == 0) return "brak";
        if (key < 0) return "Mysz " + (-key);
        return InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (listening == null) return super.keyPressed(key, scan, mods);
        listening.key = key == GLFW.GLFW_KEY_ESCAPE ? 0 : key;
        listening = null;
        clearAndInit();
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (listening == null) return super.mouseClicked(mx, my, button);
        listening.key = -button - 1;
        listening = null;
        clearAndInit();
        return true;
    }

    @Override
    public void render(DrawContext context, int mx, int my, float delta) {
        super.render(context, mx, my, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
    }

    @Override
    public void close() {
        config.save();
        super.close();
    }
}
