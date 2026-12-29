package nl._99th_dutchies.halloween_heist.season;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.EntityEquipment;

import java.text.MessageFormat;

public class Season6 extends ASeason {
    public Season6(HalloweenHeistPlugin plugin) {
        super(plugin);
    }

    @Override
    public EntityType getHeistObjectSpawnentity() {
        return EntityType.VILLAGER;
    }

    @Override
    public Material getHeistObjectMaterial() {
        return Material.CHAIN;
    }

    @Override
    public String getHeistObjectName() {
        return MessageFormat.format("{0}{1}Scully''s Medical Bracelet{2}", ChatColor.AQUA, ChatColor.BOLD, ChatColor.RESET);
    }

    @Override
    public void spawnHeistObject(boolean isRespawn) {
        Location dropLocation = this.getStartLocation(isRespawn, () -> this.generateLocation(false, true));

        // Scully sits in the supply closet and doesn't move
        Villager entity = (Villager) this.plugin.mainWorld.spawnEntity(dropLocation, this.getHeistObjectSpawnentity());
        entity.setCustomName("Scully");
        entity.setCustomNameVisible(true);
        entity.setProfession(Villager.Profession.NITWIT);
        entity.setAI(false);
        entity.setPersistent(true);
        entity.setRemoveWhenFarAway(false);
        System.out.println("HeistObject Entity has UUID " + entity.getUniqueId());

        // Scully wears the bracelet; it drops when he dies
        EntityEquipment entityEquipment = entity.getEquipment();
        entityEquipment.setItemInMainHandDropChance(1.0F);
        entityEquipment.setItemInMainHand(this.createHeistItem(this.getHeistObjectMaterial(), this.getHeistObjectName()), true);

        this.heistObjectSpawned(entity, dropLocation);
    }

    @Override
    protected String getWinnerTitle() {
        return MessageFormat.format("{0}Happy Cinco de Mayo!", ChatColor.GOLD);
    }

    @Override
    public void sendWinnerMessage(OfflinePlayer winner) {
        this.sendTeamWinnerMessage(winner);
    }
}
