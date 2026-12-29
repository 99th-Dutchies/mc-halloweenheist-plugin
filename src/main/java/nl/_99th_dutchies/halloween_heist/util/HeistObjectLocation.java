package nl._99th_dutchies.halloween_heist.util;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.InventoryHolder;

import java.util.Random;
import java.util.UUID;

public class HeistObjectLocation {
    private final HalloweenHeistPlugin plugin;
    public HeistObjectContainer container;
    public Location location;
    private UUID lastPlayerId = null;
    public Entity storingEntity = null;

    public HeistObjectLocation(HalloweenHeistPlugin plugin) {
        this.plugin = plugin;
        this.load();
    }

    private void load() {
        this.location = this.plugin.heistState.getLocation("heistObject.location");

        switch(this.plugin.heistState.getString("heistObject.container")) {
            case "PLAYER":
                this.container = HeistObjectContainer.PLAYER;
                break;
            case "STORAGE_BLOCK":
                this.container = HeistObjectContainer.STORAGE_BLOCK;
                break;
            case "STORAGE_ENTITY":
                this.container = HeistObjectContainer.STORAGE_ENTITY;
                break;
            default:
            case "DROPPED":
                this.container = HeistObjectContainer.DROPPED;
                break;
        }

        String lp = this.plugin.heistState.getString("heistObject.lastPlayer");
        if(StringUtils.isEmpty(lp)) {
            this.lastPlayerId = null;
        } else {
            this.lastPlayerId = UUID.fromString(lp);
        }

        String se = this.plugin.heistState.getString("heistObject.storingEntity");
        if(StringUtils.isEmpty(se)) {
            this.storingEntity = null;
        } else {
            this.storingEntity = Bukkit.getEntity(UUID.fromString(se));
        }
    }

    /** The last player who picked up the Heist Object, if online. */
    public Player getLastPlayer() {
        return this.lastPlayerId != null ? Bukkit.getPlayer(this.lastPlayerId) : null;
    }

    /** The last player who picked up the Heist Object, online or not. */
    public OfflinePlayer getLastPlayerOffline() {
        return this.lastPlayerId != null ? Bukkit.getOfflinePlayer(this.lastPlayerId) : null;
    }

    public void resetPlayer() {
        this.lastPlayerId = null;

        this.plugin.heistState.set("heistObject.lastPlayer", null);
    }

    public void updateDropped(Location l, Entity droppedEntity) {
        this.container = HeistObjectContainer.DROPPED;
        this.location = l;
        this.storingEntity = droppedEntity;

        this.plugin.heistState.set("heistObject.container", HeistObjectContainer.DROPPED.name());
        this.plugin.heistState.set("heistObject.location", l);
        this.plugin.heistState.set("heistObject.storingEntity", droppedEntity.getUniqueId().toString());
    }

    public void updatePlayer(Location l, Player p) {
        if(!p.getUniqueId().equals(this.lastPlayerId)) {
            p.playSound(p.getLocation(), "heist.halloween_muhahahah", 1, 1);
        }

        this.container = HeistObjectContainer.PLAYER;
        this.location = l;
        this.lastPlayerId = p.getUniqueId();
        this.storingEntity = null;

        this.plugin.heistState.set("heistObject.container", HeistObjectContainer.PLAYER.name());
        this.plugin.heistState.set("heistObject.location", l);
        this.plugin.heistState.set("heistObject.lastPlayer", p.getUniqueId().toString());
        this.plugin.heistState.set("heistObject.storingEntity", null);
    }

    public void updateInventoryHolder(InventoryHolder i) {
        if(i == null) {
            return;
        }
        if(i instanceof Entity) {
            this.updateStorageEntity((Entity) i);
        } else if (i instanceof BlockInventoryHolder) {
            this.updateStorageBlock((BlockInventoryHolder) i);
        }
    }

    public void updateStorageBlock(BlockInventoryHolder b) {
        this.container = HeistObjectContainer.STORAGE_BLOCK;
        this.location = b.getBlock().getLocation();
        this.storingEntity = null;

        this.plugin.heistState.set("heistObject.container", HeistObjectContainer.STORAGE_BLOCK.name());
        this.plugin.heistState.set("heistObject.location", b.getBlock().getLocation());
        this.plugin.heistState.set("heistObject.storingEntity", null);
    }

    public void updateStorageEntity(Entity e) {
        this.container = HeistObjectContainer.STORAGE_ENTITY;
        this.location = e.getLocation();
        this.storingEntity = e;

        this.plugin.heistState.set("heistObject.container", HeistObjectContainer.STORAGE_ENTITY.name());
        this.plugin.heistState.set("heistObject.location", e.getLocation());
        this.plugin.heistState.set("heistObject.storingEntity", e.getUniqueId().toString());
    }

    public Location getLocation() {
        switch (this.container) {
            case PLAYER:
                Player player = this.getLastPlayer();
                return player != null ? player.getLocation() : this.location;
            case STORAGE_BLOCK:
            case DROPPED:
            case STORAGE_ENTITY:
                if (this.storingEntity == null) {
                    return this.location;
                }

                Entity entity = Bukkit.getEntity(this.storingEntity.getUniqueId());
                if (entity == null) {
                    return null;
                }

                return entity.getLocation();
            default:
                return null;
        }
    }

    public Location getLocationWithRandomOffset() {
        Random rand = new Random();
        Location randomLocation = new Location(this.plugin.mainWorld, 0, 0, 0);
        Location currentLocation = this.getLocation();

        if(currentLocation == null) return null;

        int randX = (rand.nextInt(10)) * (rand.nextBoolean() ? 1 : -1);
        int randY = (rand.nextInt(10)) * (rand.nextBoolean() ? 1 : -1);
        int randZ = (rand.nextInt(10)) * (rand.nextBoolean() ? 1 : -1);
        randomLocation.setX(currentLocation.getX() + randX);
        randomLocation.setY(currentLocation.getY() + randY);
        randomLocation.setZ(currentLocation.getZ() + randZ);

        return randomLocation;
    }
}
