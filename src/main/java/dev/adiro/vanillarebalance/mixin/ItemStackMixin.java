package dev.adiro.vanillarebalance.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "isValidRepairItem", at = @At("HEAD"), cancellable = true)
    public void fixElytraWithNetherite(ItemStack repairItem, CallbackInfoReturnable<Boolean> cir) {
        Item itemToRepair = ((ItemStack)((Object)this)).getItem();

        if (itemToRepair != Items.ELYTRA) return;

        if (repairItem.getItem() == Items.NETHERITE_SCRAP){
            cir.setReturnValue(true);
            cir.cancel();
        } else if (repairItem.getItem() == Items.PHANTOM_MEMBRANE){
           cir.setReturnValue(false);
           cir.cancel();
        }
    }
}
