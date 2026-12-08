package io.github.cufufy.everglowmc;

import java.util.HashSet;
import java.util.Set;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class EverglowMC extends JavaPlugin implements Listener {
    private static final FireworkEffect WELCOME_EFFECT = FireworkEffect.builder()
            .with(FireworkEffect.Type.BALL_LARGE)
            .withColor(Color.fromRGB(255, 182, 218), Color.fromRGB(203, 183, 255),
                    Color.fromRGB(170, 238, 255), Color.WHITE)
            .withFade(Color.WHITE)
            .trail(true)
            .flicker(true)
            .build();

    private final Set<Firework> activeRockets = new HashSet<>();
    private NamespacedKey welcomeKey;

    @Override
    public void onEnable() {
        welcomeKey = new NamespacedKey(this, "welcome_firework");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        activeRockets.forEach(Firework::remove);
        activeRockets.clear();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onFirstJoin(PlayerJoinEvent event) {
        if (event.getPlayer().hasPlayedBefore()) {
            return;
        }

        // Check history during the join event; defer spawning until players are in-world.
        getServer().getScheduler().runTask(this, () -> {
            for (Player player : getServer().getOnlinePlayers()) {
                launchWelcomeRocket(player);
            }
        });
    }

    private void launchWelcomeRocket(Player player) {
        Location location = player.getLocation().add(0, 0.5, 0);
        Firework rocket = player.getWorld().spawn(location, Firework.class, firework -> {
            firework.getPersistentDataContainer().set(welcomeKey, PersistentDataType.BYTE, (byte) 1);
            firework.setPersistent(false);
            FireworkMeta meta = firework.getFireworkMeta();
            meta.clearEffects();
            meta.addEffect(WELCOME_EFFECT);
            meta.setPower(0);
            firework.setFireworkMeta(meta);
            firework.setTicksToDetonate(12);
        });

        activeRockets.add(rocket);
        // Bound the lifetime even if another plugin prevents the explosion.
        getServer().getScheduler().runTaskLater(this, () -> {
            rocket.remove();
            activeRockets.remove(rocket);
        }, 40L);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onWelcomeDamage(EntityDamageByEntityEvent event) {
        if (isWelcomeRocket(event.getDamager()) || isWelcomeRocket(event.getDamageSource().getDirectEntity())) {
            event.setCancelled(true);
        }
    }

    private boolean isWelcomeRocket(Entity entity) {
        return entity instanceof Firework rocket
                && rocket.getPersistentDataContainer().has(welcomeKey, PersistentDataType.BYTE);
    }
}
