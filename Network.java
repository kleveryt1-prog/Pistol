package com.example.pixelpistol.network;

import com.example.pixelpistol.PistolItem;
import com.example.pixelpistol.PixelPistol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class Network {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(PixelPistol.MODID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Shoot(boolean aiming) {
        static void encode(Shoot msg, FriendlyByteBuf buf) { buf.writeBoolean(msg.aiming); }
        static Shoot decode(FriendlyByteBuf buf) { return new Shoot(buf.readBoolean()); }
        static void handle(Shoot msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null) PistolItem.shoot(player, msg.aiming);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public record Reload() {
        static void encode(Reload msg, FriendlyByteBuf buf) { }
        static Reload decode(FriendlyByteBuf buf) { return new Reload(); }
        static void handle(Reload msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null) PistolItem.startReload(player);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static void register() {
        CHANNEL.registerMessage(0, Shoot.class, Shoot::encode, Shoot::decode, Shoot::handle);
        CHANNEL.registerMessage(1, Reload.class, Reload::encode, Reload::decode, Reload::handle);
    }
}
