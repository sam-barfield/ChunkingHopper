package sambarfield.com.chunkingHopper.infra.config.model;

public record DatabaseSettings(String host, int port, String database, String username, String password) {}

