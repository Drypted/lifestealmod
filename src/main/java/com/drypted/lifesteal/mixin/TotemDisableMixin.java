package com.drypted.lifesteal.mixin;

import com.drypted.lifesteal.config.LifestealConfig;
import com.drypted.lifesteal.config.LifestealConfigManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class TotemDisableMixin {
    @Inject(method = "checkTotemDeathProtection", at = @At("HEAD"), cancellable = true)
    private void onCheckTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer player
                && LifestealConfigManager.getInstance().totemDisabled) {
            // Only notify players who actually tried to use a totem; a normal death without a
            // totem must not print the "disabled" message.
            boolean hasTotem = player.getMainHandItem().is(Items.TOTEM_OF_UNDYING)
                    || player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
            if (hasTotem) {
                player.sendSystemMessage(Component.literal(
                        LifestealConfig.messagePrefix + "\u00a7cTotem of Undying is disabled on this server!"));
            }
            // Totem will not save the player
            cir.setReturnValue(false);
        }
    }
}
