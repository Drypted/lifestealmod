package com.drypted.lifesteal.mixin;

import com.drypted.lifesteal.api.HeartManager;
import com.drypted.lifesteal.api.ServerItemHelper;
import com.drypted.lifesteal.compat.Compat;
import com.drypted.lifesteal.config.LifestealConfig;
import com.drypted.lifesteal.gui.ReviveGUI;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class ItemUseMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void onRightClick(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (world.isClientSide() || !(user instanceof ServerPlayer serverPlayer)) return;

        ItemStack heldItem = user.getItemInHand(hand);

        if (ServerItemHelper.isAuthenticHeart(heldItem)) {
            double currentHearts = HeartManager.getMaxHealth(serverPlayer) / 2.0;
            double absoluteMaxHearts = LifestealConfig.maxHearts / 2.0;

            if (currentHearts < absoluteMaxHearts) {
                HeartManager.setMaxHealth(serverPlayer, (currentHearts + 1) * 2.0);
                if (!serverPlayer.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }
                Compat.sendOverlay(serverPlayer, Component.literal("§aYou gained 1 heart! Now at " + (currentHearts + 1) + "/" + absoluteMaxHearts + " hearts."));
                cir.setReturnValue(Compat.successServer());
            } else {
                Compat.sendOverlay(serverPlayer, Component.literal("§cYou are at the absolute maximum (" + absoluteMaxHearts + " hearts)!"));
                cir.setReturnValue(InteractionResult.FAIL);
            }
            return;
        }

        if (ServerItemHelper.isAuthenticBeacon(heldItem)) {
            ReviveGUI.open(serverPlayer);
            cir.setReturnValue(Compat.successServer());
        }
    }
}