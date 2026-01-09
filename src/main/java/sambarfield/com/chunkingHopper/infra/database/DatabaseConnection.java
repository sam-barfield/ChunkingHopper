package sambarfield.com.chunkingHopper.infra.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnection {
    private final ChunkingHopper plugin;

    private final ConfigurationService configService;
    private HikariDataSource dataSource;

    public DatabaseConnection(ChunkingHopper plugin, ConfigurationService configService) {
        this.plugin = plugin;
        this.configService = configService;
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
}
