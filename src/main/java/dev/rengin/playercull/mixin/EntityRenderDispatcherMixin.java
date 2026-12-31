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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    private static Object playercull$cachedLevel;
    private static long playercull$cachedGameTime = Long.MIN_VALUE;
    private static long playercull$cachedX;
    private static long playercull$cachedY;
    private static long playercull$cachedZ;
    private static int playercull$cachedConfigHash;
    private static Set<Player> playercull$visiblePlayers = Set.of();
    private static Map<String, Integer> playercull$whitelist = Map.of();

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void playercull$limitPlayers(Entity entity, Frustum frustum,
            double cameraX, double cameraY, double cameraZ,
            CallbackInfoReturnable<Boolean> cir) {
        PlayerCullConfig config = PlayerCullConfig.get();
        if (!config.enabled || !(entity instanceof Player target)) return;

        Minecraft client = Minecraft.getInstance();
        if (target == client.player || client.level == null) return;

        int configHash = playercull$configHash(config);
        long gameTime = client.level.getGameTime();
        long x = Double.doubleToLongBits(cameraX);
        long y = Double.doubleToLongBits(cameraY);
        long z = Double.doubleToLongBits(cameraZ);

        if (playercull$cachedLevel != client.level
                || playercull$cachedGameTime != gameTime
                || playercull$cachedX != x || playercull$cachedY != y || playercull$cachedZ != z
                || playercull$cachedConfigHash != configHash) {
            playercull$rebuildCache(client, config, cameraX, cameraY, cameraZ,
                    gameTime, x, y, z, configHash);
        }

        Integer whitelistDistance = playercull$whitelist.get(target.getName().getString().toLowerCase(Locale.ROOT));
        if (whitelistDistance != null) {
            double distanceSquared = target.distanceToSqr(cameraX, cameraY, cameraZ);
            cir.setReturnValue(whitelistDistance == 0
                    || distanceSquared <= (double) whitelistDistance * whitelistDistance);
            return;
        }

        if (!playercull$visiblePlayers.contains(target)) {
            cir.setReturnValue(false);
        }
    }

    private static void playercull$rebuildCache(Minecraft client, PlayerCullConfig config,
            double cameraX, double cameraY, double cameraZ, long gameTime,
            long x, long y, long z, int configHash) {
        Map<String, Integer> whitelist = new HashMap<>();
        for (PlayerCullConfig.WhitelistEntry entry : config.whitelist) {
            whitelist.put(entry.name.toLowerCase(Locale.ROOT), entry.maxDistance);
        }

        List<Player> candidates = new ArrayList<>();
        double maxDistanceSquared = config.renderDistance * config.renderDistance;
        for (Player player : client.level.players()) {
            if (player == client.player || whitelist.containsKey(
                    player.getName().getString().toLowerCase(Locale.ROOT))) continue;
            if (player.distanceToSqr(cameraX, cameraY, cameraZ) <= maxDistanceSquared) {
                candidates.add(player);
            }
        }
        candidates.sort(Comparator.comparingDouble(
                player -> player.distanceToSqr(cameraX, cameraY, cameraZ)));

        Set<Player> visible = new HashSet<>();
        Map<Integer, Integer> bandCounts = new HashMap<>();
        for (Player player : candidates) {
            // The global limit applies to players that actually remain visible,
            // not merely to the first N candidates before per-band limits.
            if (visible.size() >= config.maxVisiblePlayers) break;

            if (!config.presetsEnabled) {
                visible.add(player);
                continue;
            }

            int band = config.bandFor(Math.sqrt(player.distanceToSqr(cameraX, cameraY, cameraZ)));
            if (band < 0) {
                visible.add(player);
                continue;
            }
            int count = bandCounts.getOrDefault(band, 0) + 1;
            bandCounts.put(band, count);
            if (count <= config.presets.get(band).maxPlayers) visible.add(player);
        }

        playercull$cachedLevel = client.level;
        playercull$cachedGameTime = gameTime;
        playercull$cachedX = x;
        playercull$cachedY = y;
        playercull$cachedZ = z;
        playercull$cachedConfigHash = configHash;
        playercull$visiblePlayers = visible;
        playercull$whitelist = whitelist;
    }

    private static int playercull$configHash(PlayerCullConfig config) {
        int hash = 17;
        hash = 31 * hash + Boolean.hashCode(config.enabled);
        hash = 31 * hash + Double.hashCode(config.renderDistance);
        hash = 31 * hash + config.maxVisiblePlayers;
        hash = 31 * hash + Boolean.hashCode(config.presetsEnabled);
        hash = 31 * hash + config.presets.size();
        for (PlayerCullConfig.DistancePreset preset : config.presets) {
            hash = 31 * hash + preset.distance;
            hash = 31 * hash + preset.maxPlayers;
        }
        hash = 31 * hash + config.whitelist.size();
        for (PlayerCullConfig.WhitelistEntry entry : config.whitelist) {
            hash = 31 * hash + entry.name.toLowerCase(Locale.ROOT).hashCode();
            hash = 31 * hash + entry.maxDistance;
        }
        return hash;
    }
}