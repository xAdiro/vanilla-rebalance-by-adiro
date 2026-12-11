package dev.adiro.vanillarebalance.mixin;


import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class MendingAnvilHandlerMixin extends ItemCombinerMenu {
    public MendingAnvilHandlerMixin(@Nullable MenuType<?> type, int syncId, Inventory playerInventory, ContainerLevelAccess context, ItemCombinerMenuSlotDefinition forgingSlotsManager) {
        super(type, syncId, playerInventory, context, forgingSlotsManager);
    }
    @Final
    @Shadow
    private DataSlot cost;

    @Inject(method="createResult", at = @At("HEAD"), cancellable = true)
    private void blockMending(CallbackInfo ci){
        ItemStack item1 = this.inputSlots.getItem(0);
        ItemStack item2 = this.inputSlots.getItem(1);

        boolean mendingOnItem2 = EnchantmentHelper.getEnchantmentsForCrafting(item2).keySet()
            .stream()
            .anyMatch(enchantmentRegistryEntry ->
                enchantmentRegistryEntry.unwrapKey().isPresent()
                && enchantmentRegistryEntry.unwrapKey().get() == Enchantments.MENDING);

        if (item1.getItem() == Items.ELYTRA && mendingOnItem2){
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.cost.set(0);
            ci.cancel();
        }
    }
}
