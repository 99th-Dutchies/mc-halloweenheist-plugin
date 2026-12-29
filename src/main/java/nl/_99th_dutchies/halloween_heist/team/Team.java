package nl._99th_dutchies.halloween_heist.team;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

public class Team {
    private final String name;
    // Member UUID -> surrendered. Keyed by UUID so offline members are kept.
    private final LinkedHashMap<UUID, Boolean> members = new LinkedHashMap<>();

    public Team(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void addPlayer(UUID playerId) {
        this.members.putIfAbsent(playerId, false);
    }

    public void removePlayer(UUID playerId) {
        this.members.remove(playerId);
    }

    public List<UUID> getMemberIds() {
        return new ArrayList<>(this.members.keySet());
    }

    /** Names of all members, online or not. */
    public List<String> getMemberNames() {
        List<String> names = new ArrayList<>();
        for (UUID id : this.members.keySet()) {
            Player online = Bukkit.getPlayer(id);
            if (online != null) {
                names.add(online.getDisplayName());
            } else {
                OfflinePlayer offline = Bukkit.getOfflinePlayer(id);
                names.add(offline.getName() != null ? offline.getName() : id.toString());
            }
        }
        return names;
    }

    /** Online members only. */
    public ArrayList<Player> getPlayers() {
        ArrayList<Player> players = new ArrayList<>();
        for (UUID id : this.members.keySet()) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) {
                players.add(player);
            }
        }
        return players;
    }

    public int size() {
        return this.members.size();
    }

    public boolean hasPlayer(OfflinePlayer player) {
        return this.members.containsKey(player.getUniqueId());
    }

    public void playerSurrendered(OfflinePlayer player, boolean surrendered) {
        this.members.replace(player.getUniqueId(), surrendered);
    }

    public boolean playerHasSurrendered(OfflinePlayer player) {
        return this.members.getOrDefault(player.getUniqueId(), false);
    }

    public int surrenderedCount() {
        int count = 0;
        for (boolean surrendered : this.members.values()) {
            if (surrendered) {
                count++;
            }
        }
        return count;
    }

    public boolean allPlayersSurrendered() {
        return !this.members.containsValue(false);
    }
}
