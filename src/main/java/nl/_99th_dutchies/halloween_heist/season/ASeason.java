package nl._99th_dutchies.halloween_heist.season;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.*;
import nl._99th_dutchies.halloween_heist.team.Team;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.text.MessageFormat;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public abstract class ASeason {
    protected final HalloweenHeistPlugin plugin;

    public ASeason(HalloweenHeistPlugin plugin) {
        this.plugin = plugin;
    }

    public Material getHeistObjectSpawncontainer() {
        return null;
    }

    public EntityType getHeistObjectSpawnentity() {
        return null;
    }

    public abstract Material getHeistObjectMaterial();
    public abstract String getHeistObjectName();

    public abstract void spawnHeistObject(boolean isRespawn);

    /** Decides the winner at the end of the game from the last holder of the Heist Object; null means no winner. */
    public OfflinePlayer determineWinner(OfflinePlayer lastHolder) {
        return lastHolder;
    }

    /** Called once when the plugin's timed tasks start; a season can schedule its own tasks here. */
    public void start() {
    }

    /** Lets a season handle /location itself; return true to skip the normal approximate location. */
    public boolean handleLocationCommand(Player player) {
        return false;
    }

    /** Winner announcement text for one winner or a team (plural). */
    protected String formatWinnerText(String names, boolean plural) {
        return plural ? names + " are amazing players / geniuses." : names + " is an amazing player / genius.";
    }

    /** Title shown to everyone when the winner is announced. */
    protected String getWinnerTitle() {
        return MessageFormat.format("{0}Happy Halloween!", ChatColor.GOLD);
    }

    public void sendWinnerMessage(OfflinePlayer winner) {
        this.sendPlayerWinnerMessage(winner);
    }

    /** Announces a single winner, or "no winner" when null. */
    protected final void sendPlayerWinnerMessage(OfflinePlayer winner) {
        if(winner == null) {
            for(Player p : this.plugin.getServer().getOnlinePlayers()) {
                p.sendTitle(
                        this.getWinnerTitle(),
                        MessageFormat.format("{0}Technically, there was no winner.", ChatColor.GRAY),
                        10,
                        100,
                        20);
            }

            Bukkit.broadcastMessage(MessageFormat.format("{0}So, since nobody properly obtained the " + this.getHeistObjectName() + "{0}, no one really won the heist this year.", ChatColor.BLUE));
        } else {
            Player onlineWinner = winner.getPlayer();
            String winnerName = onlineWinner != null ? onlineWinner.getDisplayName() : winner.getName();
            for(Player p : this.plugin.getServer().getOnlinePlayers()) {
                p.sendTitle(
                        this.getWinnerTitle(),
                        MessageFormat.format("{0}{1}{2}", ChatColor.BLUE, ChatColor.BOLD, this.formatWinnerText(winnerName, false)),
                        10,
                        100,
                        20);
            }

            Bukkit.broadcastMessage(MessageFormat.format("{0}{1}ATTENTION, EVERYONE!", ChatColor.BLUE, ChatColor.BOLD));
            Bukkit.broadcastMessage(MessageFormat.format("{0}{1}{2}", ChatColor.BLUE, ChatColor.BOLD, this.formatWinnerText(winnerName, false)));
        }
    }

    /** Announces the winner's whole team, or falls back to the single-player message. */
    protected void sendTeamWinnerMessage(OfflinePlayer winner) {
        Team winningTeam = winner != null ? this.plugin.teamManager.getTeamForPlayer(winner) : null;

        if (winningTeam == null) {
            this.sendPlayerWinnerMessage(winner);
            return;
        }

        List<String> names = winningTeam.getMemberNames();
        StringBuilder winners = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i == 0) {
                winners.append(names.get(i));
            } else if (i == names.size() - 1) {
                winners.append(" and ").append(names.get(i));
            } else {
                winners.append(", ").append(names.get(i));
            }
        }

        for(Player p : this.plugin.getServer().getOnlinePlayers()) {
            p.sendTitle(
                    this.getWinnerTitle(),
                    MessageFormat.format("{0}{1}{2}", ChatColor.BLUE, ChatColor.BOLD, this.formatWinnerText(winners.toString(), true)),
                    10,
                    100,
                    20);
        }

        Bukkit.broadcastMessage(MessageFormat.format("{0}{1}ATTENTION, EVERYONE!", ChatColor.BLUE, ChatColor.BOLD));
        Bukkit.broadcastMessage(MessageFormat.format("{0}{1}{2}", ChatColor.BLUE, ChatColor.BOLD, this.formatWinnerText(winners.toString(), true)));
    }

    /** Creates the Heist Object item: tagged as Heist Object and named. */
    protected ItemStack createHeistItem(Material material, String name) {
        ItemStack itemStack = new ItemStack(material, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "isHeistObject"),
                PersistentDataType.INTEGER,
                1
        );
        itemMeta.setDisplayName(name);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    /** Places the spawn container at the location, puts the item in its centre slot and registers it. */
    protected void spawnInContainer(Location location, String customName, ItemStack itemStack) {
        Block dropBlock = location.getBlock();
        dropBlock.setType(this.getHeistObjectSpawncontainer());
        Chest dropChest = (Chest) dropBlock.getState();
        if (customName != null) {
            dropChest.setCustomName(customName);
        }
        dropChest.getBlockInventory().setItem(13, itemStack);

        this.heistObjectSpawned(dropChest.getBlockInventory().getHolder(), location);
    }

    /** The configured startLocation on first spawn (when enabled), otherwise a random location. */
    protected Location getStartLocation(boolean isRespawn) {
        return this.getStartLocation(isRespawn, this::generateLocation);
    }

    /** The configured startLocation on first spawn (when enabled), otherwise the fallback. */
    protected Location getStartLocation(boolean isRespawn, Supplier<Location> fallback) {
        if (!isRespawn && this.plugin.config.getBoolean("startLocation.enabled")) {
            return new Location(this.plugin.mainWorld,
                    this.plugin.config.getInt("startLocation.x"),
                    this.plugin.config.getInt("startLocation.y"),
                    this.plugin.config.getInt("startLocation.z"));
        }
        return fallback.get();
    }

    protected Location generateLocation() {
        return this.generateLocation(true, true);
    }

    protected Location generateLocation(boolean allowUnderground, boolean allowInWater) {
        int itemOffset = this.plugin.config.getInt("itemOffset");
        int worldDimensions = this.plugin.config.getInt("worldDimensions");
        // Stay inside the (possibly shrunken) world border, with a small margin
        int borderHalf = this.plugin.heistState.getInt("worldBorder.size") / 2 - 5;
        if (borderHalf > 0) {
            worldDimensions = Math.min(worldDimensions, borderHalf);
        }
        worldDimensions = Math.max(worldDimensions, itemOffset + 1);

        World world = this.plugin.mainWorld;
        int dropX;
        int dropY;
        int dropZ;
        Block block;

        do {
            Random rand = new Random();

            dropX = (rand.nextInt(worldDimensions - itemOffset) + itemOffset) * (rand.nextBoolean() ? 1 : -1);
            dropZ = (rand.nextInt(worldDimensions - itemOffset) + itemOffset) * (rand.nextBoolean() ? 1 : -1);

            dropY = world.getHighestBlockYAt(dropX, dropZ);
            if (allowUnderground && dropY > 5) {
                dropY = rand.nextInt(dropY - 4) + 5;
            } else {
                dropY += 1; // To prevent spawning in top layer
            }

            block = world.getBlockAt(dropX, dropY -1, dropZ);

            System.out.println("Block at [" + dropX + "," + (dropY-1) + "," + dropZ + "] is " + block.getType().name() + " and is " + (block.isLiquid() ? "" : "not ") + "liquid");
        } while(!allowInWater && block.isLiquid());

        return new Location(world, dropX, dropY, dropZ);
    }

    protected void heistObjectSpawned(InventoryHolder i, Location l) {
        this.plugin.heistObjectLocation.resetPlayer();
        this.plugin.heistObjectLocation.updateInventoryHolder(i);

        this.plugin.heistState.set("itemLoaded", true);
        System.out.println("Dropped " + this.getHeistObjectName() + " at [" + l.getX() + "," + l.getY() + "," + l.getZ() + "]");
    }

    /** Items the plugin protects (no despawn, damage, placing; dropped on quit). Defaults to the Heist Object. */
    public boolean isProtectedItem(ItemStack itemStack) {
        return this.isHeistObject(itemStack);
    }

    public boolean isHeistObject(ItemStack itemStack) {
        return itemStack.getType().equals(this.getHeistObjectMaterial()) && this.hasHeistTag(itemStack);
    }

    /** Whether the item carries the isHeistObject tag, whatever its material. */
    protected boolean hasHeistTag(ItemStack itemStack) {
        if (itemStack.getItemMeta() == null) {
            return false;
        }
        if (!itemStack.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(plugin, "isHeistObject"), PersistentDataType.INTEGER)) {
            return false;
        }
        if (itemStack.getItemMeta().getPersistentDataContainer().getOrDefault(new NamespacedKey(plugin, "isHeistObject"), PersistentDataType.INTEGER, 0) != 1) {
           return false;
        }

        return true;
    }
}
