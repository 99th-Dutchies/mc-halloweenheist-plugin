package nl._99th_dutchies.halloween_heist.season;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.MessageFormat;
import java.util.UUID;

public class Season3 extends ASeason {
    public Season3(HalloweenHeistPlugin plugin) {
        super(plugin);
    }

    @Override
    public Material getHeistObjectSpawncontainer() {
        return Material.TRAPPED_CHEST;
    }

    @Override
    public Material getHeistObjectMaterial() {
        return Material.NETHERITE_HELMET;
    }

    @Override
    public String getHeistObjectName() {
        return MessageFormat.format("{0}{1}The Crown{2}", ChatColor.GOLD, ChatColor.BOLD, ChatColor.RESET);
    }

    @Override
    public void spawnHeistObject(boolean isRespawn) {
        Location dropLocation = isRespawn
                ? this.generateLocation()
                : this.getStartLocation(false, () -> new Location(this.plugin.mainWorld, -15, 77, 0));

        ItemStack itemStack = this.createHeistItem(this.getHeistObjectMaterial(), this.getHeistObjectName());
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.addAttributeModifier(
                Attribute.GENERIC_MAX_HEALTH,
                new AttributeModifier(
                        UUID.randomUUID(),
                        "Crown Boost",
                        4.0,
                        AttributeModifier.Operation.ADD_NUMBER,
                        EquipmentSlot.HEAD
                )
        );
        itemStack.setItemMeta(itemMeta);

        this.spawnInContainer(dropLocation, "The Briefcase", itemStack);
    }

    @Override
    public void sendWinnerMessage(OfflinePlayer winner) {
        this.sendTeamWinnerMessage(winner);
    }
}
