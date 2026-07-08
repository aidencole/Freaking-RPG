package dev.freakingrpg.ui;

import dev.freakingrpg.FreakingRpgPlugin;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public abstract class Menu implements InventoryHolder {

    protected final FreakingRpgPlugin plugin;
    protected final Player player;
    protected final Inventory inventory;
    protected final Map<Integer, Consumer<Player>> actions = new HashMap<>();

    protected Menu(FreakingRpgPlugin plugin, Player player, Component title, int rows) {
        this.plugin = plugin;
        this.player = player;
        this.inventory = Bukkit.createInventory(this, rows * 9, title);
    }

    public void open() {
        build();
        player.openInventory(inventory);
    }

    protected abstract void build();

    protected void setItem(int slot, Material material, Component name, Consumer<Player> action, Component... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(name);
        if (lore.length > 0) {
            meta.lore(java.util.List.of(lore));
        }
        item.setItemMeta(meta);
        inventory.setItem(slot, item);
        if (action != null) {
            actions.put(slot, action);
        }
    }

    protected void fillBorder(Material material) {
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (slot < 9 || slot >= inventory.getSize() - 9 || slot % 9 == 0 || slot % 9 == 8) {
                setItem(slot, material, Component.text(" "), null);
            }
        }
    }

    public void handleClick(InventoryClickEvent event) {
        event.setCancelled(true);
        Consumer<Player> action = actions.get(event.getRawSlot());
        if (action != null) {
            action.accept(player);
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
