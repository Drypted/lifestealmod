package com.drypted.lifesteal.gui;

import com.drypted.lifesteal.compat.Compat;
import com.drypted.lifesteal.mixin.StoredUserEntryAccessor;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ResolvableProfile;
//?}
//? if >=1.21.9 {
import net.minecraft.server.players.NameAndId;
//?}

public class ReviveGUI {
    public static final Component TITLE = Component.literal("Revive a Player");

    public static class ReviveContainer extends SimpleContainer {
        public ReviveContainer(int size) {
            super(size);
        }
    }

    public static void open(ServerPlayer player) {
        ReviveContainer container = new ReviveContainer(54);
        MinecraftServer server = player.level().getServer();

        int slot = 0;

        for (UserBanListEntry entry : server.getPlayerList().getBans().getEntries()) {
            if (slot >= 54) break;
            //? if >=1.21.9 {
            NameAndId user = entry.getUser();
            GameProfile profile = new GameProfile(user.id(), user.name());
            //?} else {
            /*GameProfile profile = ((StoredUserEntryAccessor<GameProfile>)(Object) entry).lifesteal$getUser();
            *///?}
            container.setItem(slot++, createHead(profile));
        }

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (slot >= 54) break;
            //? if >=1.21.9 {
            boolean banned = server.getPlayerList().getBans().isBanned(new NameAndId(p.getGameProfile()));
            //?} else {
            /*boolean banned = server.getPlayerList().getBans().isBanned(p.getGameProfile());
            *///?}
            if (p.gameMode.getGameModeForPlayer() == GameType.SPECTATOR && !banned) {
                container.setItem(slot++, createHead(p.getGameProfile()));
            }
        }

        player.openMenu(new SimpleMenuProvider(
            (containerId, playerInventory, playerEntity) ->
                new ChestMenu(MenuType.GENERIC_9x6, containerId, playerInventory, container, 6),
            TITLE
        ));
    }

    public static ItemStack createHead(GameProfile profile) {
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        //? if >=1.20.5 {
        //? if >=1.21.9 {
        head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile));
        //?} else {
        /*head.set(DataComponents.PROFILE, new ResolvableProfile(profile));
        *///?}
        //?} else {
        /*head.getOrCreateTag().putString("SkullOwner", Compat.profileName(profile));
        *///?}
        Compat.setCustomName(head, Component.literal("§eRevive " + Compat.profileName(profile)).withStyle(style -> style.withItalic(false)));
        Compat.setCustomString(head, "lifesteal_revive_name", Compat.profileName(profile));
        Compat.setCustomString(head, "lifesteal_revive_uuid", Compat.profileId(profile).toString());
        return head;
    }
}
