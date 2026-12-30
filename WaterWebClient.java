package pl.waterweb;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class WaterWebClient implements ClientModInitializer {
    private Config config;
    private Config.Bind active;
    private int wait, waterSlot;
    private boolean menuWasDown;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient mc) {
        boolean free = mc.player != null && mc.interactionManager != null && mc.currentScreen == null;

        boolean menu = down(mc, GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (free && menu && !menuWasDown) {
            active = null;
            mc.setScreen(new ConfigScreen(config));
            free = false;
        }
        menuWasDown = menu;

        Config.Bind pressed = null;
        for (Config.Bind b : config.binds) {
            boolean d = down(mc, b.key);
            if (d && !b.wasDown) pressed = b;
            b.wasDown = d;
        }

        if (!free) {
            active = null;
            return;
        }

        if (active == null) {
            if (pressed == null) return;
            waterSlot = find(mc, "water_bucket");
            if (waterSlot == -1) return;
            active = pressed;
            wait = active.delay;
            mc.player.getInventory().selectedSlot = waterSlot;
            use(mc);                  // stawia wodę
            if (wait > 0) return;     // delay 0 = wszystko w jednym ticku
        } else if (--wait > 0) {
            return;
        }

        mc.player.getInventory().selectedSlot = waterSlot;
        if (mc.player.getMainHandStack().isOf(Items.BUCKET)) use(mc); // zabiera wodę
        swap(mc, active.item);
        active = null;
    }

    private void use(MinecraftClient mc) {
        if (mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND).isAccepted())
            mc.player.swingHand(Hand.MAIN_HAND);
    }

    private void swap(MinecraftClient mc, String item) {
        int slot = find(mc, item);
        if (slot == -1) return;
        mc.player.getInventory().selectedSlot = slot;
        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit).isAccepted())
            mc.player.swingHand(Hand.MAIN_HAND);
    }

    private int find(MinecraftClient mc, String item) {
        String s = item.trim().toLowerCase();
        if (s.matches("[1-9]")) return Integer.parseInt(s) - 1;
        if (!s.contains(":")) s = "minecraft:" + s;
        for (int i = 0; i < 9; i++) {
            var stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && Registries.ITEM.getId(stack.getItem()).toString().equals(s)) return i;
        }
        return -1;
    }

    static boolean down(MinecraftClient mc, int key) {
        long window = mc.getWindow().getHandle();
        if (key < 0) return GLFW.glfwGetMouseButton(window, -key - 1) == GLFW.GLFW_PRESS;
        return key > 0 && InputUtil.isKeyPressed(window, key);
    }
}
