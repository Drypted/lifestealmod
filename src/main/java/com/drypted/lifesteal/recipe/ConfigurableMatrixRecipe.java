package com.drypted.lifesteal.recipe;

import com.drypted.lifesteal.api.ServerItemHelper;
import com.drypted.lifesteal.compat.Compat;
import com.drypted.lifesteal.config.LifestealConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
//? if >=1.20.5 {
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*//? if >=1.20.2 {
import com.mojang.serialization.Codec;
//?}
*///?}
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?} else {
/*import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.network.FriendlyByteBuf;
//? if <1.20.2 {
/^import com.google.gson.JsonObject;
^///?}
*///?}

public class ConfigurableMatrixRecipe implements CraftingRecipe {
    private final String kind; // "heart" or "beacon"

    //? if >=26.1 {
    public static final MapCodec<ConfigurableMatrixRecipe> HEART_CODEC = MapCodec.unit(() -> new ConfigurableMatrixRecipe("heart"));
    public static final MapCodec<ConfigurableMatrixRecipe> BEACON_CODEC = MapCodec.unit(() -> new ConfigurableMatrixRecipe("beacon"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigurableMatrixRecipe> HEART_STREAM_CODEC = StreamCodec.unit(new ConfigurableMatrixRecipe("heart"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigurableMatrixRecipe> BEACON_STREAM_CODEC = StreamCodec.unit(new ConfigurableMatrixRecipe("beacon"));

    public static final RecipeSerializer<ConfigurableMatrixRecipe> HEART_SERIALIZER = new RecipeSerializer<>(HEART_CODEC, HEART_STREAM_CODEC);
    public static final RecipeSerializer<ConfigurableMatrixRecipe> BEACON_SERIALIZER = new RecipeSerializer<>(BEACON_CODEC, BEACON_STREAM_CODEC);
    //?} else {
    /*//? if >=1.20.5 {
    public static final MapCodec<ConfigurableMatrixRecipe> HEART_CODEC = MapCodec.unit(() -> new ConfigurableMatrixRecipe("heart"));
    public static final MapCodec<ConfigurableMatrixRecipe> BEACON_CODEC = MapCodec.unit(() -> new ConfigurableMatrixRecipe("beacon"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigurableMatrixRecipe> HEART_STREAM_CODEC = StreamCodec.unit(new ConfigurableMatrixRecipe("heart"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigurableMatrixRecipe> BEACON_STREAM_CODEC = StreamCodec.unit(new ConfigurableMatrixRecipe("beacon"));

    public static final RecipeSerializer<ConfigurableMatrixRecipe> HEART_SERIALIZER = new RecipeSerializer<ConfigurableMatrixRecipe>() {
        @Override public MapCodec<ConfigurableMatrixRecipe> codec() { return HEART_CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, ConfigurableMatrixRecipe> streamCodec() { return HEART_STREAM_CODEC; }
    };
    public static final RecipeSerializer<ConfigurableMatrixRecipe> BEACON_SERIALIZER = new RecipeSerializer<ConfigurableMatrixRecipe>() {
        @Override public MapCodec<ConfigurableMatrixRecipe> codec() { return BEACON_CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, ConfigurableMatrixRecipe> streamCodec() { return BEACON_STREAM_CODEC; }
    };
    //?} else {
    /^//? if >=1.20.2 {
    public static final Codec<ConfigurableMatrixRecipe> HEART_CODEC = Codec.unit(() -> new ConfigurableMatrixRecipe("heart"));
    public static final Codec<ConfigurableMatrixRecipe> BEACON_CODEC = Codec.unit(() -> new ConfigurableMatrixRecipe("beacon"));

    public static final RecipeSerializer<ConfigurableMatrixRecipe> HEART_SERIALIZER = new RecipeSerializer<ConfigurableMatrixRecipe>() {
        @Override public Codec<ConfigurableMatrixRecipe> codec() { return HEART_CODEC; }
        @Override public ConfigurableMatrixRecipe fromNetwork(FriendlyByteBuf buf) { return new ConfigurableMatrixRecipe("heart"); }
        @Override public void toNetwork(FriendlyByteBuf buf, ConfigurableMatrixRecipe recipe) {}
    };
    public static final RecipeSerializer<ConfigurableMatrixRecipe> BEACON_SERIALIZER = new RecipeSerializer<ConfigurableMatrixRecipe>() {
        @Override public Codec<ConfigurableMatrixRecipe> codec() { return BEACON_CODEC; }
        @Override public ConfigurableMatrixRecipe fromNetwork(FriendlyByteBuf buf) { return new ConfigurableMatrixRecipe("beacon"); }
        @Override public void toNetwork(FriendlyByteBuf buf, ConfigurableMatrixRecipe recipe) {}
    };
    //?} else {
    /^public static final RecipeSerializer<ConfigurableMatrixRecipe> HEART_SERIALIZER = new RecipeSerializer<ConfigurableMatrixRecipe>() {
        @Override public ConfigurableMatrixRecipe fromJson(Identifier id, JsonObject json) { return new ConfigurableMatrixRecipe("heart"); }
        @Override public ConfigurableMatrixRecipe fromNetwork(Identifier id, FriendlyByteBuf buf) { return new ConfigurableMatrixRecipe("heart"); }
        @Override public void toNetwork(FriendlyByteBuf buf, ConfigurableMatrixRecipe recipe) {}
    };
    public static final RecipeSerializer<ConfigurableMatrixRecipe> BEACON_SERIALIZER = new RecipeSerializer<ConfigurableMatrixRecipe>() {
        @Override public ConfigurableMatrixRecipe fromJson(Identifier id, JsonObject json) { return new ConfigurableMatrixRecipe("beacon"); }
        @Override public ConfigurableMatrixRecipe fromNetwork(Identifier id, FriendlyByteBuf buf) { return new ConfigurableMatrixRecipe("beacon"); }
        @Override public void toNetwork(FriendlyByteBuf buf, ConfigurableMatrixRecipe recipe) {}
    };
    ^///?}
    ^///?}
    *///?}

    public ConfigurableMatrixRecipe(String kind) {
        this.kind = kind;
    }

    //? if >=1.21 {
    @Override
    public boolean matches(CraftingInput input, Level level) {
        int inputWidth = input.width();
        int inputHeight = input.height();
    //?} else {
    /*@Override
    public boolean matches(CraftingContainer input, Level level) {
        int inputWidth = input.getWidth();
        int inputHeight = input.getHeight();
    *///?}
        if ("heart".equals(kind) && !LifestealConfig.heartRecipeEnabled) return false;
        if ("beacon".equals(kind) && !LifestealConfig.beaconRecipeEnabled) return false;

        ItemStack[] targetMatrix = "heart".equals(kind) ?
                LifestealConfig.heartRecipeMatrix :
                LifestealConfig.beaconRecipeMatrix;

        int minX = 3, maxX = 0, minY = 3, maxY = 0;
        boolean targetEmpty = true;

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                ItemStack stack = targetMatrix[y * 3 + x];
                if (stack != null && !stack.isEmpty()) {
                    targetEmpty = false;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (targetEmpty) return input.isEmpty();

        int targetWidth = maxX - minX + 1;
        int targetHeight = maxY - minY + 1;

        if (inputWidth != targetWidth || inputHeight != targetHeight) return false;

        for (int y = 0; y < targetHeight; y++) {
            for (int x = 0; x < targetWidth; x++) {
                ItemStack gridItem = input.getItem(y * targetWidth + x);
                ItemStack targetItem = targetMatrix[(minY + y) * 3 + (minX + x)];

                if (!ItemStack.isSameItem(gridItem, targetItem)) {
                    return false;
                }
            }
        }
        return true;
    }

    //? if >=26.1 {
    @Override
    public ItemStack assemble(CraftingInput input) {
        return "heart".equals(kind) ? ServerItemHelper.createHeart() : ServerItemHelper.createReviveBeacon();
    }
    //?} else {
    /*//? if >=1.21.2 {
    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return "heart".equals(kind) ? ServerItemHelper.createHeart() : ServerItemHelper.createReviveBeacon();
    }
    //?} else {
    /^//? if >=1.20.5 {
    //? if >=1.21 {
    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return "heart".equals(kind) ? ServerItemHelper.createHeart() : ServerItemHelper.createReviveBeacon();
    }
    //?} else {
    /^@Override
    public ItemStack assemble(CraftingContainer input, HolderLookup.Provider registries) {
        return "heart".equals(kind) ? ServerItemHelper.createHeart() : ServerItemHelper.createReviveBeacon();
    }
    ^///?}

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return "heart".equals(kind) ? ServerItemHelper.createHeart() : ServerItemHelper.createReviveBeacon();
    }
    //?} else {
    /^@Override
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        return "heart".equals(kind) ? ServerItemHelper.createHeart() : ServerItemHelper.createReviveBeacon();
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return "heart".equals(kind) ? ServerItemHelper.createHeart() : ServerItemHelper.createReviveBeacon();
    }
    ^///?}
    ^///?}
    *///?}

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    //? if >=1.21.2 {
    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }
    //?}

    //? if <1.20.2 {
    /*@Override
    public Identifier getId() {
        return Compat.id("lifesteal", kind + "_matrix");
    }
    *///?}

    //? if >=1.21.2 {
    @Override
    public RecipeSerializer<? extends CraftingRecipe> getSerializer() {
        return "heart".equals(kind) ? HEART_SERIALIZER : BEACON_SERIALIZER;
    }
    //?} else {
    /*@Override
    public RecipeSerializer<?> getSerializer() {
        return "heart".equals(kind) ? HEART_SERIALIZER : BEACON_SERIALIZER;
    }
    *///?}

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    //? if >=1.21.2 {
    @Override
    public String group() {
        return "";
    }
    //?} else {
    /*@Override
    public String getGroup() {
        return "";
    }
    *///?}

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
