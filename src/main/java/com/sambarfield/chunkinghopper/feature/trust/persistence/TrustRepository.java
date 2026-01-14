/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.trust.persistence;

import com.sambarfield.chunkinghopper.infra.database.DatabaseConnection;

import java.sql.*;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class TrustRepository {
    private final DatabaseConnection database;
    private final Logger logger;

    public TrustRepository(DatabaseConnection database, Logger logger) {
        this.database = database;
        this.logger = logger;
    }

    public void initTables() {
        String sql = "CREATE TABLE IF NOT EXISTS trust (" +
                "owner_uuid VARCHAR(36) NOT NULL, " +
                "player_uuid VARCHAR(36) NOT NULL, " +
                "PRIMARY KEY (owner_uuid, player_uuid))";

        try (Connection conn = database.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            logger.severe("Error initialising trust repository: " + e.getMessage());
        }
    }

    public Map<UUID, Set<UUID>> loadTrustedPlayers() {
        Map<UUID, Set<UUID>> ownerTrustMap = new ConcurrentHashMap<>();
        String sql = "SELECT * FROM trust";

        try (Connection conn = database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                UUID owner = UUID.fromString(rs.getString("owner_uuid"));
                UUID friend = UUID.fromString(rs.getString("player_uuid"));

                ownerTrustMap.computeIfAbsent(owner, k -> new HashSet<>()).add(friend);
            }
            logger.info("Loaded trusted players from database");
        } catch (SQLException e) {
            logger.severe("Error loading trust from database: " + e.getMessage());
        }

        return ownerTrustMap;
    }

    public void addTrust(UUID owner, UUID player) {
        String sql = "INSERT IGNORE INTO trust (owner_uuid, player_uuid) VALUES (?, ?)";
        try (Connection conn = database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, owner.toString());
            pstmt.setString(2, player.toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            logger.severe("Error saving trust to database: " + e.getMessage());
        }
    }

    public void removeTrust(UUID owner, UUID player) {
        String sql = "DELETE FROM trust WHERE owner_uuid = ? AND player_uuid = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, owner.toString());
            pstmt.setString(2, player.toString());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            logger.severe("Failed to remove trust from database: " + e.getMessage());
        }
    }

    public void resetTrust(UUID owner) {
        String sql = "DELETE FROM trust WHERE owner_uuid = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, owner.toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            logger.severe("Failed to remove trust from database (reset): " + e.getMessage());
        }
    }
}
