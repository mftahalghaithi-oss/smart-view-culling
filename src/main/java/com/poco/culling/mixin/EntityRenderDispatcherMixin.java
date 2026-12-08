package com.poco.culling.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void onShouldRender(E entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || entity == client.player) {
            return;
        }

        double distanceSq = entity.squaredDistanceTo(client.player);
        if (distanceSq < 16.0) {
            return;
        }

        Vec3d lookVec = client.player.getRotationVec(1.0F).normalize();
        Vec3d toEntityVec = entity.getPos().subtract(client.player.getPos()).normalize();

        double dot = lookVec.dotProduct(toEntityVec);
        if (dot < -0.2) {
            cir.setReturnValue(false);
        }
    }
}
