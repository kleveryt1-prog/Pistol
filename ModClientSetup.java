package com.example.pixelpistol.client;

import com.example.pixelpistol.PistolItem;
import com.example.pixelpistol.PixelPistol;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = PixelPistol.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModClientSetup {
    public static final KeyMapping RELOAD_KEY = new KeyMapping("key.pixelpistol.reload",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.pixelpistol");

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(RELOAD_KEY);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("ammo", (gui, graphics, partial, width, height) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            ItemStack stack = mc.player.getMainHandItem();
            if (!(stack.getItem() instanceof PistolItem)) return;
            int ammo = stack.hasTag() ? stack.getTag().getInt("Ammo") : 0;
            String text = PistolItem.getReload(stack) > 0 ? "..." : ammo + " / " + PistolItem.MAG_SIZE;
            graphics.drawString(mc.font, text, width - mc.font.width(text) - 12, height - 20,
                    ammo == 0 ? 0xFF5555 : 0xFFFFFF);
        });
    }
}
