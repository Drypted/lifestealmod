package com.drypted.lifesteal.mixin;

import com.drypted.lifesteal.compat.Compat;
import com.drypted.lifesteal.config.LifestealConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RespawnAnchorBlock.class)
public class RespawnAnchorMixin {

    //? if <1.20.5 {
    /*@Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void restrictCharging(BlockState state, Level level, BlockPos pos,
                                  Player player, InteractionHand hand, BlockHitResult hitResult,
                                  CallbackInfoReturnable<InteractionResult> cir) {
        if (denyOutsideNether(level, player)) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
    *///?} else {
    //? if <1.21.2 {
    /*@Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void restrictCharging(ItemStack itemStack, BlockState state, Level level, BlockPos pos,
                                  Player player, InteractionHand hand, BlockHitResult hitResult,
                                  CallbackInfoReturnable<net.minecraft.world.ItemInteractionResult> cir) {
        if (denyOutsideNether(level, player)) {
            cir.setReturnValue(net.minecraft.world.ItemInteractionResult.FAIL);
        }
    }
    *///?} else {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void restrictCharging(ItemStack itemStack, BlockState state, Level level, BlockPos pos,
                                  Player player, InteractionHand hand, BlockHitResult hitResult,
                                  CallbackInfoReturnable<InteractionResult> cir) {
        if (denyOutsideNether(level, player)) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
    //?}

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void restrictSpawnSetting(BlockState state, Level level, BlockPos pos, Player player,
                                      BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (denyOutsideNether(level, player)) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
    //?}

    private static boolean denyOutsideNether(Level level, Player player) {
        if (!LifestealConfig.respawnAnchorNetherOnly) return false;
        if (level.dimension() != Level.NETHER) {
            if (!level.isClientSide()) {
                Compat.sendOverlay(player, Component.literal("§cRespawn Anchors only work in the Nether!"));
            }
            return true;
        }
        return false;
    }

    //? if >=1.21.11 {
    @Inject(method = "canSetSpawn", at = @At("HEAD"), cancellable = true)
    private static void restrictSpawnCheck(ServerLevel level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!LifestealConfig.respawnAnchorNetherOnly) return;
        if (level.dimension() != Level.NETHER) {
            cir.setReturnValue(false);
        }
    }
    //?} else {
    /*@Inject(method = "canSetSpawn", at = @At("HEAD"), cancellable = true)
    private static void restrictSpawnCheck(Level level, CallbackInfoReturnable<Boolean> cir) {
        if (!LifestealConfig.respawnAnchorNetherOnly) return;
        if (level.dimension() != Level.NETHER) {
            cir.setReturnValue(false);
        }
    }
    *///?}
}
