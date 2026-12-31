package com.drypted.lifesteal.event;

import com.drypted.lifesteal.api.HeartManager;
import com.drypted.lifesteal.compat.Compat;
import com.drypted.lifesteal.config.LifestealConfig;
import com.drypted.lifesteal.config.LifestealConfigManager;
import com.drypted.lifesteal.item.HeartDropHandler;
import com.mojang.authlib.GameProfile;

//? if >=26.1 {
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
//?} else {
/*import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
*///?}
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.level.GameType;
//? if >=1.21.9 {
import net.minecraft.server.players.NameAndId;
//?}

import java.util.Date;

public class LifestealEvents {
    
    private static void handleKillerReward(ServerPlayer serverVictim, ServerPlayer serverKiller) {
        double killerHealth = HeartManager.getMaxHealth(serverKiller);
        if (killerHealth < LifestealConfig.maxHearts) {
            HeartManager.setMaxHealth(serverKiller, killerHealth + HeartManager.HEART_STEAL_AMOUNT);
            serverKiller.heal((float) HeartManager.HEART_STEAL_AMOUNT);
        } else {
            HeartDropHandler.tryDropHeart(serverVictim, serverKiller);
        }
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            HeartManager.updateHealthAttribute(handler.getPlayer());
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            HeartManager.updateHealthAttribute(newPlayer);
            newPlayer.setHealth(newPlayer.getMaxHealth());
        });

        //? if >=26.1 {
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> {
            HeartManager.updateHealthAttribute(player);
        });
        //?} else {
        /*ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            HeartManager.updateHealthAttribute(player);
        });
        *///?}

        ServerLivingEntityEvents.AFTER_DEATH.register((victim, source) -> {
            if (!(victim instanceof ServerPlayer serverVictim)) return;

            boolean killedByPlayer = source.getEntity() instanceof ServerPlayer;
            ServerPlayer serverKiller = killedByPlayer ? (ServerPlayer) source.getEntity() : null;

            if (killedByPlayer || LifestealConfig.loseHeartsByNaturalCauses) {
                double currentHealth = HeartManager.getMaxHealth(serverVictim);
                double newHealth = currentHealth - HeartManager.HEART_STEAL_AMOUNT;
                
                boolean eliminated = newHealth <= 0.0;
                HeartManager.setMaxHealth(serverVictim, eliminated ? HeartManager.MIN_MAX_HEALTH : newHealth);

                if (serverKiller != null && serverVictim != serverKiller) {
                    handleKillerReward(serverVictim, serverKiller);
                } else if (serverKiller == null) {
                    // Natural death with no killer: the lost heart drops where the player died.
                    HeartDropHandler.tryDropHeart(serverVictim, null);
                }

                if (eliminated) {
                    eliminatePlayer(serverVictim);
                }
            }
        });
    }

    private static void eliminatePlayer(ServerPlayer player) {
        if (LifestealConfig.broadcastElimination) {
            Component msg = Component.literal("§c" + player.getScoreboardName() + " has been eliminated (0 hearts)!");
            player.level().getServer().getPlayerList().broadcastSystemMessage(msg, false);
        }
        if (LifestealConfig.banOnZeroHearts) {
            GameProfile profile = player.getGameProfile();
            //? if >=1.21.9 {
            NameAndId user = new NameAndId(Compat.profileId(profile), Compat.profileName(profile));
            UserBanListEntry banEntry = new UserBanListEntry(
                    user,
                    new Date(),
                    "LifestealMod",
                    null,
                    "You ran out of hearts! Wait to be revived."
            );
            //?} else {
            /*UserBanListEntry banEntry = new UserBanListEntry(
                    profile,
                    new Date(),
                    "LifestealMod",
                    null,
                    "You ran out of hearts! Wait to be revived."
            );
            *///?}
            player.level().getServer().getPlayerList().getBans().add(banEntry);
            player.connection.disconnect(Component.literal("§cYou ran out of hearts and have been eliminated!"));
        } else {
            player.setGameMode(GameType.SPECTATOR);
            Compat.sendOverlay(player, Component.literal("§cYou ran out of hearts! You are now a spectator until revived."));
        }
    }
}