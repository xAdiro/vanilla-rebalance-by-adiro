package dev.adiro.vanillarebalance;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MakeCamelsMilkableModInitializer implements ModInitializer {
	public static final String MOD_ID = "vanilla-rebalance";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Vanilla rebalance by Adiro loading!");
        makeCamelsMilkable();
	}

    private void makeCamelsMilkable(){
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!(entity instanceof Camel)) return InteractionResult.PASS;
            //if (hitResult != null) return InteractionResult.FAIL; // idk if this still applies // second action read as attack probably?

            ItemStack heldItem = player.getMainHandItem();
            if (!heldItem.is(Items.BUCKET)) {
                return InteractionResult.PASS;
            }

            if (!player.isCreative()) {
                heldItem.shrink(1);
            }

            ItemStack milkBucket = new ItemStack(Items.MILK_BUCKET);
            if (!player.getInventory().add(milkBucket)) {
                    player.drop(milkBucket, false, Prediction.SERVER_ONLY);
            }

            world.playSound(
                    null,
                    entity.blockPosition(),
                    SoundEvents.COW_MILK,
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f
            );
            return InteractionResult.SUCCESS_SERVER;
        });
    }
}