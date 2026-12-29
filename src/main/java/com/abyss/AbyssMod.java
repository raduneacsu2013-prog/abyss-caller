package com.abyss;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;

public class AbyssMod implements ModInitializer {
    public static Item ABYSS_CALLER;

    @Override
    public void onInitialize() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("abysscaller", "abyss_caller"));
        ABYSS_CALLER = Registry.register(BuiltInRegistries.ITEM, key, new AbyssCallerItem(
                new Item.Properties().setId(key).sword(ToolMaterial.NETHERITE, 3.0f, -2.4f).fireResistant()
                        // no purple glint: the red glow is in the texture
                        .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false)));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> e.accept(ABYSS_CALLER));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                // No fall damage for a few seconds after a dash
                if (AbyssCallerItem.SAFE_UNTIL.getOrDefault(player.getUUID(), 0L) > player.level().getGameTime()) {
                    player.fallDistance = 0;
                }
            }
        });
    }
}
