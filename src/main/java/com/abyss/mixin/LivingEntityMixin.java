package com.abyss.mixin;

import com.abyss.AbyssMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    // Replaces melee damage, so Sharpness, Strength and crits make no difference
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float abyss$fixedDamage(float amount, ServerLevel level, DamageSource source) {
        if (abyss$isSwordHit(source)) {
            Player player = (Player) source.getDirectEntity();
            return player.getRandom().nextBoolean() ? 4.0f : 3.0f;
        }
        return amount;
    }

    // Armor and toughness don't reduce sword hits (armor still loses durability)
    @Redirect(method = "getDamageAfterArmorAbsorb", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/CombatRules;getDamageAfterAbsorb(Lnet/minecraft/world/entity/LivingEntity;FLnet/minecraft/world/damagesource/DamageSource;FF)F"))
    private float abyss$ignoreArmor(LivingEntity target, float amount, DamageSource source, float armor, float toughness) {
        return abyss$isSwordHit(source) ? amount
                : CombatRules.getDamageAfterAbsorb(target, amount, source, armor, toughness);
    }

    // Protection enchantments don't reduce sword hits either
    @Redirect(method = "getDamageAfterMagicAbsorb", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getDamageProtection(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)F"))
    private float abyss$ignoreProtection(ServerLevel level, LivingEntity target, DamageSource source) {
        return abyss$isSwordHit(source) ? 0.0f
                : EnchantmentHelper.getDamageProtection(level, target, source);
    }

    @Unique
    private static boolean abyss$isSwordHit(DamageSource source) {
        return source.is(DamageTypes.PLAYER_ATTACK) && source.getDirectEntity() instanceof Player player
                && player.getMainHandItem().is(AbyssMod.ABYSS_CALLER);
    }
}
