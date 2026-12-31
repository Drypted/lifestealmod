package com.drypted.lifesteal.compat;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=1.21.11 {
import net.minecraft.server.permissions.Permissions;
//?}
//? if >=26.4 {
/*import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.IntegerArgument;
*///?} else {
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
//?}
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
//?}

/**
 * Small compatibility layer for APIs that changed shape between supported Minecraft versions.
 */
public final class Compat {
    private Compat() {
    }

    public static Identifier id(String namespace, String path) {
        Identifier parsed = Identifier.tryParse(namespace + ":" + path);
        if (parsed == null) {
            throw new IllegalArgumentException("Invalid identifier: " + namespace + ":" + path);
        }
        return parsed;
    }

    public static Identifier parseId(String value) {
        return Identifier.tryParse(value);
    }

    public static java.util.UUID profileId(GameProfile profile) {
        //? if >=1.21.9 {
        return profile.id();
        //?} else {
        /*return profile.getId();
        *///?}
    }

    public static String profileName(GameProfile profile) {
        //? if >=1.21.9 {
        return profile.name();
        //?} else {
        /*return profile.getName();
        *///?}
    }

    public static Item getItem(Identifier id) {
        //? if >=1.21.2 {
        return BuiltInRegistries.ITEM.get(id).map(Holder::value).orElse(null);
        //?} else {
        /*return BuiltInRegistries.ITEM.get(id);
        *///?}
    }

    public static boolean sameItem(ItemStack first, ItemStack second) {
        //? if >=1.20.5 {
        return ItemStack.isSameItemSameComponents(first, second);
        //?} else {
        /*return ItemStack.isSameItemSameTags(first, second);
        *///?}
    }

    public static void setCustomName(ItemStack stack, Component name) {
        //? if >=1.20.5 {
        stack.set(DataComponents.CUSTOM_NAME, name);
        //?} else {
        /*stack.setHoverName(name);
        *///?}
    }

    public static void setLore(ItemStack stack, java.util.List<Component> lines) {
        //? if >=1.20.5 {
        stack.set(DataComponents.LORE, new ItemLore(lines));
        //?} else {
        /*CompoundTag display = stack.getOrCreateTagElement("display");
        ListTag lore = new ListTag();
        for (Component line : lines) {
            lore.add(StringTag.valueOf(Component.Serializer.toJson(line)));
        }
        display.put("Lore", lore);
        *///?}
    }

    public static void setCustomBoolean(ItemStack stack, String key, boolean value) {
        //? if >=1.20.5 {
        CompoundTag tag = customTag(stack);
        tag.putBoolean(key, value);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        //?} else {
        /*stack.getOrCreateTag().putBoolean(key, value);
        *///?}
    }

    public static boolean getCustomBoolean(ItemStack stack, String key) {
        //? if >=1.20.5 {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;
        CompoundTag tag = data.copyTag();
        //? if >=1.21.5 {
        return tag.getBoolean(key).orElse(false);
        //?} else {
        /*return tag.getBoolean(key);
        *///?}
        //?} else {
        /*CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(key);
        *///?}
    }

    public static void setCustomString(ItemStack stack, String key, String value) {
        //? if >=1.20.5 {
        CompoundTag tag = customTag(stack);
        tag.putString(key, value);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        //?} else {
        /*stack.getOrCreateTag().putString(key, value);
        *///?}
    }

    public static String getCustomString(ItemStack stack, String key) {
        //? if >=1.20.5 {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return "";
        CompoundTag tag = data.copyTag();
        //? if >=1.21.5 {
        return tag.getString(key).orElse("");
        //?} else {
        /*return tag.getString(key);
        *///?}
        //?} else {
        /*CompoundTag tag = stack.getTag();
        return tag == null ? "" : tag.getString(key);
        *///?}
    }

    //? if >=1.20.5 {
    private static CompoundTag customTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }
    //?}

    public static String getTagString(CompoundTag tag, String key, String fallback) {
        //? if >=1.21.5 {
        return tag.getString(key).orElse(fallback);
        //?} else {
        /*String value = tag.getString(key);
        return value.isEmpty() ? fallback : value;
        *///?}
    }

    public static void sendOverlay(Player player, Component message) {
        //? if >=26.1 {
        if (player instanceof ServerPlayer serverPlayer) serverPlayer.sendOverlayMessage(message); else player.sendSystemMessage(message);
        //?} else {
        /*if (player instanceof ServerPlayer serverPlayer) serverPlayer.sendSystemMessage(message, true); else player.displayClientMessage(message, true);
        *///?}
    }

    public static void sendSystem(Player player, Component message) {
        //? if >=26.1 {
        player.sendSystemMessage(message);
        //?} else {
        /*if (player instanceof ServerPlayer serverPlayer) serverPlayer.sendSystemMessage(message);
        *///?}
    }

    public static InteractionResult successServer() {
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS_SERVER;
        //?} else {
        /*return InteractionResult.SUCCESS;
        *///?}
    }

    public static boolean hasAdminPermission(CommandSourceStack source) {
        //? if >=1.21.11 {
        return source.permissions().hasPermission(Permissions.COMMANDS_OWNER);
        //?} else {
        /*return source.hasPermission(2);
        *///?}
    }

    public static java.util.function.Predicate<CommandSourceStack> adminPredicate() {
        //? if >=26.4 {
        /*return net.minecraft.commands.Commands.hasPermission(
                new net.minecraft.server.permissions.PermissionCheck.Require(
                        net.minecraft.server.permissions.Permissions.COMMANDS_OWNER));
        *///?} else {
        return Compat::hasAdminPermission;
        //?}
    }

    public static int slotNum(ServerboundContainerClickPacket packet) {
        //? if >=1.21.5 {
        return packet.slotNum();
        //?} else {
        /*return packet.getSlotNum();
        *///?}
    }

    public static Item grayGlass() {
        //? if >=26.2 {
        return Items.STAINED_GLASS_PANE.gray();
        //?} else {
        /*return Items.GRAY_STAINED_GLASS_PANE;
        *///?}
    }

    public static Item blackGlass() {
        //? if >=26.2 {
        return Items.STAINED_GLASS_PANE.black();
        //?} else {
        /*return Items.BLACK_STAINED_GLASS_PANE;
        *///?}
    }

    public static Item lightGrayGlass() {
        //? if >=26.2 {
        return Items.STAINED_GLASS_PANE.lightGray();
        //?} else {
        /*return Items.LIGHT_GRAY_STAINED_GLASS_PANE;
        *///?}
    }

    public static Item redGlass() {
        //? if >=26.2 {
        return Items.STAINED_GLASS_PANE.red();
        //?} else {
        /*return Items.RED_STAINED_GLASS_PANE;
        *///?}
    }

    public static Item limeGlass() {
        //? if >=26.2 {
        return Items.STAINED_GLASS_PANE.lime();
        //?} else {
        /*return Items.LIME_STAINED_GLASS_PANE;
        *///?}
    }

    public static Item limeConcrete() {
        //? if >=26.2 {
        return Items.CONCRETE.lime();
        //?} else {
        /*return Items.LIME_CONCRETE;
        *///?}
    }

    public static Item redConcrete() {
        //? if >=26.2 {
        return Items.CONCRETE.red();
        //?} else {
        /*return Items.RED_CONCRETE;
        *///?}
    }

    public static ArgumentType<Integer> integerArg(int min) {
        //? if >=26.4 {
        /*return IntegerArgument.integer(min);
        *///?} else {
        return IntegerArgumentType.integer(min);
        //?}
    }

    public static int getInt(CommandContext<?> context, String name) {
        //? if >=26.4 {
        /*return IntegerArgument.getInteger(context, name);
        *///?} else {
        return IntegerArgumentType.getInteger(context, name);
        //?}
    }

    public static ArgumentType<Double> doubleArg(double min, double max) {
        //? if >=26.4 {
        /*return DoubleArgument.doubleArg(min, max);
        *///?} else {
        return DoubleArgumentType.doubleArg(min, max);
        //?}
    }

    public static ArgumentType<Double> doubleArg(double min) {
        //? if >=26.4 {
        /*return DoubleArgument.doubleArg(min);
        *///?} else {
        return DoubleArgumentType.doubleArg(min);
        //?}
    }

    public static double getDouble(CommandContext<?> context, String name) {
        //? if >=26.4 {
        /*return DoubleArgument.getDouble(context, name);
        *///?} else {
        return DoubleArgumentType.getDouble(context, name);
        //?}
    }

    public static ArgumentType<Boolean> boolArg() {
        //? if >=26.4 {
        /*return BooleanArgument.bool();
        *///?} else {
        return BoolArgumentType.bool();
        //?}
    }

    public static boolean getBool(CommandContext<?> context, String name) {
        //? if >=26.4 {
        /*return BooleanArgument.getBool(context, name);
        *///?} else {
        return BoolArgumentType.getBool(context, name);
        //?}
    }
}
