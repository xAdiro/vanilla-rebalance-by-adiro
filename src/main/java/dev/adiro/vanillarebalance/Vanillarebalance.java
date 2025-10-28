package dev.adiro.vanillarebalance;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.passive.CamelEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Vanillarebalance implements ModInitializer {
	public static final String MOD_ID = "vanilla-rebalance";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Vanilla rebalance by Adiro loading!");
        makeCamelsMilkable();
	}

    private void makeCamelsMilkable(){
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!(entity instanceof CamelEntity)) return ActionResult.PASS;
            if (hitResult != null) return ActionResult.FAIL; // second action read as attack probably?

            ItemStack heldItem = player.getMainHandStack();
            if (!heldItem.isOf(Items.BUCKET)) {
                return ActionResult.PASS;
            }

            if (!player.isCreative()) {
                heldItem.decrement(1);
            }

            ItemStack milkBucket = new ItemStack(Items.MILK_BUCKET);
            if (!player.getInventory().insertStack(milkBucket)) {
                    player.dropItem(milkBucket, false);
            }

            world.playSound(
                    null,
                    entity.getBlockPos(),
                    SoundEvents.ENTITY_COW_MILK,
                    SoundCategory.PLAYERS,
                    1.0f,
                    1.0f
            );
            return ActionResult.SUCCESS_SERVER;
        });
    }
}