package dev.adiro.vanillarebalance.mixin;

import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Mixin(MinecartFurnace.class)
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
    private void modifySpeed(ServerLevel level, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(cir.getReturnValue() * 3);
        cir.cancel();
    }

    @Inject(method = "interact" ,at = @At("HEAD"), cancellable = true)
    public void interact(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        MinecartFurnace self = (MinecartFurnace) (Object) this;

        ItemStack itemStack = player.getItemInHand(hand);
        if (allowedFuel.contains(itemStack.getItem()) && this.fuel + 16000 <= 32000) {
            itemStack.consume(1, player);
            this.fuel += 16000;
        }

        if (this.fuel > 0) {
            self.push = self.position().subtract(player.position()).horizontal();
        }

        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
