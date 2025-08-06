package com.zhengzhengyiyi.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.SnifferEntity;
import net.minecraft.entity.passive.SnifferEntity.State;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Mixin(SnifferEntity.class)
public abstract class SnifferEntityMixin extends Entity {

    public SnifferEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    @SuppressWarnings("unsed")
    private void initialize(EntityType<? extends SnifferEntity> entityType, World world, CallbackInfo ci) {
        ((LivingEntity) (Object) this).setHealth(17.0F);
    }

    @Inject(method = "interactMob", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings("unsed")
    private void makeRideable(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        ItemStack stack = player.getStackInHand(hand);
        if (!this.hasPassengers()) {
            player.startRiding(this);
            this.dataTracker.startTracking(DataTracker.registerData(SnifferEntity.class, TrackedDataHandlerRegistry.SNIFFER_STATE), State.IDLING);
            cir.setReturnValue(ActionResult.SUCCESS);
        }

        if (stack.getItem() == Items.CARROT) {
            ((LivingEntity) (Object) this).heal(2.0F);
            stack.useOnEntity(player, (LivingEntity) (Object) this, hand);
            cir.setReturnValue(ActionResult.SUCCESS);
            cir.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    @SuppressWarnings("unsed")
    private void controlMovement(CallbackInfo ci) {
        if (this.hasPassengers() && this.getFirstPassenger() instanceof PlayerEntity player) {
            float forward = player.forwardSpeed;
            float sideways = player.sidewaysSpeed;

            this.setYaw(player.getYaw());
            ((SnifferEntity) (Object) this).setHeadYaw(player.getYaw());

            double speed = 0.5;
            double dx = -MathHelper.sin(this.getYaw() * (float) Math.PI / 180F) * forward * speed;
            double dz = MathHelper.cos(this.getYaw() * (float) Math.PI / 180F) * forward * speed;

            double dxSideways = MathHelper.cos(this.getYaw() * (float) Math.PI / 180F) * sideways * speed;
            double dzSideways = MathHelper.sin(this.getYaw() * (float) Math.PI / 180F) * sideways * speed;

            dx += dxSideways;
            dz += dzSideways;

            this.setVelocity(dx, this.getVelocity().y, dz);
            this.velocityDirty = true;

            if (MinecraftClient.getInstance().options.jumpKey.isPressed() && this.isOnGround()) {
                this.setVelocity(this.getVelocity().x, 0.42, this.getVelocity().z);
            }
        }
    }
}
