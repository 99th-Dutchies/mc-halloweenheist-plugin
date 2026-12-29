package nl._99th_dutchies.halloween_heist.team;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

import static org.bukkit.Bukkit.getLogger;

public class TeamManager {
    private final HalloweenHeistPlugin plugin;
    private final File configFile;
    private ArrayList<Team> teams = new ArrayList<>();

    public TeamManager(HalloweenHeistPlugin plugin) {
        this.plugin = plugin;
        this.configFile = new File(plugin.getDataFolder(), "teams.yml");
    }

    public void load() {
        if(!this.configFile.exists()){
            this.configFile.getParentFile().mkdirs();
            plugin.saveResource("teams.yml", false);
        }

        YamlConfiguration config = new YamlConfiguration();
        try{
            config.load(this.configFile);
            this.loadFromConfig(config);
        }catch (IOException | InvalidConfigurationException e){
            e.printStackTrace();
        }
    }

    private void loadFromConfig(YamlConfiguration config) {
        System.out.println("Loading teams from config");

        ConfigurationSection cs = config.getConfigurationSection("teams");
        if (cs == null) {
            return;
        }

        this.teams = new ArrayList<>();
        for (String teamName : cs.getKeys(false)) {
            System.out.println("Loading team '" + teamName + "'");
            Team team = new Team(teamName);

            for (String playerUuid : cs.getStringList(teamName)) {
                try {
                    team.addPlayer(UUID.fromString(playerUuid));
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid player UUID '" + playerUuid + "' in team " + teamName);
                }
            }

            this.teams.add(team);
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        ConfigurationSection cs = config.createSection("teams");
        for (Team team : this.teams) {
            List<String> playerUuids = new ArrayList<>();
            for (UUID playerId : team.getMemberIds()) {
                playerUuids.add(playerId.toString());
            }
            cs.set(team.getName(), playerUuids);
        }

        try {
            config.save(this.configFile);
        } catch (IOException ex) {
            getLogger().log(Level.SEVERE, "Could not save teams to " + this.configFile, ex);
        }
    }

    public ArrayList<Team> getTeams() {
        return this.teams;
    }

    public Team getTeamByName(String name) {
        for (Team team : this.teams) {
            if (team.getName().equals(name)) {
                return team;
            }
        }

        return null;
    }

    public void createTeam(String name) {
        this.teams.add(new Team(name));

        this.save();
    }

    public void addPlayerToTeam(OfflinePlayer player, Team team) {
        if (team.hasPlayer(player)) {
            return;
        }

        for (Team otherTeam : this.teams) {
            otherTeam.removePlayer(player.getUniqueId());
        }
        team.addPlayer(player.getUniqueId());

        this.save();
    }

    public void removePlayerFromTeam(OfflinePlayer player, Team team) {
        team.removePlayer(player.getUniqueId());

        this.save();
    }

    public Team getTeamForPlayer(OfflinePlayer player) {
        for (Team team : this.teams) {
            if (team.hasPlayer(player)) {
                return team;
            }
        }

        return null;
    }

    public Team getLastTeam(){
        for (Team team : this.teams){
            if (!team.allPlayersSurrendered()){
                return team;
            }
        }

        return null;
    }
}
