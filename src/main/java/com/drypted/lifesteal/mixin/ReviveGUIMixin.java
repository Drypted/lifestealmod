package com.drypted.lifesteal.mixin;

import com.drypted.lifesteal.api.HeartManager;
import com.drypted.lifesteal.api.ServerItemHelper;
import com.drypted.lifesteal.compat.Compat;
import com.drypted.lifesteal.gui.ReviveGUI;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(ServerGamePacketListenerImpl.class)
public class ReviveGUIMixin {

    @Shadow public ServerPlayer player;

    @Inject(method = "handleContainerClick", at = @At("HEAD"), cancellable = true)
    private void onContainerClick(ServerboundContainerClickPacket packet, CallbackInfo ci) {
        if (this.player.containerMenu instanceof ChestMenu chestMenu) {
            if (chestMenu.getContainer() instanceof ReviveGUI.ReviveContainer) {
                ci.cancel(); // prevent taking items out of the menu
                chestMenu.setCarried(ItemStack.EMPTY);

                int slot = Compat.slotNum(packet);
                if (slot < 0 || slot >= chestMenu.getContainer().getContainerSize()) {
                    chestMenu.sendAllDataToRemote(); // sync to prevent ghost blocks
                    return;
                }

                ItemStack clickedItem = chestMenu.getContainer().getItem(slot);
                if (clickedItem.isEmpty()) {
                    chestMenu.sendAllDataToRemote(); // sync to prevent ghost item
                    return;
                }

                String profileName = Compat.getCustomString(clickedItem, "lifesteal_revive_name");
                String profileUuid = Compat.getCustomString(clickedItem, "lifesteal_revive_uuid");
                if (!profileName.isEmpty() && !profileUuid.isEmpty()) {
                    GameProfile targetProfile;
                    try {
                        targetProfile = new GameProfile(UUID.fromString(profileUuid), profileName);
                    } catch (IllegalArgumentException e) {
                        targetProfile = new GameProfile(null, profileName);
                    }

                    boolean success = HeartManager.revivePlayer(this.player.level().getServer(), targetProfile);

                    if (success) {
                        Compat.sendOverlay(this.player, Component.literal("§aSuccessfully revived " + Compat.profileName(targetProfile) + "!"));

                        ItemStack mainHand = this.player.getMainHandItem();
                        if (ServerItemHelper.isAuthenticBeacon(mainHand)) {
                            mainHand.shrink(1);
                        } else {
                            ItemStack offHand = this.player.getOffhandItem();
                            if (ServerItemHelper.isAuthenticBeacon(offHand)) {
                                offHand.shrink(1);
                            }
                        }

                        this.player.closeContainer();
                        return;
                    } else {
                        Compat.sendOverlay(this.player, Component.literal("§cCould not revive " + Compat.profileName(targetProfile) + "."));
                    }
                }

                // sync if failed
                chestMenu.sendAllDataToRemote();
            }
        }
    }
}
