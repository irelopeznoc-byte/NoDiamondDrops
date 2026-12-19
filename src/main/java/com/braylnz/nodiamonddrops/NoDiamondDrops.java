
package com.braylnz.nodiamonddrops;

import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.inventory.ItemStack;

public final class NoDiamondDrops extends JavaPlugin implements Listener {

    private BukkitTask cleanupTask;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);

        cleanupTask = getServer().getScheduler().runTaskTimer(this, () -> {

            // Eliminar diamantes tirados en todos los mundos.
            getServer().getWorlds().forEach(world ->
                world.getEntitiesByClass(Item.class).forEach(item -> {
                    if (item.getItemStack().getType() == Material.DIAMOND) {
                        item.remove();
                    }
                })
            );

            // Eliminar diamantes de todos los jugadores conectados.
            for (Player player : getServer().getOnlinePlayers()) {

                for (ItemStack item : player.getInventory().getContents()) {
                    if (item != null && item.getType() == Material.DIAMOND) {
                        item.setAmount(0);
                    }
                }

                for (ItemStack item : player.getInventory().getArmorContents()) {
                    if (item != null && item.getType() == Material.DIAMOND) {
                        item.setAmount(0);
                    }
                }

                ItemStack offhand = player.getInventory().getItemInOffHand();
                if (offhand.getType() == Material.DIAMOND) {
                    player.getInventory().setItemInOffHand(null);
                }

                if (player.getItemOnCursor().getType() == Material.DIAMOND) {
                    player.setItemOnCursor(null);
                }
            }

        }, 1L, 20L);

        getLogger().info("NoDiamondDrops 1.7.2 activado.");
    }

    @Override
    public void onDisable() {
        if (cleanupTask != null) {
            cleanupTask.cancel();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Material type = event.getBlock().getType();

        if (type == Material.DIAMOND_ORE ||
            type == Material.DEEPSLATE_DIAMOND_ORE) {
            event.setDropItems(false);
            event.setExpToDrop(0);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        if (event.getEntity().getItemStack().getType() == Material.DIAMOND) {
            event.getEntity().remove();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(item ->
            item.getType() == Material.DIAMOND
        );
    }
}
