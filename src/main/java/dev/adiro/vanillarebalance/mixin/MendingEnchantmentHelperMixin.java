package dev.adiro.vanillarebalance.mixin;

import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagGroupLoader;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(EnchantmentHelper.class)
public abstract  class MendingEnchantmentHelperMixin {

    private static final Logger log = LoggerFactory.getLogger(MendingEnchantmentHelperMixin.class);

    @Inject(method = "canHaveEnchantments", at = @At("HEAD"), cancellable = true)
    private static void blockMending(ItemStack stack, CallbackInfoReturnable<Boolean> cir){
//        if (stack.getItem() == Items.ELYTRA){
//            cir.setReturnValue(false);
//            cir.cancel();
//        }
    }

//    @Inject(method = "getEnchantments", at = @At("RETURN"), cancellable = true)
//    private static void blockMending3(ItemStack stack, CallbackInfoReturnable<ItemEnchantmentsComponent> cir){
//        if (stack.getItem() == Items.ELYTRA) {
//            var enchantsRegistry = DynamicRegistries
//                    .getDynamicRegistries()
//                    .stream()
//                    .filter( reg -> reg.key() == RegistryKeys.ENCHANTMENT)
//                    .findFirst()
//                    .get();
//
//            RegistryEntry<Enchantment> unbreaking = (enchantsRegistry).get(Enchantments.UNBREAKING);
//            var elytraEnchantments = new ItemEnchantmentsComponent.Builder(ItemEnchantmentsComponent.DEFAULT);
//            elytraEnchantments.add(unbreaking,1);
//            elytraEnchantments.add(unbreaking,2);
//            elytraEnchantments.add(unbreaking,3);
//            var shearsEnchant = EnchantmentHelper.getEnchantments(new ItemStack(Items.STONE_SWORD));
//            var newElytraEnchantsBuilder = new ItemEnchantmentsComponent.Builder(ItemEnchantmentsComponent.DEFAULT);
//            var unbreakingEnchantment = elytraEnchants.stream()
//                .filter(reg -> reg.getKey().isPresent() && reg.getKey().get() == Enchantments.UNBREAKING)
//                .findFirst()
//                .get();
//            System.out.println(shearsEnchant.isEmpty());

//           newElytraEnchantsBuilder.add(unbreakingEnchantment,1);
//           newElytraEnchantsBuilder.add(unbreakingEnchantment,2);
//           newElytraEnchantsBuilder.add(unbreakingEnchantment,2);
//
//
//            cir.setReturnValue(ItemEnchantmentsComponent.DEFAULT);
//            cir.cancel();

//        }
//    }
}
