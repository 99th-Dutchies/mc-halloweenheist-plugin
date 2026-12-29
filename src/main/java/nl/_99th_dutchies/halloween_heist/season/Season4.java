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

public class Season4 extends ASeason {
    public Season4(HalloweenHeistPlugin plugin) {
        super(plugin);
    }

    @Override
    public Material getHeistObjectSpawncontainer() {
        return Material.TRAPPED_CHEST;
    }

    @Override
    public Material getHeistObjectMaterial() {
        return Material.CRIMSON_SIGN;
    }

    @Override
    public String getHeistObjectName() {
        return MessageFormat.format("{0}{1}The Plaque{2}", ChatColor.GOLD, ChatColor.BOLD, ChatColor.RESET);
    }

    @Override
    public void spawnHeistObject(boolean isRespawn) {
        Location dropLocation = isRespawn
                ? this.generateLocation()
                : this.getStartLocation(false, () -> new Location(this.plugin.mainWorld, -10, 71, 27));

        ItemStack itemStack = this.createHeistItem(this.getHeistObjectMaterial(), this.getHeistObjectName());
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.addAttributeModifier(
                Attribute.GENERIC_MAX_HEALTH,
                new AttributeModifier(
                        UUID.randomUUID(),
                        "Plaque Boost",
                        4.0,
                        AttributeModifier.Operation.ADD_NUMBER,
                        EquipmentSlot.HAND
                )
        );
        itemMeta.addAttributeModifier(
                Attribute.GENERIC_MAX_HEALTH,
                new AttributeModifier(
                        UUID.randomUUID(),
                        "Plaque Boost",
                        4.0,
                        AttributeModifier.Operation.ADD_NUMBER,
                        EquipmentSlot.OFF_HAND
                )
        );
        itemStack.setItemMeta(itemMeta);

        this.spawnInContainer(dropLocation, "Caboodle", itemStack);
    }

    @Override
    public void sendWinnerMessage(OfflinePlayer winner) {
        this.sendTeamWinnerMessage(winner);
    }
}
