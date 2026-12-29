package nl._99th_dutchies.halloween_heist.listener;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.EnumSet;

public class HeistObjectSavingListener implements Listener {
    private final HalloweenHeistPlugin plugin;

    public HeistObjectSavingListener(HalloweenHeistPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.doDropHeistObject(event.getPlayer());
        System.out.println("Player quit, dropping HeistObject");
    }

    @EventHandler
    public void onEntityResurrect(EntityResurrectEvent event) {
        event.setCancelled(true);
        System.out.println("Prevented EntityResurrect of " + event.getEntityType());
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if(!this.plugin.config.getBoolean("allowEnderchest") && event.getBlockPlaced().getType() == Material.ENDER_CHEST) {
            event.getBlockPlaced().getLocation().getBlock().setType(Material.CHEST);
        }
        if(this.plugin.season.isProtectedItem(event.getItemInHand())){
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if(event.getEntity().getType().equals(EntityType.DROPPED_ITEM) &&
                this.plugin.season.isProtectedItem(((Item)event.getEntity()).getItemStack())) {
            event.setCancelled(true);
            System.out.println("Prevented EntityDamage to HeistObject");
        }
    }

    @EventHandler
    public void onEntityCombust(EntityCombustEvent event) {
        if(event.getEntity().getType().equals(EntityType.DROPPED_ITEM) &&
                this.plugin.season.isProtectedItem(((Item)event.getEntity()).getItemStack())) {
            event.setCancelled(true);
            System.out.println("Prevented EntityCombust to HeistObject");
        }
    }

    @EventHandler
    public void onItemDespawn(ItemDespawnEvent event){
        if(event.getEntity().getType().equals(EntityType.DROPPED_ITEM) &&
                this.plugin.season.isProtectedItem(event.getEntity().getItemStack())) {
            event.setCancelled(true);
            System.out.println("Prevented ItemDespawn to HeistObject");
        }
    }

    @EventHandler
    public void onEntityPickupItem(EntityPickupItemEvent event) {
        if (this.plugin.season.isProtectedItem(event.getItem().getItemStack()) &&
                !event.getEntityType().equals(EntityType.PLAYER)) {
            event.setCancelled(true);
            System.out.println("Prevented EntityPickup to HeistObject by a " + event.getEntityType().name());
        }
    }

    @EventHandler
    public void onPlayerItemDamage(PlayerItemDamageEvent event) {
        if (this.plugin.season.isProtectedItem(event.getItem())) {
            event.setCancelled(true);
            System.out.println("Prevented PlayerItemDamage to HeistObject by " + event.getPlayer().getDisplayName());
        }
    }

    // Inventories that only store items; protected items may not go anywhere else (crafting, furnaces, anvils, ...)
    private static final EnumSet<InventoryType> STORAGE_INVENTORIES = EnumSet.of(
            InventoryType.CHEST, InventoryType.BARREL, InventoryType.SHULKER_BOX, InventoryType.ENDER_CHEST,
            InventoryType.HOPPER, InventoryType.DISPENSER, InventoryType.DROPPER,
            InventoryType.PLAYER, InventoryType.CREATIVE);

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (STORAGE_INVENTORIES.contains(top.getType())) {
            return;
        }

        boolean clickedTop = top.equals(event.getClickedInventory());
        ItemStack hotbarItem = event.getClick() == ClickType.NUMBER_KEY
                ? event.getWhoClicked().getInventory().getItem(event.getHotbarButton())
                : null;

        boolean intoTop = (clickedTop && this.isProtected(event.getCursor()))
                || (clickedTop && this.isProtected(hotbarItem))
                || (clickedTop && event.getClick() == ClickType.SWAP_OFFHAND && this.isProtected(event.getWhoClicked().getInventory().getItemInOffHand()))
                // Shift-click from the player inventory; in the player's own inventory view (2x2 crafting) it only moves within the inventory
                || (!clickedTop && event.isShiftClick() && top.getType() != InventoryType.CRAFTING && this.isProtected(event.getCurrentItem()));

        if (intoTop) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (STORAGE_INVENTORIES.contains(top.getType()) || !this.isProtected(event.getOldCursor())) {
            return;
        }
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < top.getSize()) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryMoveItem(InventoryMoveItemEvent event) {
        if (!STORAGE_INVENTORIES.contains(event.getDestination().getType()) && this.isProtected(event.getItem())) {
            event.setCancelled(true);
        }
    }

    private boolean isProtected(ItemStack itemStack) {
        return itemStack != null && this.plugin.season.isProtectedItem(itemStack);
    }

    private void doDropHeistObject(Player p) {
        PlayerInventory pi = p.getInventory();

        if (this.plugin.season.isProtectedItem(pi.getItemInMainHand())) {
            p.dropItem(false);
        }
        if (this.plugin.season.isProtectedItem(pi.getItemInOffHand())) {
            p.getWorld().dropItem(p.getLocation(), pi.getItemInOffHand());
            pi.setItemInOffHand(null);
        }
        if (pi.getHelmet() != null && this.plugin.season.isProtectedItem(pi.getHelmet())) {
            p.getWorld().dropItem(p.getLocation(), pi.getHelmet());
            pi.setHelmet(null);
        }
        if (pi.getChestplate() != null && this.plugin.season.isProtectedItem(pi.getChestplate())) {
            p.getWorld().dropItem(p.getLocation(), pi.getChestplate());
            pi.setChestplate(null);
        }
        if (pi.getLeggings() != null && this.plugin.season.isProtectedItem(pi.getLeggings())) {
            p.getWorld().dropItem(p.getLocation(), pi.getLeggings());
            pi.setLeggings(null);
        }
        if (pi.getBoots() != null && this.plugin.season.isProtectedItem(pi.getBoots())) {
            p.getWorld().dropItem(p.getLocation(), pi.getBoots());
            pi.setBoots(null);
        }
        for(int i = 0; i < 36; i++) {
            ItemStack piItem = pi.getItem(i);
            if(piItem != null && this.plugin.season.isProtectedItem(piItem)) {
                p.getWorld().dropItem(p.getLocation(), piItem);
                pi.remove(piItem);
            }
        }
    }
}