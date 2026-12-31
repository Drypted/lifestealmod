package com.drypted.lifesteal.mixin;

import com.drypted.lifesteal.compat.Compat;
import com.drypted.lifesteal.config.LifestealConfigManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderpearlItem.class)
public class EnderPearlMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void onUse(Level world, Player user, InteractionHand hand,
                    CallbackInfoReturnable<InteractionResult> cir) {
        if (!world.isClientSide() &&
            LifestealConfigManager.getInstance().enderPearlDisabled) {
            Compat.sendOverlay(user, Component.literal("§cEnder Pearls are disabled on this server!"));
            cir.setReturnValue(InteractionResult.FAIL);
            //? if >=1.21.2 {
            user.getCooldowns().addCooldown(user.getItemInHand(hand), 20);
            //?} else {
            /*user.getCooldowns().addCooldown((net.minecraft.world.item.Item)(Object)this, 20);
            *///?}
        }
    }
}
