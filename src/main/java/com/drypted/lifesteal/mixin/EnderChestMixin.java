package com.drypted.lifesteal.mixin;

import com.drypted.lifesteal.config.LifestealConfigManager;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public class EnderChestMixin {

    @Shadow @Final public Container container;

    // PlayerEnderChestContainer relies on Container's default canPlaceItem implementation, so
    // inject at the slot level where both normal clicks and shift-clicks check whether an item
    // is allowed in the slot.
    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void onMayPlace(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (this.container instanceof PlayerEnderChestContainer
                && LifestealConfigManager.getInstance().dragonEggEnderChestDisabled
                && stack.is(Items.DRAGON_EGG)) {
            cir.setReturnValue(false);
        }
    }
}
