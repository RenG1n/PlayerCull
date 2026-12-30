package dev.rengin.playercull.mixin;

import dev.rengin.playercull.PlayerCullConfig;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void playercull$skipDistantPlayers(Entity entity, Frustum frustum,
            double cameraX, double cameraY, double cameraZ,
            CallbackInfoReturnable<Boolean> cir) {
        PlayerCullConfig config = PlayerCullConfig.get();
        if (!config.enabled || !(entity instanceof Player player)) return;

        // Measure from the actual render camera, not the local player's entity origin.
        // This keeps the configured distance consistent in first- and third-person view.
        double maxDistanceSquared = config.renderDistance * config.renderDistance;
        if (player.distanceToSqr(cameraX, cameraY, cameraZ) > maxDistanceSquared) {
            cir.setReturnValue(false);
        }
    }
}
