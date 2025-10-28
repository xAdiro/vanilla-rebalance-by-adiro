package dev.adiro.vanillarebalance.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mixin(FurnaceMinecartEntity.class)
public abstract class FurnaceMinecartMixin {
    @Unique
    private final static List<Item> allowedFuel = new ArrayList<Item>(Arrays.asList(
            Items.COAL,
            Items.CHARCOAL,
            Items.ACACIA_LOG,
            Items.OAK_LOG,
            Items.SPRUCE_LOG,
            Items.JUNGLE_LOG,
            Items.BIRCH_LOG,
            Items.DARK_OAK_LOG,
            Items.PALE_OAK_LOG,
            Items.CRIMSON_STEM,
            Items.WARPED_STEM
    ));


    @Shadow
    private int fuel;

    @Inject(method = "getMaxSpeed", at = @At("TAIL"), cancellable = true)
    private void modifySpeed(ServerWorld world, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(cir.getReturnValue() * 3);
        cir.cancel();
    }

    @Inject(method = "interact" ,at = @At("HEAD"), cancellable = true)
    public void interact(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        FurnaceMinecartEntity self = (FurnaceMinecartEntity) (Object) this;

        ItemStack itemStack = player.getStackInHand(hand);
        if (allowedFuel.contains(itemStack.getItem()) && this.fuel + 16000 <= 32000) {
            itemStack.decrementUnlessCreative(1, player);
            this.fuel += 16000;
        }

        if (this.fuel > 0) {
            self.pushVec = self.getEntityPos().subtract(player.getEntityPos()).getHorizontal();
        }

        cir.setReturnValue(ActionResult.SUCCESS);
    }
}
