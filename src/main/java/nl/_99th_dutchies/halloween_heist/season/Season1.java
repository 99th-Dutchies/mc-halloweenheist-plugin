package nl._99th_dutchies.halloween_heist.season;

import nl._99th_dutchies.halloween_heist.HalloweenHeistPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.text.MessageFormat;

public class Season1 extends ASeason {
    public Season1(HalloweenHeistPlugin plugin) {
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
        return MessageFormat.format("{0}{1}Medal of Valor{2}", ChatColor.DARK_GREEN, ChatColor.BOLD, ChatColor.RESET);
    }

    @Override
    public void spawnHeistObject(boolean isRespawn) {
        this.spawnInContainer(
                this.getStartLocation(isRespawn),
                null,
                this.createHeistItem(this.getHeistObjectMaterial(), this.getHeistObjectName()));
    }
}
