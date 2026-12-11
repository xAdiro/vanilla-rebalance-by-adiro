package dev.adiro.vanillarebalance.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ThrowablePotionItem;
import  net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ThrowablePotionItem.class)
public abstract class ThrowablePotionItemMixin {
    @Unique
    double throwCooldown = 0.5;

    @Unique
    private final static int ticksInSecond = 20;

    @Inject(method = "use", at = @At("RETURN"))
    private void addCooldown(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (level instanceof ServerLevel serverWorld) {
            // Get the ItemStack the player is holding
            ItemStack stack = player.getItemInHand(hand);

            // Apply cooldown on the specific ItemStack
            player.getCooldowns().addCooldown(stack, (int)(throwCooldown*ticksInSecond));
        }
    }
}