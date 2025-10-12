package dev.adiro.vanillarebalance.mixin;


import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.*;
import net.minecraft.screen.slot.ForgingSlotsManager;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreenHandler.class)
public abstract class MendingAnvilHandlerMixin extends ForgingScreenHandler {
    public MendingAnvilHandlerMixin(@Nullable ScreenHandlerType<?> type, int syncId, PlayerInventory playerInventory, ScreenHandlerContext context, ForgingSlotsManager forgingSlotsManager) {
        super(type, syncId, playerInventory, context, forgingSlotsManager);
    }
    @Final
    @Shadow
    private Property levelCost;

    @Inject(method="updateResult", at = @At("HEAD"), cancellable = true)
    private void blockMending(CallbackInfo ci){
        ItemStack item1 = this.input.getStack(0);
        ItemStack item2 = this.input.getStack(1);

        boolean mendingOnItem2 = EnchantmentHelper.getEnchantments(item2).getEnchantments()
            .stream()
            .anyMatch(enchantmentRegistryEntry ->
                enchantmentRegistryEntry.getKey().isPresent()
                && enchantmentRegistryEntry.getKey().get() == Enchantments.MENDING);

        if (item1.getItem() == Items.ELYTRA && mendingOnItem2){
            this.output.setStack(0, ItemStack.EMPTY);
            this.levelCost.set(0);
            ci.cancel();
        }
    }
}
