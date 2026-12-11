package dev.adiro.vanillarebalance.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "processMobExperience", at = @At("HEAD"), cancellable = true)
    private static void disableEndermanXp(ServerLevel serverLevel, @Nullable Entity killer, Entity killed, int amount, CallbackInfoReturnable<Integer> cir) {
        if(killed instanceof Enderman && serverLevel.dimensionTypeRegistration().is(BuiltinDimensionTypes.END)){
            cir.setReturnValue(0);
            cir.cancel();
        }
    }
}
