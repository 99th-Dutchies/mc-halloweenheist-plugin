package nl._99th_dutchies.halloween_heist.util;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import nl._99th_dutchies.halloween_heist.team.Team;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class WinnerAnnouncer implements Runnable {
    private final HalloweenHeistPlugin plugin;

    public WinnerAnnouncer(HalloweenHeistPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        LocalDateTime end = this.plugin.getGameEnd();
        LocalDateTime time = LocalDateTime.now(ZoneId.of(this.plugin.config.getString("timezone", "UTC")));
        boolean forceEnd = this.plugin.heistState.getBoolean("forceEnd", true);

        if(!this.plugin.heistState.getBoolean("announced", false) && ((time.isEqual(end) || time.isAfter(end)) || forceEnd)) {
            OfflinePlayer winner = this.plugin.season.determineWinner(this.plugin.heistObjectLocation.getLastPlayerOffline());
            if (forceEnd) {
                Team lastTeam = this.plugin.teamManager.getLastTeam();
                winner = lastTeam != null && lastTeam.size() > 0
                        ? Bukkit.getOfflinePlayer(lastTeam.getMemberIds().get(0))
                        : null;
            }
            this.plugin.season.sendWinnerMessage(winner);

            for(Player p : this.plugin.getServer().getOnlinePlayers()) {
                p.playSound(p.getLocation(), "heist.heists_are_dumb", 1, 1);
                p.setGameMode(GameMode.CREATIVE);
            }

            this.plugin.heistState.set("announced", true);
        }
    }
}
