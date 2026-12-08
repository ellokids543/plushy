package com.example.plushies;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.UUID;

public final class PlushiesPlugin extends JavaPlugin implements Listener {
    private NamespacedKey plushieIdKey;
    private NamespacedKey placedAnchorKey;
    private NamespacedKey displayUuidKey;

    @Override
    public void onEnable() {
        plushieIdKey = new NamespacedKey(this, "plushie_id");
        placedAnchorKey = new NamespacedKey(this, "placed_warden_plushie");
        displayUuidKey = new NamespacedKey(this, "display_uuid");
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Plushies 2.0 enabled. Warden plushies can now be placed and picked up.");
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
                Component.text("A tiny, squishy guardian from the Deep Dark.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("Click to receive one.", NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false)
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
                Component.text("A soft little Deep Dark buddy.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Right-click a block to place.", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Right-click to pick up • Hit once to break.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(plushieIdKey, PersistentDataType.STRING, "warden_plushie");
        meta.setItemModel(new NamespacedKey("plushies", "warden_plushie"));
        item.setItemMeta(meta);
        return item;
    }

    private boolean isWardenPlushie(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        return "warden_plushie".equals(item.getItemMeta().getPersistentDataContainer()
                .get(plushieIdKey, PersistentDataType.STRING));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlace(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (!isWardenPlushie(event.getItem())) return;
        if (event.getClickedBlock() == null || event.getBlockFace() != BlockFace.UP) return;

        Block support = event.getClickedBlock();
        Block target = support.getRelative(BlockFace.UP);
        if (!support.getType().isSolid() || !target.isPassable()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Component.text("There isn't enough room to place your plushie here.", NamedTextColor.RED));
            return;
        }

        event.setCancelled(true);
        Location base = target.getLocation().add(0.5, 0.0, 0.5);
        ArmorStand anchor = target.getWorld().spawn(base, ArmorStand.class, stand -> {
            stand.setInvisible(true);
            stand.setSmall(false);
            stand.setMarker(false);
            stand.setBasePlate(false);
            stand.setArms(false);
            stand.setGravity(false);
            stand.setSilent(true);
            stand.setInvulnerable(false);
            stand.setCollidable(false);
            stand.setPersistent(true);
            stand.getPersistentDataContainer().set(placedAnchorKey, PersistentDataType.BYTE, (byte) 1);
        });

        // ItemDisplay renders the actual custom 3D item; the invisible ArmorStand is its click/hit box.
        Location displayLocation = base.clone().add(0, 0.48, 0);
        ItemDisplay display = target.getWorld().spawn(displayLocation, ItemDisplay.class, shown -> {
            shown.setItemStack(createWardenPlushie());
            shown.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            shown.setGravity(false);
            shown.setPersistent(true);
            shown.setInvulnerable(true);
            shown.setSilent(true);
        });
        anchor.getPersistentDataContainer().set(displayUuidKey, PersistentDataType.STRING, display.getUniqueId().toString());

        ItemStack hand = event.getItem();
        if (hand != null) {
            if (hand.getAmount() <= 1) event.getPlayer().getInventory().setItemInMainHand(new ItemStack(Material.AIR));
            else hand.setAmount(hand.getAmount() - 1);
        }
        event.getPlayer().sendMessage(Component.text("You placed a Warden Plushie.", NamedTextColor.AQUA));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPickup(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Entity clicked = event.getRightClicked();
        if (!(clicked instanceof ArmorStand anchor) || !isPlacedAnchor(anchor)) return;
        event.setCancelled(true);
        Location pickupLocation = anchor.getLocation().clone();
        removePlaced(anchor);
        giveOrDrop(event.getPlayer(), createWardenPlushie(), pickupLocation);
        event.getPlayer().sendMessage(Component.text("You picked up the Warden Plushie.", NamedTextColor.GREEN));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof ArmorStand anchor) || !isPlacedAnchor(anchor)) return;
        event.setCancelled(true);
        if (event instanceof org.bukkit.event.entity.EntityDamageByEntityEvent byEntity
                && byEntity.getDamager() instanceof Player player) {
            Location dropAt = anchor.getLocation().clone();
            removePlaced(anchor);
            dropAt.getWorld().dropItemNaturally(dropAt.add(0, 0.2, 0), createWardenPlushie());
            player.sendMessage(Component.text("The Warden Plushie popped loose!", NamedTextColor.YELLOW));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        if (isPlacedAnchor(event.getRightClicked())) event.setCancelled(true);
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
        giveOrDrop(player, createWardenPlushie(), player.getLocation());
        player.sendMessage(Component.text("You received a Warden Plushie!", NamedTextColor.GREEN));
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof PlushieMenuHolder) event.setCancelled(true);
    }

    private boolean isPlacedAnchor(ArmorStand stand) {
        return stand.getPersistentDataContainer().has(placedAnchorKey, PersistentDataType.BYTE);
    }

    private void removePlaced(ArmorStand anchor) {
        String displayId = anchor.getPersistentDataContainer().get(displayUuidKey, PersistentDataType.STRING);
        anchor.remove();
        if (displayId == null) return;
        try {
            Entity display = Bukkit.getEntity(UUID.fromString(displayId));
            if (display != null && display instanceof ItemDisplay) display.remove();
        } catch (IllegalArgumentException ignored) {
            getLogger().warning("A placed Warden Plushie had an invalid display entity id.");
        }
    }

    private void giveOrDrop(Player player, ItemStack item, Location fallback) {
        var leftovers = player.getInventory().addItem(item);
        leftovers.values().forEach(leftover -> fallback.getWorld().dropItemNaturally(fallback, leftover));
    }

    private static final class PlushieMenuHolder implements InventoryHolder {
        private Inventory inventory;
        void setInventory(Inventory inventory) { this.inventory = inventory; }
        @Override public Inventory getInventory() { return inventory; }
    }
}
