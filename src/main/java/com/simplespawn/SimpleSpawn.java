package com.simplespawn;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Iterator;
import java.util.List;

public class SimpleSpawn extends JavaPlugin implements Listener {

    private Location spawnLocation = null;
    private boolean protectionEnabled;
    private int radiusX, radiusY, radiusZ;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("SimpleSpawn включён!");
    }

    @Override
    public void onDisable() {
        saveConfig();
        getLogger().info("SimpleSpawn выключен!");
    }

    private void loadConfig() {
        FileConfiguration config = getConfig();
        protectionEnabled = config.getBoolean("protection.enabled", true);
        radiusX = config.getInt("protection.radius-x", 16);
        radiusY = config.getInt("protection.radius-y", 16);
        radiusZ = config.getInt("protection.radius-z", 16);

        String worldName = config.getString("spawn.world", "");
        if (!worldName.isEmpty()) {
            World world = Bukkit.getWorld(worldName);
            if (world != null) {
                double x = config.getDouble("spawn.x");
                double y = config.getDouble("spawn.y");
                double z = config.getDouble("spawn.z");
                float yaw = (float) config.getDouble("spawn.yaw");
                float pitch = (float) config.getDouble("spawn.pitch");
                spawnLocation = new Location(world, x, y, z, yaw, pitch);
            } else {
                getLogger().warning("Мир спавна '" + worldName + "' не найден!");
            }
        }
    }

    private void saveSpawn() {
        FileConfiguration config = getConfig();
        if (spawnLocation == null) {
            config.set("spawn.world", "");
        } else {
            config.set("spawn.world", spawnLocation.getWorld().getName());
            config.set("spawn.x", spawnLocation.getX());
            config.set("spawn.y", spawnLocation.getY());
            config.set("spawn.z", spawnLocation.getZ());
            config.set("spawn.yaw", spawnLocation.getYaw());
            config.set("spawn.pitch", spawnLocation.getPitch());
        }
        saveConfig();
    }

    private boolean isInProtectedZone(Location loc) {
        if (!protectionEnabled || spawnLocation == null || loc == null || loc.getWorld() == null) {
            return false;
        }
        if (!loc.getWorld().equals(spawnLocation.getWorld())) {
            return false;
        }
        double dx = Math.abs(loc.getX() - spawnLocation.getX());
        double dy = Math.abs(loc.getY() - spawnLocation.getY());
        double dz = Math.abs(loc.getZ() - spawnLocation.getZ());
        return dx <= radiusX && dy <= radiusY && dz <= radiusZ;
    }

    private String color(String msg) {
        return msg.replace("&", "§");
    }

    private String getMessage(String key) {
        return color(getConfig().getString("messages." + key, "&cСообщение не найдено: " + key));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков!");
            return true;
        }

        String cmd = command.getName().toLowerCase();

        if (cmd.equals("setspawn")) {
            if (!player.hasPermission("simplespawn.setspawn")) {
                player.sendMessage(getMessage("no-permission"));
                return true;
            }
            spawnLocation = player.getLocation().clone();
            saveSpawn();
            player.sendMessage(getMessage("spawn-set"));
            return true;
        }

        if (cmd.equals("delspawn")) {
            if (!player.hasPermission("simplespawn.delspawn")) {
                player.sendMessage(getMessage("no-permission"));
                return true;
            }
            spawnLocation = null;
            saveSpawn();
            player.sendMessage(getMessage("spawn-deleted"));
            return true;
        }

        if (cmd.equals("spawn")) {
            if (!player.hasPermission("simplespawn.spawn")) {
                player.sendMessage(getMessage("no-permission"));
                return true;
            }
            if (spawnLocation == null) {
                player.sendMessage(getMessage("no-spawn"));
                return true;
            }
            player.teleport(spawnLocation);
            player.sendMessage(getMessage("teleported"));
            return true;
        }

        return false;
    }

    // --- Защита ---

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (isInProtectedZone(event.getBlock().getLocation())) {
            if (event.getPlayer().hasPermission("simplespawn.bypass")) {
                return;
            }
            event.setCancelled(true);
            event.getPlayer().sendMessage(getMessage("protected"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isInProtectedZone(event.getBlock().getLocation())) {
            if (event.getPlayer().hasPermission("simplespawn.bypass")) {
                return;
            }
            event.setCancelled(true);
            event.getPlayer().sendMessage(getMessage("protected"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() != null && isInProtectedZone(event.getClickedBlock().getLocation())) {
            if (event.getPlayer().hasPermission("simplespawn.bypass")) {
                return;
            }
            event.setCancelled(true);
            event.getPlayer().sendMessage(getMessage("protected"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        if (isInProtectedZone(event.getRightClicked().getLocation())) {
            if (event.getPlayer().hasPermission("simplespawn.bypass")) {
                return;
            }
            event.setCancelled(true);
            event.getPlayer().sendMessage(getMessage("protected"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (!protectionEnabled || spawnLocation == null) return;
        List<org.bukkit.block.Block> blocks = event.blockList();
        Iterator<org.bukkit.block.Block> it = blocks.iterator();
        while (it.hasNext()) {
            if (isInProtectedZone(it.next().getLocation())) {
                it.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (!protectionEnabled || spawnLocation == null) return;
        List<org.bukkit.block.Block> blocks = event.blockList();
        Iterator<org.bukkit.block.Block> it = blocks.iterator();
        while (it.hasNext()) {
            if (isInProtectedZone(it.next().getLocation())) {
                it.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (isInProtectedZone(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    // --- Респавн при смерти ---

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (spawnLocation == null) return;

        // Если у игрока есть действующая личная точка респавна (кровать / якорь) — оставляем её
        if ((event.isBedSpawn() || event.isAnchorSpawn()) && !event.isMissingRespawnBlock()) {
            return;
        }

        // Иначе (нет спавнпоинта или он сломан/недоступен) — на серверный спавн
        event.setRespawnLocation(spawnLocation);
    }
}
