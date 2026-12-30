package com.drypted.lifesteal.mixin;

import com.drypted.lifesteal.config.LifestealConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level.ExplosionInteraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Makes the "disable end crystal damage" option skip only the explosion created when a crystal is
 * destroyed.
 *
 * <p>This intentionally does not overwrite {@code hurtServer}: the vanilla method still performs
 * all of its own invulnerability checks, removes the crystal, updates the dragon fight and decides
 * when a crystal should explode. Only the final explosion call is gated on the config option, so
 * natural and player-placed crystals behave exactly like vanilla otherwise.
 */
@Mixin(EndCrystal.class)
public class EndCrystalDamageMixin {

    @Redirect(
            method = "hurtServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;)V"
            )
    )
    private void lifesteal$skipExplosionWhenDisabled(
            ServerLevel level,
            Entity source,
            DamageSource damageSource,
            ExplosionDamageCalculator calculator,
            double x,
            double y,
            double z,
            float radius,
            boolean fire,
            ExplosionInteraction interaction
    ) {
        if (!LifestealConfig.endCrystalDamageDisabled) {
            level.explode(source, damageSource, calculator, x, y, z, radius, fire, interaction);
        }
    }
}
