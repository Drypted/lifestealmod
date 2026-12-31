package com.drypted.lifesteal.api;

import com.drypted.lifesteal.compat.Compat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ServerItemHelper {
    public static ItemStack createHeart() {
        ItemStack heart = new ItemStack(Items.NETHER_STAR);
        Compat.setCustomName(heart, Component.literal("§cHeart").withStyle(style -> style.withItalic(false)));
        Compat.setCustomBoolean(heart, "lifesteal_heart", true);
        return heart;
    }

    public static ItemStack createReviveBeacon() {
        ItemStack beacon = new ItemStack(Items.BEACON);
        Compat.setCustomName(beacon, Component.literal("§bRevive Beacon").withStyle(style -> style.withItalic(false)));
        Compat.setCustomBoolean(beacon, "lifesteal_beacon", true);
        return beacon;
    }

    public static boolean isAuthenticHeart(ItemStack stack) {
        return stack.is(Items.NETHER_STAR) && Compat.getCustomBoolean(stack, "lifesteal_heart");
    }

    public static boolean isAuthenticBeacon(ItemStack stack) {
        return stack.is(Items.BEACON) && Compat.getCustomBoolean(stack, "lifesteal_beacon");
    }
}
