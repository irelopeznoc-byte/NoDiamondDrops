package com.braylnz.nodiamonddrops;

import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class NoDiamondDrops extends JavaPlugin implements Listener {
    private BukkitTask cleanupTask;

    @Override
    public void onEnable() {
        Plugin plugin = this;
        getServer().getPluginManager().registerEvents(this, plugin);

        // Barrido cada segundo: elimina diamantes que ya estén tirados al iniciar
        // y cualquier diamante que aparezca por una vía no cubierta por eventos.
        cleanupTask = getServer().getScheduler().runTaskTimer(this, () -> {
            getServer().getWorlds().forEach(world ->
                world.getEntitiesByClass(Item.class).forEach(item -> {
                    if (item.getItemStack().getType() == Material.DIAMOND) {
                        item.remove();
                    }
                })
            );
        }, 1L, 20L);

        getLogger().info("NoDiamondDrops 1.7.0 activado.");
    }

    @Override
    public void onDisable() {
        if (cleanupTask != null) cleanupTask.cancel();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onOreBreak(BlockBreakEvent event) {
        Material type = event.getBlock().getType();
        if (type == Material.DIAMOND_ORE || type == Material.DEEPSLATE_DIAMOND_ORE) {
            event.setDropItems(false);
            event.setExpToDrop(0);
        }
    }

    // Cubre drops generados por jarrones, vaults, contenedores y otras mecánicas
    // siempre que Paper genere una entidad Item en el mundo.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        if (event.getEntity().getItemStack().getType() == Material.DIAMOND) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDrop(EntityDropItemEvent event) {
        if (event.getItemDrop().getItemStack().getType() == Material.DIAMOND) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDrop(PlayerDropItemEvent event) {
        if (event.getItemDrop().getItemStack().getType() == Material.DIAMOND) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(item -> item.getType() == Material.DIAMOND);
    }
}
