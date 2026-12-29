package com.abyss;

import java.util.Random;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class AbyssClient implements ClientModInitializer {
    private int ticks;
    private Vec3 step = Vec3.ZERO;

    @Override
    public void onInitializeClient() {
        AbyssCallerItem.clientDash = () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            int blocks = new Random().nextBoolean() ? 20 : 15;
            step = mc.player.getLookAngle().scale(blocks / 10.0);
            ticks = 10;
        };
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (ticks <= 0 || mc.player == null) return;
            mc.player.setDeltaMovement(--ticks == 0 ? step.scale(0.15) : step);
        });
    }
}
