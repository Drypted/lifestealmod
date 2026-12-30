package com.drypted.lifesteal.item;

import com.drypted.lifesteal.api.HeartManager;
import com.drypted.lifesteal.api.ServerItemHelper;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class HeartDropHandler {
    /**
     * Drops a heart at the victim's death position.
     *
     * <p>When a killer is present, the heart only drops if the killer is already at the maximum
     * heart limit (otherwise the killer receives the heart directly). A {@code null} killer means
     * the victim died from a natural cause and the lost heart drops for anyone to pick up.
     */
    public static void tryDropHeart(ServerPlayer victim, ServerPlayer killer) {
        if (killer != null && HeartManager.getMaxHealth(killer) < HeartManager.DEFAULT_MAX_HEALTH) {
            return;
        }

        ItemStack heartStack = ServerItemHelper.createHeart();
        ItemEntity drop = new ItemEntity(
                victim.level(),
                victim.getX(), victim.getY(), victim.getZ(),
                heartStack
        );
        victim.level().addFreshEntity(drop);
    }
}
