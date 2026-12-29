package com.abyss;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AbyssCallerItem extends Item {
    public static final Map<UUID, Long> SAFE_UNTIL = new HashMap<>();
    public static Runnable clientDash = () -> {};
    private static final int CHARGE_TICKS = 100;

    public AbyssCallerItem(Properties properties) { super(properties); }

    @Override
    public Component getName(ItemStack stack) {
        String base = "Abyss Caller";
        String junk = "#@$%&?!XZQKVW0379";
        long time = System.currentTimeMillis() / 90;
        Random random = new Random(time);
        MutableComponent out = Component.empty();
        for (int i = 0; i < base.length(); i++) {
            char c = base.charAt(i);
            if (c != ' ' && random.nextInt(9) == 0) c = junk.charAt(random.nextInt(junk.length()));
            ChatFormatting color = (i + time / 3) % 2 == 0 ? ChatFormatting.DARK_PURPLE : ChatFormatting.BLACK;
            out.append(Component.literal(String.valueOf(c)).withStyle(color, ChatFormatting.BOLD));
        }
        return out;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
            player.getCooldowns().addCooldown(stack, 30);
            if (level.isClientSide()) {
                clientDash.run();
            } else {
                SAFE_UNTIL.put(player.getUUID(), level.getGameTime() + 100);
                level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1f, 1.4f);
            }
            return InteractionResult.SUCCESS;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return 72000; }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) { return ItemUseAnimation.BOW; }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        int held = getUseDuration(stack, user) - remaining;
        if (!(level instanceof ServerLevel server) || !(user instanceof Player player)) return;
        if (held > 0 && held % 20 == 0 && held < CHARGE_TICKS) {
            server.playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 2f, 1f);
        }
        if (held != CHARGE_TICKS) return;

        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(20));
        for (int i = 1; i <= 20; i++) {
            Vec3 p = start.add(look.scale(i));
            server.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        server.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 3f, 1f);
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(1),
                e -> e != player && e.isAlive())) {
            if (target.getBoundingBox().inflate(0.6).clip(start, end).isPresent()) {
                target.hurtServer(server, server.damageSources().indirectMagic(player, player), 8.0f);
            }
        }
        player.getCooldowns().addCooldown(stack, 100);
        player.stopUsingItem();
    }
}
