package dev.adiro.vanillarebalance.mixin;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "canRepairWith", at = @At("HEAD"), cancellable = true)
    public void fixElytraWithNetherite(ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
        Item itemToRepair = ((ItemStack)((Object)this)).getItem();

        if (itemToRepair != Items.ELYTRA) return;

        if (ingredient.getItem() == Items.NETHERITE_SCRAP){
            cir.setReturnValue(true);
            cir.cancel();
        } else if (ingredient.getItem() == Items.PHANTOM_MEMBRANE){
           cir.setReturnValue(false);
           cir.cancel();
        }
    }
}
