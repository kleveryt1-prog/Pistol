package com.example.pixelpistol;

import com.example.pixelpistol.network.Network;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(PixelPistol.MODID)
public class PixelPistol {
    public static final String MODID = "pixelpistol";

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);

    public static final RegistryObject<Item> PISTOL =
            ITEMS.register("pistol", () -> new PistolItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> AMMO =
            ITEMS.register("ammo_9mm", () -> new Item(new Item.Properties()));

    public static final RegistryObject<SoundEvent> SHOT = sound("shot");
    public static final RegistryObject<SoundEvent> EMPTY = sound("empty");
    public static final RegistryObject<SoundEvent> RELOAD = sound("reload");

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () ->
                SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, name)));
    }

    public PixelPistol() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        SOUNDS.register(bus);
        bus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(Network::register));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.COMBAT) {
                e.accept(PISTOL);
                e.accept(AMMO);
            }
        });
    }
}
