package nl._99th_dutchies.halloween_heist.season;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Pillager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.text.MessageFormat;
import java.util.Collections;

/*
 * The Infinite Gobbler is the Heist Object. Bill carries the 3 gems and drops them when he dies.
 * Clicking a gem onto the Gobbler inserts it. You only win with all 3 gems in the Gobbler.
 */
public class Season7 extends ASeason implements Listener {
    static final int GEM_COUNT = 3;
    private static final Material[] GEM_MATERIALS = {Material.EMERALD, Material.DIAMOND, Material.LAPIS_LAZULI};
    private static final String[] GEM_NAMES = {"Green Gem", "Blue Gem", "Purple Gem"};
    private static final ChatColor[] GEM_COLORS = {ChatColor.GREEN, ChatColor.AQUA, ChatColor.LIGHT_PURPLE};

    private final NamespacedKey gemKey;

    public Season7(HalloweenHeistPlugin plugin) {
        super(plugin);
        this.gemKey = new NamespacedKey(plugin, "heistGem");
    }

    @Override
    public Material getHeistObjectSpawncontainer() {
        return Material.TRAPPED_CHEST;
    }

    @Override
    public EntityType getHeistObjectSpawnentity() {
        return EntityType.PILLAGER;
    }

    @Override
    public Material getHeistObjectMaterial() {
        return Material.GOLDEN_HOE;
    }

    @Override
    public String getHeistObjectName() {
        return MessageFormat.format("{0}{1}The Infinite Gobbler{2}", ChatColor.GOLD, ChatColor.BOLD, ChatColor.RESET);
    }

    @Override
    public void spawnHeistObject(boolean isRespawn) {
        // The Gobbler keeps its inserted gems across respawns
        this.spawnInContainer(this.generateLocation(), "The Vault", this.createGobbler(this.getGems()));

        if (!isRespawn) {
            this.spawnBill(this.getStartLocation(false, () -> this.generateLocation(false, true)));
        }
    }

    private void spawnBill(Location location) {
        Pillager bill = (Pillager) this.plugin.mainWorld.spawnEntity(location, this.getHeistObjectSpawnentity());
        bill.setCustomName("Bill");
        bill.setCustomNameVisible(true);
        bill.setGlowing(true);
        bill.setPersistent(true);
        bill.setRemoveWhenFarAway(false);
        this.plugin.heistState.set("season7.bill", bill.getUniqueId().toString());
        System.out.println("Bill has UUID " + bill.getUniqueId());
    }

    @Override
    public boolean isProtectedItem(ItemStack itemStack) {
        return this.isHeistObject(itemStack) || this.getGemId(itemStack) > 0;
    }

    @Override
    public OfflinePlayer determineWinner(OfflinePlayer lastHolder) {
        return hasAllGems(this.getGems()) ? lastHolder : null;
    }

    @Override
    public void sendWinnerMessage(OfflinePlayer winner) {
        if (winner == null) {
            Bukkit.broadcastMessage(MessageFormat.format("{0}The {1}{0} needs all " + GEM_COUNT + " gems ({2}/" + GEM_COUNT + " inserted).",
                    ChatColor.BLUE, this.getHeistObjectName(), gemCount(this.getGems())));
        }
        this.sendTeamWinnerMessage(winner);
    }

    @EventHandler
    public void onBillDeath(EntityDeathEvent event) {
        if (!event.getEntity().getUniqueId().toString().equals(this.plugin.heistState.getString("season7.bill"))) {
            return;
        }

        int gems = this.getGems();
        for (int gemId = 1; gemId <= GEM_COUNT; gemId++) {
            if ((gems & gemBit(gemId)) == 0) {
                event.getDrops().add(this.createGem(gemId));
            }
        }
        this.plugin.heistState.set("season7.bill", null);
        Bukkit.broadcastMessage(MessageFormat.format("{0}{1}Bill is down! The gems are up for grabs.", ChatColor.GOLD, ChatColor.BOLD));
    }

    @EventHandler
    public void onInsertGem(InventoryClickEvent event) {
        int gemId = this.getGemId(event.getCursor());
        ItemStack target = event.getCurrentItem();
        if (gemId <= 0 || target == null || !this.isHeistObject(target)) {
            return;
        }

        event.setCancelled(true);

        int gems = this.getGems();
        if ((gems & gemBit(gemId)) != 0) {
            return;
        }

        gems = addGem(gems, gemId);
        this.plugin.heistState.set("season7.gems", gems);
        event.getView().setCursor(null);
        event.setCurrentItem(this.createGobbler(gems));

        Bukkit.broadcastMessage(MessageFormat.format("{0}{1} inserted the {2}{0} into the {3}{0} ({4}/" + GEM_COUNT + ").",
                ChatColor.YELLOW, event.getWhoClicked().getName(), this.gemName(gemId), this.getHeistObjectName(), gemCount(gems)));
    }

    private ItemStack createGobbler(int gems) {
        ItemStack gobbler = this.createHeistItem(this.getHeistObjectMaterial(), this.getHeistObjectName());
        ItemMeta meta = gobbler.getItemMeta();
        meta.setLore(Collections.singletonList(ChatColor.GRAY + "Gems: " + gemCount(gems) + "/" + GEM_COUNT));
        gobbler.setItemMeta(meta);
        return gobbler;
    }

    private ItemStack createGem(int gemId) {
        ItemStack gem = new ItemStack(GEM_MATERIALS[gemId - 1], 1);
        ItemMeta meta = gem.getItemMeta();
        meta.getPersistentDataContainer().set(this.gemKey, PersistentDataType.INTEGER, gemId);
        meta.setDisplayName(this.gemName(gemId));
        gem.setItemMeta(meta);
        return gem;
    }

    private String gemName(int gemId) {
        return GEM_COLORS[gemId - 1] + "" + ChatColor.BOLD + GEM_NAMES[gemId - 1] + ChatColor.RESET;
    }

    private int getGemId(ItemStack itemStack) {
        if (itemStack == null || itemStack.getItemMeta() == null) {
            return 0;
        }
        return itemStack.getItemMeta().getPersistentDataContainer().getOrDefault(this.gemKey, PersistentDataType.INTEGER, 0);
    }

    private int getGems() {
        return this.plugin.heistState.getInt("season7.gems", 0);
    }

    static int gemBit(int gemId) {
        return 1 << (gemId - 1);
    }

    static int addGem(int gems, int gemId) {
        return gems | gemBit(gemId);
    }

    static int gemCount(int gems) {
        return Integer.bitCount(gems & ((1 << GEM_COUNT) - 1));
    }

    static boolean hasAllGems(int gems) {
        return gemCount(gems) == GEM_COUNT;
    }
}
