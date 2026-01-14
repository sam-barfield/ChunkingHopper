/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.persistence;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;
import com.sambarfield.chunkinghopper.infra.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

public class CollectorRepository {
    private final DatabaseConnection database;
    private final Logger logger;

    public CollectorRepository(DatabaseConnection database, Logger logger) {
        this.database = database;
        this.logger = logger;
    }

    public void initTables() {
        String sql = "CREATE TABLE IF NOT EXISTS collectors (" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "owner VARCHAR(36), " +
                "world VARCHAR(64), x INT, y INT, z INT, " +
                "chest_world VARCHAR(64), chest_x INT, chest_y INT, chest_z INT, " +
                "level INT, " +
                "whitelist BOOLEAN, " +
                "filter_items LONGBLOB," +
                "name VARCHAR(64)," +
                "redstone_sensitive BOOLEAN)";

        try (Connection conn = database.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            logger.severe("Error initialising collector repository: " + e.getMessage());
        }
    }

    public void runMigrations() {
        try (Connection conn = database.getConnection()) {
            // Redstone sensitive column
            database.ensureColumn(conn, "collectors", "redstone_sensitive", "BOOLEAN DEFAULT FALSE");
        } catch (SQLException e) {
            logger.severe("Error running migrations: " + e.getMessage());
        }
    }

    public void save(Collector collector) {
        String sql = "REPLACE INTO collectors (uuid, owner, world, x, y, z, chest_world, chest_x, chest_y, chest_z, level, whitelist, filter_items, name, redstone_sensitive) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = database.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, collector.getId().toString());
            pstmt.setString(2, collector.getOwner().toString());
            pstmt.setString(3, collector.getLocation().getWorld().getName());
            pstmt.setInt(4, collector.getLocation().getBlockX());
            pstmt.setInt(5, collector.getLocation().getBlockY());
            pstmt.setInt(6, collector.getLocation().getBlockZ());

            Location chest = collector.getLinkedChest();
            if (chest != null) {
                pstmt.setString(7, chest.getWorld().getName());
                pstmt.setInt(8, chest.getBlockX());
                pstmt.setInt(9, chest.getBlockY());
                pstmt.setInt(10, chest.getBlockZ());
            } else {
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.INTEGER);
                pstmt.setNull(9, Types.INTEGER);
                pstmt.setNull(10, Types.INTEGER);
            }

            pstmt.setInt(11, collector.getLevel());
            pstmt.setBoolean(12, collector.getFilter().isWhitelist());

            // Serialization of filter items
            byte[] filterBytes = ItemStack.serializeItemsAsBytes(collector.getFilter().getItems());
            pstmt.setBytes(13, filterBytes);

            pstmt.setString(14, collector.getName());
            pstmt.setBoolean(15, collector.isRedstoneSensitive());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            logger.severe("Error saving collector to database: " + e.getMessage());
        }
    }

    public List<Collector> loadForWorld(World loadedWorld) {
        List<Collector> list = new ArrayList<>();
        String sql = "SELECT * FROM collectors WHERE world = ?";

        try (Connection conn = database.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loadedWorld.getName());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                World world = Bukkit.getWorld(rs.getString("world"));
                if (world == null) continue;

                Location loc = new Location(world, rs.getInt("x"), rs.getInt("y"), rs.getInt("z"));
                Collector collector = new Collector(UUID.fromString(rs.getString("uuid")), UUID.fromString(rs.getString("owner")), loc);

                collector.setLevel(rs.getInt("level"));
                collector.getFilter().setWhitelist(rs.getBoolean("whitelist"));

                byte[] bytes = rs.getBytes("filter_items");
                if (bytes != null) {
                    ItemStack[] items = ItemStack.deserializeItemsFromBytes(bytes);
                    collector.getFilter().getItems().addAll(Arrays.asList(items));
                }

                String cWorldName = rs.getString("chest_world");
                if (cWorldName != null) {
                    World cWorld = Bukkit.getWorld(cWorldName);
                    if (cWorld != null) {
                        collector.setLinkedChest(new Location(cWorld, rs.getInt("chest_x"), rs.getInt("chest_y"), rs.getInt("chest_z")));
                    }
                }

                collector.setName(rs.getString("name"));
                collector.setRedstoneSensitive(rs.getBoolean("redstone_sensitive"));

                list.add(collector);
            }
            logger.info("Loaded " + list.size() + " collectors from database for world '" + loadedWorld.getName() + "'");
        } catch (SQLException e) {
            logger.severe("Error loading collectors from database: " + e.getMessage());
        }
        return list;
    }

    public void delete(UUID uuid) {
        try (Connection conn = database.getConnection(); PreparedStatement pstmt = conn.prepareStatement("DELETE FROM collectors WHERE uuid = ?")) {
            pstmt.setString(1, uuid.toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            logger.severe("Error deleting collector from database: " + e.getMessage());
        }
    }

}