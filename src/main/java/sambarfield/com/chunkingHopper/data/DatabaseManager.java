package sambarfield.com.chunkingHopper.data;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import sambarfield.com.chunkingHopper.ChunkingHopper;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {
    private final ChunkingHopper plugin;
    private final Logger logger;
    private HikariDataSource dataSource;

    public DatabaseManager(ChunkingHopper plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        setupDatabase();
    }

    public void setupDatabase() {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(String.format("jdbc:mysql://%s:%s/%s",
                    plugin.getConfigManager().getDatabase().getHost(),
                    plugin.getConfigManager().getDatabase().getPort(),
                    plugin.getConfigManager().getDatabase().getDatabase()
            ));
            config.setUsername(plugin.getConfigManager().getDatabase().getUsername());
            config.setPassword(plugin.getConfigManager().getDatabase().getPassword());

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
            logger.info("Successfully established connection pool to database.");

            createTables();

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Could not initialize database connection! Check your credentials.", e);
        }
    }

    private void createTables() {
        // Paper can serialize an ItemStack array into bytes, so we can use LONGBLOB to store the filter
        String sql = "CREATE TABLE IF NOT EXISTS collectors (" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "owner VARCHAR(36), " +
                "world VARCHAR(64), x INT, y INT, z INT, " +
                "chest_world VARCHAR(64), chest_x INT, chest_y INT, chest_z INT, " +
                "level INT, " +
                "whitelist BOOLEAN, " +
                "filter_items LONGBLOB," +
                "name VARCHAR(64))";

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            logger.info("Database tables verified/created successfully.");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error creating database tables!", e);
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
            logger.info("Database connection pool closed.");
        }
    }
}
