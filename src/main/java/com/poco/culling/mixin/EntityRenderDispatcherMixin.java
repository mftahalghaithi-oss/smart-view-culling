package com.poco.culling.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void onShouldRender(E entity, Frustum frustum, double x, double y, double z, float partialTick, CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || entity == client.player) {
            return;
        }

        double distanceSq = entity.distanceToSqr(client.player);
        if (distanceSq < 16.0) {
            return;
        }

        Vec3 lookVec = client.player.getViewVector(1.0F).normalize();
        Vec3 toEntityVec = entity.position().subtract(client.player.position()).normalize();

        double dot = lookVec.dot(toEntityVec);
        if (dot < -0.2) {
            cir.setReturnValue(false);
        }
    }
}
