package dev.adiro.vanillarebalance.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.PotionItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PotionItem.class)
public abstract class PotionItemMixin {
    @Unique
    private final static int stackSize = 16;

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, name = "properties")
    private static Item.Properties modifyStackSize(Item.Properties properties) {
        return properties.stacksTo(stackSize);
    }
}