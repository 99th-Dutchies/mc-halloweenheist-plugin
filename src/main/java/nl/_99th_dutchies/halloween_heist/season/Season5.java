package nl._99th_dutchies.halloween_heist.season;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.text.MessageFormat;

public class Season5 extends ASeason {
    public Season5(HalloweenHeistPlugin plugin) {
        super(plugin);
    }

    @Override
    public Material getHeistObjectSpawncontainer() {
        return Material.TRAPPED_CHEST;
    }

    @Override
    public Material getHeistObjectMaterial() {
        return Material.LEATHER_LEGGINGS;
    }

    @Override
    public String getHeistObjectName() {
        return MessageFormat.format("{0}{1}The Cummerbund{2}", ChatColor.RED, ChatColor.BOLD, ChatColor.RESET);
    }

    @Override
    public void spawnHeistObject(boolean isRespawn) {
        ItemStack itemStack = this.createHeistItem(this.getHeistObjectMaterial(), this.getHeistObjectName());
        LeatherArmorMeta itemMeta = (LeatherArmorMeta) itemStack.getItemMeta();
        itemMeta.setColor(Color.RED);
        itemStack.setItemMeta(itemMeta);

        this.spawnInContainer(this.getStartLocation(isRespawn), "Bullpen Ceiling", itemStack);
    }

    @Override
    public void sendWinnerMessage(OfflinePlayer winner) {
        super.sendWinnerMessage(winner);

        Bukkit.broadcastMessage(MessageFormat.format("{0}But honestly, who cares about the Cummerbund? Somebody just got proposed to.", ChatColor.LIGHT_PURPLE));
    }
}
