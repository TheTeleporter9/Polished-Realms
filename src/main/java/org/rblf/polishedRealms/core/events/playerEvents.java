package org.rblf.polishedRealms.core.events;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.GameMode;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffectType;
import org.rblf.polishedRealms.PolishedRealms;
import org.rblf.polishedRealms.util.PotionEffectPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID; // Using UUID is safer than Name for tracking


public class playerMovementEvents implements Listener {

    // Use UUIDs; names can technically change or be spoofed, UUIDs are constant
    private final Map<UUID, Long> fallStartTimes = new HashMap<>();

    PotionEffectPlayer peffPlayer = new PotionEffectPlayer();

    private final PolishedRealms plugin;

    public playerMovementEvents(PolishedRealms plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        double minTimeFallingSeconds = 700;

        if(player.getGameMode() == GameMode.CREATIVE) return;


        if (player.isOnGround()) {
            if (fallStartTimes.containsKey(player.getUniqueId())) {
                long fallDuration = System.currentTimeMillis() - fallStartTimes.get(player.getUniqueId());

                if (fallDuration > 700) {
                    peffPlayer.playSimpleEffects
                            (       player,
                                    PotionEffectType.NAUSEA,
                                    5,
                                    255
                            );

                    Particle.ANGRY_VILLAGER.builder()
                            .location(player.getLocation())
                            .offset(0.5, 0.03, 0.5)
                            .count(10)
                            .receivers(32, false)
                            .extra(0.001)
                            .spawn();

                    Particle.CLOUD.builder()
                            .location(player.getLocation())
                            .offset(0.5, 0.07, 0.5)
                            .count(35)
                            .receivers(32, false)
                            .extra(0.001)
                            .spawn();

                    Sound landSound1 = Sound.sound(
                            Key.key("entity.allay.item_thrown"),
                            Sound.Source.PLAYER,
                            1f,1f
                    );

                    Sound landSound2 = Sound.sound(
                            Key.key("entity.armadillo.land"),
                            Sound.Source.PLAYER,
                            3f,1f
                    );

                    Sound landSound3 = Sound.sound(
                            Key.key("entity.player.big_fall"),
                            Sound.Source.PLAYER,
                            1f,1f
                    );

                    player.playSound(landSound1);
                    player.playSound(landSound2);
                    player.playSound(landSound3);

                    plugin.getPlayerEffects().playScreenShake(player, 2);

                }

                fallStartTimes.remove(player.getUniqueId());
            }
            return;
        }


        // Check if player is actually moving DOWN (y coordinate is decreasing)
        if (event.getFrom().getY() > event.getTo().getY()) {
            // Only start tracking if not already tracking
            fallStartTimes.putIfAbsent(player.getUniqueId(), System.currentTimeMillis());
        }
        // If Y is increasing (jumping/ladder), remove them from fall tracking
        else if (event.getTo().getY() > event.getFrom().getY()) {
            fallStartTimes.remove(player.getUniqueId());
        }
    }
}