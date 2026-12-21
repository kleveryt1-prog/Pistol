package com.example.pixelpistol.client;

import net.minecraft.util.Mth;

/** Состояние анимаций локального игрока. */
public final class ClientState {
    static int ticks;
    static int lastShot = -100;
    static float aim, aimOld;

    /** 1 сразу после выстрела, плавно до 0. */
    static float kick(float partial) {
        float t = (ticks - lastShot + partial) / 4.0F;
        return t >= 1 ? 0 : Mth.square(1 - Math.max(t, 0));
    }

    static float aim(float partial) {
        return Mth.lerp(partial, aimOld, aim);
    }

    /** Плавный переход 0..1 на отрезке [from, to]. */
    static float ramp(float x, float from, float to) {
        float t = Mth.clamp((x - from) / (to - from), 0, 1);
        return t * t * (3 - 2 * t);
    }
}
