/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

import java.sql.*;
import java.util.logging.Logger;

public class DatabaseConnection {
    private final ChunkingHopper plugin;

    private final ConfigurationService configService;
    private final Logger logger;
    private HikariDataSource dataSource;

    public DatabaseConnection(ChunkingHopper plugin, ConfigurationService configService, Logger logger) {
        this.plugin = plugin;
        this.configService = configService;
        this.logger = logger;
    }

    // Attempt to connect to the database
    public boolean connect() {
        try {
            if (configService.getConfig().database() == null) {
                plugin.getLogger().warning("Database config is missing.");
                return false;
            }

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(String.format("jdbc:mysql://%s:%s/%s",
                    configService.getConfig().database().host(),
                    configService.getConfig().database().port(),
                    configService.getConfig().database().database()));
            config.setUsername(configService.getConfig().database().username());
            config.setPassword(configService.getConfig().database().password());

            // Performance Optimization for MySQL
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");

            config.setPoolName("ChunkingHopperPool");
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setIdleTimeout(300000); // 5 minutes
            config.setConnectionTimeout(10000); // 10 seconds

            this.dataSource = new HikariDataSource(config);
            plugin.getLogger().info("Successfully established connection pool to database.");
            return true;

        } catch (Exception e) {
            plugin.getLogger().severe("Could not connect to database.");
            return false;
        }
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("DataSource is null. Database not initialized.");
        }
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            plugin.getLogger().info("Database connection pool closed.");
        }
    }

    // Helper for ensuring columns exist in the database
    public void ensureColumn(Connection conn, String table, String column, String type) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getColumns(null, null, table, column)) {
            if (!rs.next()) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
                    logger.info(String.format("Database Migration: Added '%s' to '%s' table.", column, table));
                }
            }
        }
    }
}
