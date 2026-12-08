package com.example.plushies;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class PlushiesPlugin extends JavaPlugin implements Listener {
    private NamespacedKey plushieIdKey;
    private NamespacedKey itemModelKey;

    @Override
    public void onEnable() {
        plushieIdKey = new NamespacedKey(this, "plushie_id");
        itemModelKey = new NamespacedKey("plushies", "warden_plushie");
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Plushies enabled. The Warden Plushie is ready.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("plushies")) return false;
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used in-game.");
            return true;
        }
        if (!player.hasPermission("plushies.admin")) {
            player.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return true;
        }
        openAdminMenu(player);
        return true;
    }

    private void openAdminMenu(Player player) {
        PlushieMenuHolder holder = new PlushieMenuHolder();
        Inventory inventory = Bukkit.createInventory(holder, 27,
                Component.text("Plushies", NamedTextColor.DARK_PURPLE));
        holder.setInventory(inventory);

        ItemStack warden = createWardenPlushie();
        ItemMeta meta = warden.getItemMeta();
        meta.lore(List.of(
                Component.text("A tiny, huggable Warden.", NamedTextColor.GRAY),
                Component.empty(),
                Component.text("Click to receive one.", NamedTextColor.GREEN)
        ));
        warden.setItemMeta(meta);
        inventory.setItem(13, warden);
        player.openInventory(inventory);
    }

    private ItemStack createWardenPlushie() {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Warden Plushie", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("A soft little guardian from the Deep Dark.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(plushieIdKey, PersistentDataType.STRING, "warden_plushie");
        meta.setItemModel(itemModelKey);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof PlushieMenuHolder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getRawSlot() != 13) return;
        if (!player.hasPermission("plushies.admin")) {
            player.closeInventory();
            player.sendMessage(Component.text("You do not have permission to use this menu.", NamedTextColor.RED));
            return;
        }
        ItemStack plushie = createWardenPlushie();
        var leftovers = player.getInventory().addItem(plushie);
        leftovers.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        player.sendMessage(Component.text("You received a Warden Plushie!", NamedTextColor.GREEN));
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof PlushieMenuHolder) event.setCancelled(true);
    }

    private static final class PlushieMenuHolder implements InventoryHolder {
        private Inventory inventory;
        void setInventory(Inventory inventory) { this.inventory = inventory; }
        @Override public Inventory getInventory() { return inventory; }
    }
}
