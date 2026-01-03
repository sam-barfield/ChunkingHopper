package sambarfield.com.chunkingHopper.config.configs;

import org.bukkit.configuration.ConfigurationSection;

public class DatabaseConfig {
    private String host;
    private String port;
    private String database;
    private String username;
    private String password;

    public DatabaseConfig(ConfigurationSection section) {
        if (section == null) return;
        host = section.getString("host");
        port = section.getString("port");
        database = section.getString("database");
        username = section.getString("username");
        password = section.getString("password");
    }

    public String getHost() {
        return host;
    }

    public String getPort() {
        return port;
    }

    public String getDatabase() {
        return database;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
