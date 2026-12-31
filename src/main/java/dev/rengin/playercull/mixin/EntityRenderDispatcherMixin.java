package dev.rengin.playercull.mixin;

import dev.rengin.playercull.PlayerCullConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Comparator;
import java.util.List;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void playercull$limitPlayers(Entity entity, Frustum frustum,
            double cameraX, double cameraY, double cameraZ,
            CallbackInfoReturnable<Boolean> cir) {
        PlayerCullConfig config = PlayerCullConfig.get();
        if (!config.enabled || !(entity instanceof Player target)) return;

        Minecraft client = Minecraft.getInstance();
        if (target == client.player || client.level == null) return;
        double distanceSquared = target.distanceToSqr(cameraX, cameraY, cameraZ);

        for (PlayerCullConfig.WhitelistEntry entry : config.whitelist) {
            if (entry.name.equalsIgnoreCase(target.getName().getString())) {
                boolean allowed = entry.maxDistance == 0
                        || distanceSquared <= (double) entry.maxDistance * entry.maxDistance;
                cir.setReturnValue(allowed);
                return;
            }
        }

        if (distanceSquared > config.renderDistance * config.renderDistance) {
            cir.setReturnValue(false);
            return;
        }

        List<? extends Player> candidates = client.level.players().stream()
                .filter(player -> player != client.player)
                .filter(player -> config.whitelist.stream().noneMatch(entry ->
                        entry.name.equalsIgnoreCase(player.getName().getString())))
                .filter(player -> {
                    double d = player.distanceToSqr(cameraX, cameraY, cameraZ);
                    return d <= config.renderDistance * config.renderDistance;
                })
                .sorted(Comparator.comparingDouble(player -> player.distanceToSqr(cameraX, cameraY, cameraZ)))
                .toList();

        int targetBand = config.presetsEnabled ? config.bandFor(Math.sqrt(distanceSquared)) : -1;
        int bandCount = 0;
        int totalCount = 0;
        boolean visible = false;
        for (Player player : candidates) {
            totalCount++;
            int band = config.presetsEnabled
                    ? config.bandFor(Math.sqrt(player.distanceToSqr(cameraX, cameraY, cameraZ))) : -1;
            if (targetBand >= 0 && band == targetBand) bandCount++;
            if (player == target) {
                visible = totalCount <= config.maxVisiblePlayers
                        && (!config.presetsEnabled || targetBand < 0
                            || bandCount <= config.presets.get(targetBand).maxPlayers);
                break;
            }
        }
        if (!visible) cir.setReturnValue(false);
    }
}