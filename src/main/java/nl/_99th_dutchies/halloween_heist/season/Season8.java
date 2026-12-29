package nl._99th_dutchies.halloween_heist.season;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.text.MessageFormat;
import java.time.temporal.ChronoUnit;

/*
 * The Medal of Valor is sealed in the Golden Vessel and sent through the tube system to a secret spot.
 * Until someone finds it, Terry gives an hourly hint instead of /location. Right-click the vessel to open it;
 * only an opened vessel (the Medal) wins.
 */
public class Season8 extends ASeason implements Listener {
    private static final Material VESSEL = Material.YELLOW_SHULKER_BOX;

    public Season8(HalloweenHeistPlugin plugin) {
        super(plugin);
    }

    @Override
    public Material getHeistObjectSpawncontainer() {
        return Material.TRAPPED_CHEST;
    }

    @Override
    public Material getHeistObjectMaterial() {
        return Material.TOTEM_OF_UNDYING;
    }

    @Override
    public String getHeistObjectName() {
        return MessageFormat.format("{0}{1}Medal of Valor{2}", ChatColor.GOLD, ChatColor.BOLD, ChatColor.RESET);
    }

    private String getVesselName() {
        return MessageFormat.format("{0}{1}Golden Vessel{2}", ChatColor.YELLOW, ChatColor.BOLD, ChatColor.RESET);
    }

    @Override
    public boolean isHeistObject(ItemStack itemStack) {
        // Both the sealed vessel and the Medal count; only one of them exists at a time
        return (itemStack.getType() == VESSEL || itemStack.getType() == this.getHeistObjectMaterial()) && this.hasHeistTag(itemStack);
    }

    @Override
    public void spawnHeistObject(boolean isRespawn) {
        ItemStack itemStack = this.isOpened()
                ? this.createHeistItem(this.getHeistObjectMaterial(), this.getHeistObjectName())
                : this.createHeistItem(VESSEL, this.getVesselName());

        if (isRespawn && !this.isFound()) {
            // New spot, so Terry's hints start over
            this.plugin.heistState.set("season8.hints", 0);
        }

        this.spawnInContainer(this.getStartLocation(isRespawn), "Tube Exit", itemStack);
    }

    @Override
    public void start() {
        Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 20L, 60 * 20L);
    }

    private void tick() {
        if (this.isFound()) {
            return;
        }
        if (this.plugin.heistObjectLocation.getLastPlayerOffline() != null) {
            this.plugin.heistState.set("season8.found", true);
            Bukkit.broadcastMessage(MessageFormat.format("{0}{1}The {2}{0}{1} has been found! /location works again.",
                    ChatColor.GOLD, ChatColor.BOLD, this.getVesselName()));
            return;
        }

        long hoursSinceStart = this.plugin.getGameStart().until(this.plugin.getLocalNow(), ChronoUnit.HOURS);
        if (this.plugin.getLocalNow().isBefore(this.plugin.getGameStart())) {
            return;
        }
        int due = (int) Math.min(HintGenerator.HINT_COUNT, hoursSinceStart + 1);
        int released = this.getReleasedHints();
        if (released >= due) {
            return;
        }

        String hint = this.hint(released + 1);
        if (hint == null) {
            return;
        }
        this.plugin.heistState.set("season8.hints", released + 1);
        Bukkit.broadcastMessage(MessageFormat.format("{0}{1}Terry''s hint #{2}: {3}{4}",
                ChatColor.LIGHT_PURPLE, ChatColor.BOLD, released + 1, ChatColor.RESET, hint));
    }

    @Override
    public boolean handleLocationCommand(Player player) {
        if (this.isFound()) {
            return false;
        }

        int released = this.getReleasedHints();
        if (released == 0) {
            player.sendMessage(ChatColor.LIGHT_PURPLE + "Terry hasn't given any hints yet.");
            return true;
        }
        player.sendMessage(MessageFormat.format("{0}{1}Terry''s hints about the tube:", ChatColor.LIGHT_PURPLE, ChatColor.BOLD));
        for (int level = 1; level <= released; level++) {
            String hint = this.hint(level);
            if (hint != null) {
                player.sendMessage(ChatColor.LIGHT_PURPLE + "#" + level + ": " + ChatColor.RESET + hint);
            }
        }
        return true;
    }

    private String hint(int level) {
        Location location = this.plugin.heistObjectLocation.getLocation();
        if (location == null || location.getWorld() == null) {
            return null;
        }
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        return HintGenerator.hint(level, x, y, z,
                location.getWorld().getHighestBlockYAt(x, z),
                location.getBlock().getBiome().name());
    }

    @EventHandler
    public void onOpenVessel(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND
                || (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)) {
            return;
        }
        ItemStack inHand = event.getPlayer().getInventory().getItemInMainHand();
        if (inHand.getType() != VESSEL || !this.isHeistObject(inHand)) {
            return;
        }

        event.setCancelled(true);
        event.getPlayer().getInventory().setItemInMainHand(this.createHeistItem(this.getHeistObjectMaterial(), this.getHeistObjectName()));
        this.plugin.heistState.set("season8.opened", true);

        Bukkit.broadcastMessage(MessageFormat.format("{0}{1}{2} opened the {3}{0}{1} and has the {4}{0}{1}!",
                ChatColor.GOLD, ChatColor.BOLD, event.getPlayer().getDisplayName(), this.getVesselName(), this.getHeistObjectName()));
    }

    @Override
    public OfflinePlayer determineWinner(OfflinePlayer lastHolder) {
        return this.isOpened() ? lastHolder : null;
    }

    @Override
    public void sendWinnerMessage(OfflinePlayer winner) {
        if (winner == null && !this.isOpened()) {
            Bukkit.broadcastMessage(MessageFormat.format("{0}Nobody opened the {1}{0} in time.", ChatColor.BLUE, this.getVesselName()));
        }
        this.sendTeamWinnerMessage(winner);
    }

    @Override
    protected String formatWinnerText(String names, boolean plural) {
        return plural ? names + " are the Grand Champions!" : names + " is the Grand Champion!";
    }

    private boolean isOpened() {
        return this.plugin.heistState.getBoolean("season8.opened", false);
    }

    private boolean isFound() {
        return this.plugin.heistState.getBoolean("season8.found", false);
    }

    private int getReleasedHints() {
        return this.plugin.heistState.getInt("season8.hints", 0);
    }
}
