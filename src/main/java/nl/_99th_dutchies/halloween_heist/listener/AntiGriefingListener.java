package nl._99th_dutchies.halloween_heist.listener;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPlaceEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;

import java.util.List;

public class AntiGriefingListener implements Listener {
    private final HalloweenHeistPlugin plugin;

    public AntiGriefingListener(HalloweenHeistPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if(this.isProtected(this.plugin.config.getInt("antiGriefing", 0), event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if(this.isProtected(this.plugin.config.getInt("antiGriefing", 0), event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityPlace(EntityPlaceEvent event) {
        if(this.isProtected(this.plugin.config.getInt("antiGriefing", 0), event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {
        if(this.isProtected(this.plugin.config.getInt("antiGriefing", 0), event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockBurn(BlockBurnEvent event) {
        if(this.isProtected(this.plugin.config.getInt("antiGriefing", 0), event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockIgnite(BlockIgniteEvent event) {
        if(this.isProtected(this.plugin.config.getInt("antiGriefing", 0), event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        this.removeProtectedBlocks(event.blockList());
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        this.removeProtectedBlocks(event.blockList());
    }

    @EventHandler
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if(this.movesProtectedBlock(event.getBlock(), event.getBlocks(), event.getDirection())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if(this.movesProtectedBlock(event.getBlock(), event.getBlocks(), event.getDirection())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onLiquidFlow(BlockFromToEvent event) {
        int antiGriefing = this.plugin.config.getInt("antiGriefing", 0);
        if(this.isProtected(antiGriefing, event.getToBlock().getLocation()) &&
                !this.isProtected(antiGriefing, event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onExplosionPrime(ExplosionPrimeEvent event) {
        if(this.isProtected(this.plugin.config.getInt("antiGriefing", 0), event.getEntity().getLocation())) {
            event.setCancelled(true);
        }
    }

    private void removeProtectedBlocks(List<Block> blocks) {
        int antiGriefing = this.plugin.config.getInt("antiGriefing", 0);
        blocks.removeIf(block -> this.isProtected(antiGriefing, block.getLocation()));
    }

    private boolean movesProtectedBlock(Block piston, List<Block> blocks, BlockFace direction) {
        int antiGriefing = this.plugin.config.getInt("antiGriefing", 0);
        if(this.isProtected(antiGriefing, piston.getLocation())) {
            return true;
        }
        for(Block block : blocks) {
            if(this.isProtected(antiGriefing, block.getLocation()) ||
                    this.isProtected(antiGriefing, block.getRelative(direction).getLocation())) {
                return true;
            }
        }
        return false;
    }

    private boolean isProtected(int antiGriefing, Location location) {
        return location.getX() > antiGriefing * -1 && location.getX() < antiGriefing &&
                location.getZ() > antiGriefing * -1 && location.getZ() < antiGriefing;
    }
}