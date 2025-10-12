package dev.adiro.vanillarebalance.mixin;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.dimension.DimensionTypes;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "getMobExperience", at = @At("HEAD"), cancellable = true)
    private static void disableEndermanXp(ServerWorld world, @Nullable Entity attacker, Entity mob, int baseMobExperience, CallbackInfoReturnable<Integer> cir) {
        if(mob instanceof EndermanEntity && world.getDimensionEntry().matchesKey(DimensionTypes.THE_END)){
            cir.setReturnValue(0);
            cir.cancel();
        }
    }
}
