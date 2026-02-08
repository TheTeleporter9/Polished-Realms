package org.rblf.polishedRealms.util;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class effectPlayer {

    public void playSimpleEffects(Player player, PotionEffectType effect, int durationInSeconds, int amplifier) {
        PotionEffect potionEffect = new PotionEffect(effect, (durationInSeconds * 20), amplifier, false, false);
        player.addPotionEffect(potionEffect);
    }


}
