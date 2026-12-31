package com.drypted.lifesteal.api;

import com.drypted.lifesteal.Lifesteal;
import com.drypted.lifesteal.compat.Compat;
import com.drypted.lifesteal.config.LifestealConfig;
import com.drypted.lifesteal.config.LifestealConfigManager;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
//? if >=1.21.9 {
import net.minecraft.server.players.NameAndId;
//?}
//? if <1.21 {
/*import java.util.UUID;
import java.nio.charset.StandardCharsets;
*///?}

import java.io.File;
import java.util.Set;

public class HeartManager {

    public static final double DEFAULT_MAX_HEALTH = 20.0; // 10 hearts
    public static final double MIN_MAX_HEALTH = 2.0;      // 1 heart

    public static final double HEART_STEAL_AMOUNT = 2.0;   // 1 heart

    public static double getMaxHeartLimit() {
        return LifestealConfig.maxHearts; // in HP (2 per heart)
    }

    public static double getMaxHealth(ServerPlayer player) {
        return LifestealConfigManager.getStoredHealth(player.getUUID());
    }

    public static void setMaxHealth(ServerPlayer player, double newMax) {
        double clamped = Math.min(getMaxHeartLimit(), Math.max(MIN_MAX_HEALTH, newMax));
        LifestealConfigManager.setStoredHealth(player.getUUID(), clamped);
        updateHealthAttribute(player);
        MinecraftServer server = player.level().getServer();
        if (server != null) {
            LifestealConfigManager.save(server);
        }
    }

    public static void updateHealthAttribute(ServerPlayer player) {
        double target = getMaxHealth(player);
        double delta = target - DEFAULT_MAX_HEALTH;

        var attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null) return;

        //? if >=1.21 {
        Identifier modifierId = Compat.id(Lifesteal.MOD_ID, "max_health_modifier");
        attribute.removeModifier(modifierId);

        if (delta != 0) {
            attribute.addPermanentModifier(new AttributeModifier(
                    modifierId, delta, AttributeModifier.Operation.ADD_VALUE
            ));
        }
        //?} else {
        /*UUID modifierId = UUID.nameUUIDFromBytes((Lifesteal.MOD_ID + ":max_health_modifier").getBytes(StandardCharsets.UTF_8));
        attribute.removeModifier(modifierId);

        if (delta != 0) {
            //? if >=1.20.5 {
            attribute.addPermanentModifier(new AttributeModifier(
                    modifierId, Lifesteal.MOD_ID + ":max_health_modifier", delta, AttributeModifier.Operation.ADD_VALUE
            ));
            //?} else {
            /^attribute.addPermanentModifier(new AttributeModifier(
                    modifierId, Lifesteal.MOD_ID + ":max_health_modifier", delta, AttributeModifier.Operation.ADDITION
            ));
            ^///?}
        }
        *///?}

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void transferHearts(ServerPlayer victim, ServerPlayer killer) {
        double victimHealth = getMaxHealth(victim);
        double killerHealth = getMaxHealth(killer);

        double newVictim = Math.max(MIN_MAX_HEALTH, victimHealth - HEART_STEAL_AMOUNT);
        double newKiller = Math.min(getMaxHeartLimit(), killerHealth + HEART_STEAL_AMOUNT);

        setMaxHealth(victim, newVictim);
        setMaxHealth(killer, newKiller);
        killer.heal((float) HEART_STEAL_AMOUNT);
    }

    public static boolean revivePlayer(MinecraftServer server, GameProfile profile) {
        boolean revived = false;

        //? if >=1.21.9 {
        NameAndId nameAndId = new NameAndId(Compat.profileId(profile), Compat.profileName(profile));
        if (server.getPlayerList().getBans().isBanned(nameAndId)) {
            server.getPlayerList().getBans().remove(nameAndId);
            revived = true;
        }
        //?} else {
        /*if (server.getPlayerList().getBans().isBanned(profile)) {
            server.getPlayerList().getBans().remove(profile);
            revived = true;
        }
        *///?}

        ServerPlayer onlinePlayer = server.getPlayerList().getPlayer(Compat.profileId(profile));
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        BlockPos overworldSpawn;
        //? if >=1.21.9 {
        overworldSpawn = overworld.getLevelData().getRespawnData().pos();
        //?} else {
        /*overworldSpawn = overworld.getSharedSpawnPos();
        *///?}

        if (onlinePlayer != null) {
            if (onlinePlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                onlinePlayer.setGameMode(GameType.SURVIVAL);
            }
            setMaxHealth(onlinePlayer, LifestealConfig.reviveAtHearts);
            onlinePlayer.setHealth((float) LifestealConfig.reviveAtHearts);
            //? if >=1.21.2 {
            onlinePlayer.teleportTo(overworld, overworldSpawn.getX() + 0.5, overworldSpawn.getY(),
                    overworldSpawn.getZ() + 0.5, Set.of(), 0.0F, 0.0F, true);
            //?} else {
            /*onlinePlayer.teleportTo(overworld, overworldSpawn.getX() + 0.5, overworldSpawn.getY(),
                    overworldSpawn.getZ() + 0.5, Set.of(), 0.0F, 0.0F);
            *///?}
            Compat.sendOverlay(onlinePlayer, Component.literal("§aYou have been revived!"));
            revived = true;
        } else {
            try {
                File playerDataDir = server.getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile();
                File playerFile = new File(playerDataDir, Compat.profileId(profile) + ".dat");
                if (playerFile.exists()) {
                    //? if >=1.20.3 {
                    CompoundTag tag = NbtIo.readCompressed(playerFile.toPath(), NbtAccounter.unlimitedHeap());
                    //?} else {
                    /*CompoundTag tag = NbtIo.readCompressed(playerFile);
                    *///?}
                    tag.putInt("playerGameType", GameType.SURVIVAL.getId());
                    tag.putFloat("Health", (float) LifestealConfig.reviveAtHearts);
                    ListTag posTag = new ListTag();
                    posTag.add(DoubleTag.valueOf(overworldSpawn.getX() + 0.5));
                    posTag.add(DoubleTag.valueOf(overworldSpawn.getY()));
                    posTag.add(DoubleTag.valueOf(overworldSpawn.getZ() + 0.5));
                    tag.put("Pos", posTag);
                    //? if >=1.21.11 {
                    tag.putString("Dimension", Level.OVERWORLD.identifier().toString());
                    //?} else {
                    /*tag.putString("Dimension", Level.OVERWORLD.location().toString());
                    *///?}
                    //? if >=1.20.3 {
                    NbtIo.writeCompressed(tag, playerFile.toPath());
                    //?} else {
                    /*NbtIo.writeCompressed(tag, playerFile);
                    *///?}
                    LifestealConfigManager.setStoredHealth(Compat.profileId(profile), LifestealConfig.reviveAtHearts);
                    LifestealConfigManager.save(server);
                    revived = true;
                }
            } catch (Exception ignored) {
            }
        }
        return revived;
    }
}
