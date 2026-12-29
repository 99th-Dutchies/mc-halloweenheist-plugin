package nl._99th_dutchies.halloween_heist.util;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import nl._99th_dutchies.halloween_heist.team.Team;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

/*
 * Handcuffs team partners to each other: in teams of exactly 2, partners that are further apart than
 * handcuffs.maxDistance are pulled back towards each other, with a line of particles between them.
 */
public class HandcuffManager {
    private static final double MAX_PULL = 1.0;
    private static final double BASE_PULL = 0.3;
    private static final double PULL_PER_BLOCK = 0.1;

    private final HalloweenHeistPlugin plugin;

    public HandcuffManager(HalloweenHeistPlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 0L, 5L);
    }

    private void tick() {
        if (!this.plugin.config.getBoolean("teams.enabled")) {
            return;
        }
        double maxDistance = this.plugin.config.getDouble("handcuffs.maxDistance", 5);

        for (Team team : this.plugin.teamManager.getTeams()) {
            List<Player> players = team.getPlayers();
            if (team.size() != 2 || players.size() != 2) {
                continue;
            }

            Player a = players.get(0);
            Player b = players.get(1);
            if (!isCuffable(a) || !isCuffable(b) || !a.getWorld().equals(b.getWorld())) {
                continue;
            }

            this.drawCuffs(a.getLocation(), b.getLocation());

            Vector pull = pullVector(a.getLocation().toVector(), b.getLocation().toVector(), maxDistance);
            if (pull.lengthSquared() > 0) {
                applyPull(a, pull);
                applyPull(b, pull.clone().multiply(-1));
            }
        }
    }

    private static boolean isCuffable(Player player) {
        return !player.isDead() && (player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE);
    }

    private static void applyPull(Player player, Vector pull) {
        Vector velocity = player.getVelocity();
        player.setVelocity(new Vector(pull.getX(), velocity.getY(), pull.getZ()));
    }

    private void drawCuffs(Location from, Location to) {
        Vector start = from.toVector().add(new Vector(0, 1, 0));
        Vector line = to.toVector().add(new Vector(0, 1, 0)).subtract(start);
        double length = line.length();
        if (length == 0) {
            return;
        }
        line.normalize().multiply(0.5);
        for (double d = 0; d < length; d += 0.5) {
            from.getWorld().spawnParticle(Particle.CRIT, start.getX(), start.getY(), start.getZ(), 1, 0, 0, 0, 0);
            start.add(line);
        }
    }

    /**
     * Horizontal velocity that pulls the player at {@code from} towards {@code to}; zero within maxDistance.
     * The pull gets stronger the further they are apart, up to MAX_PULL.
     */
    static Vector pullVector(Vector from, Vector to, double maxDistance) {
        Vector direction = to.clone().subtract(from).setY(0);
        double distance = direction.length();
        if (distance <= maxDistance) {
            return new Vector(0, 0, 0);
        }
        double strength = Math.min(BASE_PULL + PULL_PER_BLOCK * (distance - maxDistance), MAX_PULL);
        return direction.normalize().multiply(strength);
    }
}
