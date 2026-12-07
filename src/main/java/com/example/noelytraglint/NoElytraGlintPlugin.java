package com.example.noelytraglint;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class NoElytraGlintPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void clearGlintIfElytra(ItemStack item) {
        if (item == null || item.getType() != Material.ELYTRA) {
            return;
        }
        if (item.hasData(DataComponentTypes.ENCHANTMENTS)) {
            item.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, false);
        }
    }

    private void scanPlayerInventory(Player player) {
        if (player == null) {
            return;
        }
        for (ItemStack item : player.getInventory().getContents()) {
            clearGlintIfElytra(item);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        scanPlayerInventory(event.getPlayer());
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player) {
            clearGlintIfElytra(event.getItem().getItemStack());
            getServer().getScheduler().runTask(this, () -> scanPlayerInventory(player));
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        clearGlintIfElytra(event.getCurrentItem());
        clearGlintIfElytra(event.getCursor());
        if (event.getWhoClicked() instanceof Player player) {
            getServer().getScheduler().runTask(this, () -> scanPlayerInventory(player));
        }
    }

    @EventHandler
    public void onEnchant(EnchantItemEvent event) {
        getServer().getScheduler().runTask(this, () -> {
            clearGlintIfElytra(event.getItem());
            scanPlayerInventory(event.getEnchanter());
        });
    }
}
