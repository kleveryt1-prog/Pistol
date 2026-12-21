package com.example.pixelpistol.client;

import com.example.pixelpistol.PistolItem;
import com.example.pixelpistol.PixelPistol;
import com.example.pixelpistol.network.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PixelPistol.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private static boolean triggerHeld;

    private static boolean holding(LocalPlayer player) {
        return player != null && player.getMainHandItem().getItem() instanceof PistolItem;
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!event.isAttack() || !holding(player)) return;
        event.setCanceled(true);
        event.setSwingHand(false);
        if (triggerHeld) return;          // полуавтомат: один клик - один выстрел
        triggerHeld = true;

        ItemStack stack = player.getMainHandItem();
        if (player.isSpectator() || PistolItem.getReload(stack) > 0) return;
        if (ClientState.ticks - ClientState.lastShot < PistolItem.FIRE_DELAY) return;
        Network.CHANNEL.sendToServer(new Network.Shoot(ClientState.aim > 0.5F));

        boolean hasAmmo = stack.hasTag() && stack.getTag().getInt("Ammo") > 0;
        if (hasAmmo || player.getAbilities().instabuild) {
            ClientState.lastShot = ClientState.ticks;
            // отдача камеры
            player.setXRot(player.getXRot() - (ClientState.aim > 0.5F ? 1.0F : 2.0F));
            player.setYRot(player.getYRot() + (player.getRandom().nextFloat() - 0.5F));
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        ClientState.ticks++;
        if (!mc.options.keyAttack.isDown()) triggerHeld = false;

        boolean aiming = holding(mc.player) && mc.screen == null && mc.options.keyUse.isDown()
                && PistolItem.getReload(mc.player.getMainHandItem()) == 0;
        ClientState.aimOld = ClientState.aim;
        ClientState.aim = Mth.clamp(ClientState.aim + (aiming ? 0.25F : -0.25F), 0, 1);

        while (ModClientSetup.RELOAD_KEY.consumeClick()) {
            if (holding(mc.player)) Network.CHANNEL.sendToServer(new Network.Reload());
        }
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov()) return;
        float aim = ClientState.aim((float) event.getPartialTick());
        event.setFOV(event.getFOV() * (1.0 - 0.25 * aim));
    }
}
