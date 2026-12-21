package com.example.pixelpistol;

import com.example.pixelpistol.client.PistolClientExtensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class PistolItem extends Item {
    // Баланс: меняйте здесь
    public static final int MAG_SIZE = 15;
    public static final int RELOAD_TICKS = 40;   // 2 секунды
    public static final int FIRE_DELAY = 4;      // тиков между выстрелами
    public static final float DAMAGE = 6.0F;     // 3 сердца
    public static final float HEADSHOT = 1.5F;
    public static final double RANGE = 64.0;

    public PistolItem(Properties properties) {
        super(properties);
    }

    public static int getAmmo(ItemStack stack) {
        return stack.getOrCreateTag().getInt("Ammo");
    }

    public static int getReload(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt("Reload") : 0;
    }

    private static void play(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                sound, SoundSource.PLAYERS, volume, pitch);
    }

    public static void shoot(ServerPlayer player, boolean aiming) {
        ItemStack stack = player.getMainHandItem();
        if (player.isSpectator() || !(stack.getItem() instanceof PistolItem pistol)) return;
        if (getReload(stack) > 0 || player.getCooldowns().isOnCooldown(pistol)) return;

        if (getAmmo(stack) <= 0) {
            play(player, PixelPistol.EMPTY.get(), 0.6F, 1.0F);
            startReload(player);
            return;
        }
        if (!player.getAbilities().instabuild) {
            stack.getOrCreateTag().putInt("Ammo", getAmmo(stack) - 1);
        }
        // на тик меньше клиентской задержки, чтобы пинг не "съедал" выстрелы
        player.getCooldowns().addCooldown(pistol, FIRE_DELAY - 1);
        play(player, PixelPistol.SHOT.get(), 2.0F, 0.95F + player.getRandom().nextFloat() * 0.1F);

        ServerLevel level = player.serverLevel();
        double spread = aiming ? 0.004 : 0.025;
        Vec3 dir = player.getLookAngle().add(
                player.getRandom().nextGaussian() * spread,
                player.getRandom().nextGaussian() * spread,
                player.getRandom().nextGaussian() * spread).normalize();
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(dir.scale(RANGE));

        BlockHitResult block = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();

        AABB area = new AABB(start, end).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, start, end, area,
                e -> e instanceof LivingEntity && e.isAlive() && e.isPickable() && !e.isSpectator());

        Vec3 smoke = start.add(dir.scale(1.0)).add(0, -0.15, 0);
        level.sendParticles(ParticleTypes.SMOKE, smoke.x, smoke.y, smoke.z, 3, 0.02, 0.02, 0.02, 0.01);

        if (hit != null) {
            LivingEntity target = (LivingEntity) hit.getEntity();
            // точка входа луча в хитбокс (для проверки попадания в голову)
            Vec3 point = target.getBoundingBox().inflate(0.3).clip(start, end).orElse(hit.getLocation());
            boolean head = point.y > target.getEyeY() - 0.25;
            target.invulnerableTime = 0;
            target.hurt(player.damageSources().playerAttack(player), head ? DAMAGE * HEADSHOT : DAMAGE);
            level.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 6, 0.1, 0.1, 0.1, 0.1);
        } else if (block.getType() != HitResult.Type.MISS) {
            BlockPos pos = block.getBlockPos();
            BlockState state = level.getBlockState(pos);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    end.x, end.y, end.z, 8, 0.05, 0.05, 0.05, 0.05);
            level.playSound(null, pos, state.getSoundType().getHitSound(), SoundSource.BLOCKS, 1.0F, 1.2F);
        }
    }

    public static void startReload(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof PistolItem)) return;
        if (getReload(stack) > 0 || getAmmo(stack) >= MAG_SIZE) return;
        if (!player.getAbilities().instabuild
                && !player.getInventory().contains(new ItemStack(PixelPistol.AMMO.get()))) return;
        stack.getOrCreateTag().putInt("Reload", RELOAD_TICKS);
        play(player, PixelPistol.RELOAD.get(), 1.0F, 1.0F);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        int reload = getReload(stack);
        if (level.isClientSide || reload <= 0 || !(entity instanceof Player player)) return;
        if (!selected) {                     // убрали оружие - перезарядка отменяется
            stack.getOrCreateTag().putInt("Reload", 0);
            return;
        }
        stack.getOrCreateTag().putInt("Reload", reload - 1);
        if (reload == 1) finishReload(stack, player);
    }

    private void finishReload(ItemStack stack, Player player) {
        int need = MAG_SIZE - getAmmo(stack);
        if (!player.getAbilities().instabuild) {
            int taken = 0;
            for (int i = 0; i < player.getInventory().getContainerSize() && taken < need; i++) {
                ItemStack s = player.getInventory().getItem(i);
                if (!s.is(PixelPistol.AMMO.get())) continue;
                int n = Math.min(need - taken, s.getCount());
                s.shrink(n);
                taken += n;
            }
            need = taken;
        }
        stack.getOrCreateTag().putInt("Ammo", getAmmo(stack) + need);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return true;    // пистолетом не бьём, а стреляем
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(this);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int ammo = stack.hasTag() ? stack.getTag().getInt("Ammo") : 0;
        tooltip.add(Component.translatable("tooltip.pixelpistol.ammo", ammo, MAG_SIZE));
        tooltip.add(Component.translatable("tooltip.pixelpistol.controls"));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new PistolClientExtensions());
    }
}
